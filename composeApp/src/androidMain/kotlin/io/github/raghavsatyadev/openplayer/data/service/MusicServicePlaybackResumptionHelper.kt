package io.github.raghavsatyadev.openplayer.data.service

import android.content.Context
import android.os.Bundle
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util
import androidx.media3.session.MediaSession
import co.touchlab.kermit.Logger
import io.github.raghavsatyadev.openplayer.data.model.PlaybackQueueItemSnapshot
import io.github.raghavsatyadev.openplayer.data.model.PlaybackQueueSnapshot
import io.github.raghavsatyadev.openplayer.data.preferences.UserPreferencesRepository
import io.github.raghavsatyadev.openplayer.data.service.player.DualPlayerEngine
import io.github.raghavsatyadev.openplayer.data.service.player.selectCanonicalCloudPlaybackUri
import io.github.raghavsatyadev.openplayer.ui.glancewidget.PlayerActions
import io.github.raghavsatyadev.openplayer.utils.MediaItemBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

internal data class LoadedPlaybackSnapshot(
    val items: List<MediaItem>,
    val startIndex: Int,
    val positionMs: Long,
    val repeatMode: Int,
    val shuffleEnabled: Boolean,
    val playWhenReady: Boolean,
)

@UnstableApi
internal class MusicServicePlaybackResumptionHelper(
    private val context: Context,
    private val engine: DualPlayerEngine,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val playbackSnapshotItemCache: PlaybackSnapshotItemCache<PlaybackQueueItemSnapshot>,
    private val resolveStoredArtworkUriString: (MediaMetadata?) -> String?,
    private val isManualShuffleEnabled: () -> Boolean,
    private val setManualShuffleEnabled: (Boolean) -> Unit,
    private val keepPlayingInBackgroundDefault: () -> Boolean,
    private val setRestoringPlaybackSnapshot: (Boolean) -> Unit,
    private val onSnapshotRestored: () -> Unit,
    private val requestWidgetFullUpdate: (Boolean) -> Unit,
) {
    companion object {
        private const val TAG = "MusicService_OpenPlayer"
        private const val PAUSED_RESTORE_PREPARE_QUEUE_LIMIT = 50
    }

    suspend fun resolvePlaybackResumption(
        playbackRestoreJob: Job?,
    ): MediaSession.MediaItemsWithStartPosition {
        playbackRestoreJob?.join()
        val existing = withContext(Dispatchers.Main.immediate) {
            val player = engine.masterPlayer
            if (player.mediaItemCount > 0) {
                val items = List(player.mediaItemCount) { player.getMediaItemAt(it) }
                MediaSession.MediaItemsWithStartPosition(
                    items,
                    player.currentMediaItemIndex.coerceIn(0, items.lastIndex),
                    player.currentPosition.coerceAtLeast(0L),
                )
            } else {
                null
            }
        }
        if (existing != null) return existing
        val restored = loadPlaybackQueueSnapshotData()
            ?: throw UnsupportedOperationException("No playback queue snapshot available")
        return MediaSession.MediaItemsWithStartPosition(
            restored.items,
            restored.startIndex,
            restored.positionMs,
        )
    }

    fun applyWidgetTransportAction(
        player: Player,
        action: String,
        songId: Long,
        queueIndex: Int,
        fromColdRestore: Boolean,
    ) {
        when (action) {
            PlayerActions.PLAY_PAUSE -> {
                if (fromColdRestore) {
                    Util.handlePlayButtonAction(player)
                } else {
                    Util.handlePlayPauseButtonAction(player)
                }
                requestWidgetFullUpdate(true)
            }
            PlayerActions.NEXT -> {
                player.seekToNext()
                if (fromColdRestore) {
                    player.prepare()
                    player.play()
                }
                requestWidgetFullUpdate(true)
            }
            PlayerActions.PREVIOUS -> {
                player.seekToPrevious()
                if (fromColdRestore) {
                    player.prepare()
                    player.play()
                }
                requestWidgetFullUpdate(true)
            }
            PlayerActions.PLAY_FROM_QUEUE -> {
                if (songId != -1L) {
                    val timeline = player.currentTimeline
                    if (!timeline.isEmpty) {
                        val window = Timeline.Window()
                        val targetIndex = if (
                            queueIndex in 0 until timeline.windowCount &&
                            timeline.getWindow(queueIndex, window).mediaItem.mediaId.toLongOrNull() == songId
                        ) {
                            queueIndex
                        } else {
                            (0 until timeline.windowCount).firstOrNull { i ->
                                timeline.getWindow(i, window).mediaItem.mediaId.toLongOrNull() == songId
                            } ?: -1
                        }
                        if (targetIndex >= 0) {
                            player.seekTo(targetIndex, C.TIME_UNSET)
                            player.prepare()
                            player.play()
                        }
                    }
                }
            }
        }
    }

    fun capturePlaybackSnapshotFromPlayer(
        playWhenReadyOverride: Boolean? = null,
    ): PlaybackQueueSnapshot? {
        val player = engine.masterPlayer
        // A crossfade prepares the incoming player with only a window of the queue. If we
        // persist while that player is master, its timeline is not the queue; persisting it
        // would shrink the restored queue to the window. Use the engine's full queue instead.
        val isWindowed = engine.isUsingWindowedQueue()
        val fullQueue = if (isWindowed) engine.getFullQueue() else null
        val mediaItemCount = fullQueue?.size ?: player.mediaItemCount
        if (mediaItemCount <= 0) {
            return null
        }

        val snapshotItems = playbackSnapshotItemCache.getOrBuild {
            buildPlaybackSnapshotItems(mediaItemCount) { index ->
                fullQueue?.get(index) ?: player.getMediaItemAt(index)
            }
        }

        if (snapshotItems.isEmpty()) {
            return null
        }

        val currentMediaId = player.currentMediaItem?.mediaId
        // player.currentMediaItemIndex is window-relative while a crossfade window is in
        // place, so only trust it when the timeline really is the whole queue.
        val playerIndex = if (isWindowed) engine.getCurrentAbsoluteIndex() else player.currentMediaItemIndex
        val safeCurrentIndex = when {
            playerIndex in snapshotItems.indices &&
                (currentMediaId == null || snapshotItems[playerIndex].mediaId == currentMediaId) -> playerIndex
            currentMediaId != null -> snapshotItems.indexOfFirst { it.mediaId == currentMediaId }
                .takeIf { it >= 0 }
                ?: playerIndex.takeIf { it in snapshotItems.indices }
                ?: 0
            playerIndex in snapshotItems.indices -> playerIndex
            else -> 0
        }

        val safeRepeatMode = when (player.repeatMode) {
            Player.REPEAT_MODE_OFF,
            Player.REPEAT_MODE_ONE,
            Player.REPEAT_MODE_ALL -> player.repeatMode
            else -> Player.REPEAT_MODE_OFF
        }

        return PlaybackQueueSnapshot(
            items = snapshotItems,
            currentMediaId = currentMediaId,
            currentIndex = safeCurrentIndex,
            currentPositionMs = player.currentPosition.coerceAtLeast(0L),
            playWhenReady = playWhenReadyOverride ?: player.playWhenReady,
            repeatMode = safeRepeatMode,
            shuffleEnabled = isManualShuffleEnabled(),
        )
    }

    private fun buildPlaybackSnapshotItems(
        mediaItemCount: Int,
        mediaItemAt: (Int) -> MediaItem,
    ): List<PlaybackQueueItemSnapshot> {
        val snapshotItems = ArrayList<PlaybackQueueItemSnapshot>(mediaItemCount)
        for (index in 0 until mediaItemCount) {
            val mediaItem = mediaItemAt(index)
            val metadata = mediaItem.mediaMetadata
            val playerUri = mediaItem.localConfiguration?.uri?.toString()
            val originalContentUri = metadata.extras
                ?.getString(MediaItemBuilder.EXTERNAL_EXTRA_CONTENT_URI)
            // Persist the provider URI for cloud items. Proxy ports die with the process and an
            // app-private offline file can be removed while this item remains in the queue.
            val uri = selectCanonicalCloudPlaybackUri(playerUri, originalContentUri)
            if (mediaItem.mediaId.isBlank() || uri.isNullOrBlank()) continue

            snapshotItems += PlaybackQueueItemSnapshot(
                mediaId = mediaItem.mediaId,
                uri = uri,
                title = metadata.title?.toString(),
                artist = metadata.artist?.toString(),
                albumTitle = metadata.albumTitle?.toString(),
                artworkUri = resolveStoredArtworkUriString(metadata),
                durationMs = metadata.extras
                    ?.getLong(MediaItemBuilder.EXTERNAL_EXTRA_DURATION)
                    ?.takeIf { it > 0L },
                playlistId = MediaItemBuilder.playlistIdOf(mediaItem),
            )
        }
        return snapshotItems
    }

    suspend fun loadPlaybackQueueSnapshotData(): LoadedPlaybackSnapshot? {
        val snapshot = runCatching {
            userPreferencesRepository.getPlaybackQueueSnapshotOnce()
        }.getOrNull() ?: return null

        if (snapshot.items.isEmpty()) return null

        val restoredItems = snapshot.items.mapNotNull(::buildMediaItemFromSnapshot)
        if (restoredItems.isEmpty()) {
            userPreferencesRepository.setPlaybackQueueSnapshot(null)
            return null
        }

        val resolvedIndex = when {
            snapshot.currentIndex in restoredItems.indices -> snapshot.currentIndex
            !snapshot.currentMediaId.isNullOrBlank() -> {
                restoredItems.indexOfFirst { it.mediaId == snapshot.currentMediaId }
                    .takeIf { it >= 0 } ?: 0
            }
            else -> 0
        }

        val preparedItems = restoredItems.toMutableList()
        preparedItems.getOrNull(resolvedIndex)?.let { currentItem ->
            val resolvedCurrentItem = runCatching { engine.resolveMediaItem(currentItem) }.getOrNull()
            if (resolvedCurrentItem != null && resolvedCurrentItem != currentItem) {
                preparedItems[resolvedIndex] = resolvedCurrentItem
            }
        }

        return LoadedPlaybackSnapshot(
            items = preparedItems,
            startIndex = resolvedIndex,
            positionMs = snapshot.currentPositionMs.coerceAtLeast(0L),
            repeatMode = snapshot.repeatMode,
            shuffleEnabled = snapshot.shuffleEnabled,
            playWhenReady = snapshot.playWhenReady,
        )
    }

    suspend fun restorePlaybackQueueSnapshotIfNeeded() {
        val alreadyHasQueue = withContext(Dispatchers.Main.immediate) {
            engine.masterPlayer.mediaItemCount > 0
        }
        if (alreadyHasQueue) return

        val loaded = loadPlaybackQueueSnapshotData() ?: return

        val allowBackgroundPlayback = runCatching {
            userPreferencesRepository.keepPlayingInBackgroundFlow.first()
        }.getOrDefault(keepPlayingInBackgroundDefault())
        val shouldRestorePlaying = loaded.playWhenReady && allowBackgroundPlayback

        withContext(Dispatchers.Main.immediate) {
            val player = engine.masterPlayer
            if (player.mediaItemCount > 0) {
                return@withContext
            }

            val safeRepeatMode = when (loaded.repeatMode) {
                Player.REPEAT_MODE_OFF,
                Player.REPEAT_MODE_ONE,
                Player.REPEAT_MODE_ALL -> loaded.repeatMode
                else -> Player.REPEAT_MODE_OFF
            }

            setRestoringPlaybackSnapshot(true)
            try {
                player.setMediaItems(
                    loaded.items,
                    loaded.startIndex,
                    loaded.positionMs,
                )
                if (shouldRestorePlaying || loaded.items.size <= PAUSED_RESTORE_PREPARE_QUEUE_LIMIT) {
                    player.prepare()
                }
                player.repeatMode = safeRepeatMode
                player.shuffleModeEnabled = false
                setManualShuffleEnabled(loaded.shuffleEnabled)
                player.playWhenReady = shouldRestorePlaying
            } finally {
                setRestoringPlaybackSnapshot(false)
            }
        }

        Logger.withTag(TAG).i {
            String.format(
                "Restored playback snapshot: items=%d index=%d playWhenReady=%s",
                loaded.items.size,
                loaded.startIndex,
                shouldRestorePlaying,
            )
        }
        onSnapshotRestored()
    }

    private fun buildMediaItemFromSnapshot(snapshotItem: PlaybackQueueItemSnapshot): MediaItem? {
        if (snapshotItem.mediaId.isBlank() || snapshotItem.uri.isBlank()) {
            return null
        }

        val metadataBuilder = MediaMetadata.Builder()
        snapshotItem.title?.takeIf { it.isNotBlank() }?.let { metadataBuilder.setTitle(it) }
        snapshotItem.artist?.takeIf { it.isNotBlank() }?.let { metadataBuilder.setArtist(it) }
        snapshotItem.albumTitle?.takeIf { it.isNotBlank() }?.let { metadataBuilder.setAlbumTitle(it) }
        val restoredArtworkUri = MediaItemBuilder.externalControllerArtworkUri(
            context = context,
            rawArtworkUri = snapshotItem.artworkUri
        )
        restoredArtworkUri?.let { metadataBuilder.setArtworkUri(it) }

        val extras = Bundle().apply {
            putBoolean(
                MediaItemBuilder.EXTERNAL_EXTRA_FLAG,
                snapshotItem.mediaId.startsWith("external:")
            )
            putString(MediaItemBuilder.EXTERNAL_EXTRA_CONTENT_URI, snapshotItem.uri)
            snapshotItem.albumTitle?.takeIf { it.isNotBlank() }?.let {
                putString(MediaItemBuilder.EXTERNAL_EXTRA_ALBUM, it)
            }
            (restoredArtworkUri?.toString() ?: snapshotItem.artworkUri)
                ?.takeIf { it.isNotBlank() }
                ?.let {
                    putString(MediaItemBuilder.EXTERNAL_EXTRA_ALBUM_ART, it)
                }
            snapshotItem.durationMs?.takeIf { it > 0L }?.let {
                putLong(MediaItemBuilder.EXTERNAL_EXTRA_DURATION, it)
            }
            snapshotItem.playlistId?.takeIf { it.isNotBlank() }?.let {
                putString(MediaItemBuilder.EXTRA_PLAYLIST_ID, it)
            }
        }
        metadataBuilder.setExtras(extras)

        return MediaItem.Builder()
            .setMediaId(snapshotItem.mediaId)
            .setUri(MediaItemBuilder.playbackUri(snapshotItem.uri))
            .setMediaMetadata(metadataBuilder.build())
            .build()
    }
}
