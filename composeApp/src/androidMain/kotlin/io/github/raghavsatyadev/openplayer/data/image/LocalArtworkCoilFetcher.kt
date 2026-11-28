package io.github.raghavsatyadev.openplayer.data.image

import android.net.Uri
import coil3.ImageLoader
import coil3.decode.DataSource
import coil3.decode.ImageSource
import coil3.fetch.FetchResult
import coil3.fetch.Fetcher
import coil3.fetch.SourceFetchResult
import coil3.request.Options
import coil3.toAndroidUri
import io.github.raghavsatyadev.openplayer.data.image.online.OnlineCoverRepository
import io.github.raghavsatyadev.openplayer.utils.AlbumArtUtils
import io.github.raghavsatyadev.openplayer.utils.LocalArtworkUri
import okio.Path.Companion.toPath

class LocalArtworkCoilFetcher(
    private val uri: Uri,
    private val options: Options,
    private val onlineCovers: Lazy<OnlineCoverRepository>
) : Fetcher {

    override suspend fun fetch(): FetchResult? {
        val songId = LocalArtworkUri.parseSongId(uri.toString()) ?: return null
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
     */
    class Factory(
        private val onlineCovers: Lazy<OnlineCoverRepository>
    ) : Fetcher.Factory<coil3.Uri> {
        override fun create(data: coil3.Uri, options: Options, imageLoader: ImageLoader): Fetcher? {
            return if (LocalArtworkUri.isLocalArtworkUri(data.toString())) {
                LocalArtworkCoilFetcher(data.toAndroidUri(), options, onlineCovers)
            } else {
                null
            }
        }
    }
}
