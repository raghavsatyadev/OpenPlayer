package io.github.raghavsatyadev.openplayer.data.voice

import androidx.media3.common.MediaItem
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService.LibraryParams
import androidx.media3.session.MediaLibraryService.MediaLibrarySession
import androidx.media3.session.MediaSession.ControllerInfo
import androidx.media3.session.SessionError
import co.touchlab.kermit.Logger
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.SettableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The browse and search half of `MusicService`'s `MediaLibrarySession.Callback`, so the
 * service only forwards one line per callback. Answers come from [LibraryBrowseTree].
 *
 * @param grantArtwork gives the browser's package read access to the items' artwork URIs,
 *   which the artwork provider requires.
 */
class LibrarySessionCallbacks(
    private val tree: LibraryBrowseTree,
    private val scope: CoroutineScope,
    private val grantArtwork: (packageName: String, items: List<MediaItem>) -> Unit,
) {
    /**
     * System UI asks for a "recent" root to resume playback and plays its first playable
     * child, which here would be Shuffle all; decline it, as Media3's demo does
     * (androidx/media#355).
     */
    fun onGetLibraryRoot(params: LibraryParams?): ListenableFuture<LibraryResult<MediaItem>> =
        Futures.immediateFuture(
            if (params?.isRecent == true) {
                LibraryResult.ofError(SessionError.ERROR_NOT_SUPPORTED)
            } else {
                LibraryResult.ofItem(tree.root(), LibraryParams.Builder().setExtras(tree.rootExtras()).build())
            }
        )

    fun onGetChildren(
        browser: ControllerInfo,
        parentId: String,
        page: Int,
        pageSize: Int,
        params: LibraryParams?,
    ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> = future {
        val items = tree.children(parentId, page, pageSize)
            ?: return@future LibraryResult.ofError(SessionError.ERROR_BAD_VALUE)
        grantArtwork(browser.packageName, items)
        LibraryResult.ofItemList(items, params)
    }

    fun onGetItem(browser: ControllerInfo, mediaId: String): ListenableFuture<LibraryResult<MediaItem>> = future {
        val item = tree.item(mediaId) ?: return@future LibraryResult.ofError(SessionError.ERROR_BAD_VALUE)
        grantArtwork(browser.packageName, listOf(item))
        LibraryResult.ofItem(item, null)
    }

    fun onSearch(
        session: MediaLibrarySession,
        browser: ControllerInfo,
        query: String,
        params: LibraryParams?,
    ): ListenableFuture<LibraryResult<Void>> = future {
        val count = tree.search(query).size
        withContext(Dispatchers.Main) { session.notifySearchResultChanged(browser, query, count, params) }
        LibraryResult.ofVoid()
    }

    fun onGetSearchResult(
        browser: ControllerInfo,
        query: String,
        page: Int,
        pageSize: Int,
        params: LibraryParams?,
    ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> = future {
        val items = LibraryBrowseTree.pageOf(tree.search(query), page, pageSize)
        grantArtwork(browser.packageName, items)
        LibraryResult.ofItemList(items, params)
    }

    private fun <T> future(block: suspend () -> T): ListenableFuture<T> {
        val future = SettableFuture.create<T>()
        scope.launch(Dispatchers.IO) {
            try {
                future.set(block())
            } catch (e: Exception) {
                Logger.withTag(TAG).w(e) { "Library request failed" }
                future.setException(e)
            }
        }
        return future
    }

    private companion object {
        const val TAG = "LibrarySessionCallbacks"
    }
}
