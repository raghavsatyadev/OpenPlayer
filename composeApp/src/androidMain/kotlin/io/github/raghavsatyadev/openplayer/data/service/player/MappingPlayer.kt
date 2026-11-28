package io.github.raghavsatyadev.openplayer.data.service.player

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.common.util.UnstableApi
import io.github.raghavsatyadev.openplayer.data.provider.SharedArtworkContentProvider
import io.github.raghavsatyadev.openplayer.utils.MediaItemBuilder

/**
 * Rewrites app-internal artwork URIs on outgoing media items to shareable content URIs, so
 * external session consumers (system media surfaces, notification listeners, etc.) can load
 * the artwork instead of receiving an unreadable custom scheme.
 */
@OptIn(UnstableApi::class)
class MappingPlayer(
    val innerPlayer: Player,
    private val context: Context
) : ForwardingPlayer(innerPlayer) {

    private fun mapMediaItem(mediaItem: MediaItem?, publishesToSession: Boolean = false): MediaItem? {
        if (mediaItem == null) return null
        val artworkUri = mediaItem.mediaMetadata.artworkUri
        val exposedArtworkUri = exposedArtworkUri(artworkUri, mediaItem.mediaId) ?: return mediaItem
        if (publishesToSession) publish(exposedArtworkUri)
        if (exposedArtworkUri == artworkUri) return mediaItem

        val mappedMetadata = mediaItem.mediaMetadata.buildUpon()
            .setArtworkUri(exposedArtworkUri)
            .build()
        return mediaItem.buildUpon()
            .setMediaMetadata(mappedMetadata)
            .build()
    }

    /**
     * Queue items keep the artwork they were built with, so a local song queued (or restored
     * from the saved queue) before it gained art, such as an online cover linked later, has
     * none. Local songs have positive numeric ids (cloud songs use negative ones), and the
     * provider resolves their art when it is opened, so point those at the provider instead.
     */
    private fun exposedArtworkUri(artworkUri: Uri?, mediaId: String?): Uri? {
        if (artworkUri != null) {
            return MediaItemBuilder.externalControllerArtworkUri(
                context = context,
                rawArtworkUri = artworkUri.toString()
            )
        }
        val songId = mediaId?.toLongOrNull()?.takeIf { it > 0L } ?: return null
        return SharedArtworkContentProvider.buildSongUri(context, songId)
    }

    /** The current item's artwork reaches System UI through the platform session metadata. */
    private fun publish(exposedArtworkUri: Uri) {
        SharedArtworkContentProvider.publishSessionArtwork(context.packageName, exposedArtworkUri.toString())
    }

    override fun getCurrentMediaItem(): MediaItem? {
        return mapMediaItem(super.getCurrentMediaItem(), publishesToSession = true)
    }

    override fun getMediaItemAt(index: Int): MediaItem {
        return mapMediaItem(super.getMediaItemAt(index))!!
    }

    override fun getMediaMetadata(): MediaMetadata {
        val metadata = super.getMediaMetadata()
        val artworkUri = metadata.artworkUri
        val exposedArtworkUri = exposedArtworkUri(artworkUri, super.getCurrentMediaItem()?.mediaId)
            ?: return metadata
        publish(exposedArtworkUri)
        if (exposedArtworkUri == artworkUri) return metadata

        return metadata.buildUpon()
            .setArtworkUri(exposedArtworkUri)
            .build()
    }

    override fun getCurrentTimeline(): Timeline {
        val timeline = super.getCurrentTimeline()
        if (timeline.isEmpty) return timeline
        return object : Timeline() {
            override fun getWindowCount(): Int = timeline.windowCount
            override fun getWindow(windowIndex: Int, window: Window, defaultPositionProjectionUs: Long): Window {
                val w = timeline.getWindow(windowIndex, window, defaultPositionProjectionUs)
                w.mediaItem = mapMediaItem(w.mediaItem) ?: MediaItem.EMPTY
                return w
            }
            override fun getPeriodCount(): Int = timeline.periodCount
            override fun getPeriod(periodIndex: Int, period: Period, setIds: Boolean): Period {
                return timeline.getPeriod(periodIndex, period, setIds)
            }
            override fun getIndexOfPeriod(periodUid: Any): Int = timeline.getIndexOfPeriod(periodUid)
            override fun getUidOfPeriod(periodIndex: Int): Any = timeline.getUidOfPeriod(periodIndex)
        }
    }
}
