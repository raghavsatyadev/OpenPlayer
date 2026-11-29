package io.github.raghavsatyadev.openplayer.data.image

import coil3.ImageLoader
import coil3.decode.DataSource
import coil3.decode.ImageSource
import coil3.fetch.FetchResult
import coil3.fetch.Fetcher
import coil3.fetch.SourceFetchResult
import coil3.request.Options
import io.github.raghavsatyadev.openplayer.data.image.online.OnlineCoverRepository
import io.github.raghavsatyadev.openplayer.data.provider.SharedArtworkContentProvider
import io.github.raghavsatyadev.openplayer.utils.AlbumArtUtils
import io.github.raghavsatyadev.openplayer.utils.LocalArtworkUri
import okio.Path.Companion.toPath

class LocalArtworkCoilFetcher(
    private val songId: Long,
    private val options: Options,
    private val onlineCovers: Lazy<OnlineCoverRepository>
) : Fetcher {

    override suspend fun fetch(): FetchResult? {
        val cachedFile = AlbumArtUtils.ensureAlbumArtCachedFile(
            appContext = options.context,
            songId = songId
        )
        if (cachedFile != null) {
            return SourceFetchResult(
                source = ImageSource(
                    file = cachedFile.absolutePath.toPath(),
                    fileSystem = okio.FileSystem.SYSTEM
                ),
                mimeType = null,
                dataSource = DataSource.DISK
            )
        }

        val onlineFile = onlineCovers.value.coverFor(songId)
        if (onlineFile != null) {
            return SourceFetchResult(
                source = ImageSource(
                    file = onlineFile.absolutePath.toPath(),
                    fileSystem = okio.FileSystem.SYSTEM
                ),
                mimeType = null,
                dataSource = DataSource.NETWORK
            )
        }

        return null
    }

    /**
     * Typed on [coil3.Uri]: Coil 3 maps String models to coil3.Uri, so a factory typed on
     * android.net.Uri never sees the `openplayer_local_art://` strings that list rows pass.
     *
     * Also takes this app's own artwork provider song URIs. The media session hands those to
     * every controller, the app's own included, so the mini and full player load them. Read
     * through the provider they only find covers that are already cached (it must not download:
     * Bluetooth reads it on its main thread), so the current song stayed blank until a list
     * row happened to download its cover. In-process, the download is fine.
     */
    class Factory(
        private val onlineCovers: Lazy<OnlineCoverRepository>
    ) : Fetcher.Factory<coil3.Uri> {
        override fun create(data: coil3.Uri, options: Options, imageLoader: ImageLoader): Fetcher? {
            val uriString = data.toString()
            val songId = LocalArtworkUri.parseSongId(uriString)
                ?: SharedArtworkContentProvider.parseSongId(uriString, options.context.packageName)
                ?: return null
            return LocalArtworkCoilFetcher(songId, options, onlineCovers)
        }
    }
}
