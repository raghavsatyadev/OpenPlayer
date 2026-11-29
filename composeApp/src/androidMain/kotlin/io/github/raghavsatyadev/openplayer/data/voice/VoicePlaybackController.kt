package io.github.raghavsatyadev.openplayer.data.voice

import android.content.Context
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.data.repository.MusicRepository
import io.github.raghavsatyadev.openplayer.data.service.MusicNotificationProvider
import io.github.raghavsatyadev.openplayer.utils.MediaItemBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Drives `MusicService` through a short-lived [MediaController] from inside the app, for
 * voice and agent entry points that run without the player UI (AppFunctions, Assistant's
 * play-from-search activity). Being this app's own controller, it gets the custom commands
 * and keeps playlist tags, like the in-app player.
 */
class VoicePlaybackController(
    private val context: Context,
    private val sessionToken: SessionToken,
    private val musicRepository: MusicRepository,
) {
    /** Replaces the queue with [match] and starts playback from its first song. */
    suspend fun play(match: PlaybackMatch) {
        val items = match.songs.map { song ->
            MediaItemBuilder.withPlaylistId(
                MediaItem.Builder().setMediaId(song.id).build(),
                match.playlistId,
            )
        }
        withController { controller ->
            controller.setMediaItems(items, 0, 0L)
            controller.prepare()
            controller.play()
            awaitPlaying(controller)
        }
    }

    /** The song that is playing or paused now, or null when the queue is empty. */
    suspend fun currentSong(): Song? {
        val id = withController { it.currentMediaItem?.mediaId } ?: return null
        return withContext(Dispatchers.IO) { musicRepository.getSongsByIdsOnce(listOf(id)).firstOrNull() }
    }

    /**
     * Flips the current song's favorite state through the session, so the notification,
     * widget and cloud sync update as they do for the heart button. Returns the song and its
     * new state, or null when nothing is loaded.
     */
    suspend fun toggleFavoriteCurrent(): Pair<Song, Boolean>? {
        val song = currentSong() ?: return null
        withController { controller ->
            controller.sendCustomCommand(
                SessionCommand(MusicNotificationProvider.CUSTOM_COMMAND_LIKE, Bundle.EMPTY),
                Bundle.EMPTY,
            ).await()
        }
        val isFavorite = withContext(Dispatchers.IO) {
            song.id in musicRepository.getFavoriteSongIdsOnce()
        }
        return song to isFavorite
    }

    /**
     * Inserts [song] right after the current item. With an empty queue it becomes the queue
     * and starts playing. Returns true when it started playback.
     */
    suspend fun queueNext(song: Song): Boolean = withController { controller ->
        val item = MediaItem.Builder().setMediaId(song.id).build()
        if (controller.mediaItemCount == 0) {
            controller.setMediaItems(listOf(item), 0, 0L)
            controller.prepare()
            controller.play()
            awaitPlaying(controller)
            true
        } else {
            controller.addMediaItem(controller.currentMediaItemIndex + 1, item)
            false
        }
    }

    private suspend fun awaitPlaying(controller: MediaController) {
        withTimeoutOrNull(PLAY_TIMEOUT_MS) {
            while (!controller.isPlaying && controller.playbackState != Player.STATE_ENDED) {
                kotlinx.coroutines.delay(100)
            }
        }
    }

    private suspend fun <T> withController(block: suspend (MediaController) -> T): T =
        withContext(Dispatchers.Main) {
            val controller = MediaController.Builder(context, sessionToken).buildAsync().await()
            try {
                block(controller)
            } finally {
                controller.release()
            }
        }

    private suspend fun <T> ListenableFuture<T>.await(): T = suspendCancellableCoroutine { cont ->
        addListener({
            try {
                cont.resume(get())
            } catch (e: Exception) {
                cont.resumeWithException(e.cause ?: e)
            }
        }, ContextCompat.getMainExecutor(context))
        cont.invokeOnCancellation { cancel(false) }
    }

    private companion object {
        const val PLAY_TIMEOUT_MS = 4_000L
    }
}
