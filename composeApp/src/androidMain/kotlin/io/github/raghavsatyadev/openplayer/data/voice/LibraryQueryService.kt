package io.github.raghavsatyadev.openplayer.data.voice

import android.os.Bundle
import android.provider.MediaStore
import androidx.media3.common.MediaItem
import io.github.raghavsatyadev.openplayer.data.preferences.PlaylistPreferencesRepository
import io.github.raghavsatyadev.openplayer.data.repository.MusicRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

/** Thrown when a play-from-search request matches nothing in the library. */
class NoLibraryMatchException(query: String) : Exception("Nothing in the library matches \"$query\"")

/**
 * Loads the library and builds a [LibraryQueryResolver] for one request. Shared by Media3
 * play-from-search (in `MusicService`) and the AppFunctions entry point.
 */
class LibraryQueryService(
    private val musicRepository: MusicRepository,
    private val playlistRepository: PlaylistPreferencesRepository,
) {
    private val cacheLock = Mutex()
    private var cached: LibraryQueryResolver? = null
    private var cachedAt: TimeSource.Monotonic.ValueTimeMark? = null

    /** A freshly loaded resolver; use for playback, where a stale library would play wrong songs. */
    suspend fun resolver(): LibraryQueryResolver = withContext(Dispatchers.IO) {
        LibraryQueryResolver(
            songs = musicRepository.getAllSongsOnce(),
            playlists = playlistRepository.getPlaylistsOnce(),
        )
    }

    /**
     * A resolver reused for [BROWSE_CACHE_TTL], so the page requests of one browse session (Android
     * Auto asks for the Songs folder page by page) don't each reload and re-sort the library.
     */
    suspend fun browseResolver(): LibraryQueryResolver = cacheLock.withLock {
        val at = cachedAt
        cached?.takeIf { at != null && at.elapsedNow() < BROWSE_CACHE_TTL }
            ?: resolver().also {
                cached = it
                cachedAt = TimeSource.Monotonic.markNow()
            }
    }

    /**
     * Turns a Media3 play-from-search request into id-only items for the session's normal
     * id resolution, or returns null when [requested] is not a search request.
     *
     * A search request is an item with an empty media id and a non-null
     * `requestMetadata.searchQuery`; an empty query means "play anything".
     *
     * @throws NoLibraryMatchException when the query matches nothing, so the caller fails the
     *   request instead of replacing the queue with an empty one.
     */
    suspend fun expandSearchRequest(requested: List<MediaItem>): List<MediaItem>? {
        val searchItem = requested.singleOrNull()?.takeIf(::isSearchRequest) ?: return null
        val metadata = searchItem.requestMetadata
        val query = queryFromAssistant(metadata.searchQuery, metadata.extras)
        val match = resolver().resolve(query)
            ?: throw NoLibraryMatchException(metadata.searchQuery.orEmpty())
        return match.songs.map { MediaItem.Builder().setMediaId(it.id).build() }
    }

    companion object {
        private val BROWSE_CACHE_TTL = 30.seconds

        fun isSearchRequest(item: MediaItem): Boolean =
            item.mediaId.isEmpty() && item.requestMetadata.searchQuery != null

        /** Reads the free text plus the `MediaStore.EXTRA_MEDIA_*` hints Assistant sends. */
        fun queryFromAssistant(query: String?, extras: Bundle?): LibraryQuery = LibraryQuery.parse(
            rawQuery = query,
            focus = extras?.getString(MediaStore.EXTRA_MEDIA_FOCUS),
            title = extras?.getString(MediaStore.EXTRA_MEDIA_TITLE),
            artist = extras?.getString(MediaStore.EXTRA_MEDIA_ARTIST),
            album = extras?.getString(MediaStore.EXTRA_MEDIA_ALBUM),
            playlist = extras?.getString(MediaStore.EXTRA_MEDIA_PLAYLIST),
            genre = extras?.getString(MediaStore.EXTRA_MEDIA_GENRE),
        )

        private val ASSISTANT_KEYS = listOf(
            MediaStore.EXTRA_MEDIA_FOCUS,
            MediaStore.EXTRA_MEDIA_TITLE,
            MediaStore.EXTRA_MEDIA_ARTIST,
            MediaStore.EXTRA_MEDIA_ALBUM,
            MediaStore.EXTRA_MEDIA_PLAYLIST,
            MediaStore.EXTRA_MEDIA_GENRE,
        )

        /** Copies only the string hints the resolver reads, so nothing else crosses the session. */
        fun assistantExtrasOf(from: Bundle?): Bundle {
            val out = Bundle()
            from ?: return out
            ASSISTANT_KEYS.forEach { key -> from.getString(key)?.let { out.putString(key, it) } }
            return out
        }
    }
}
