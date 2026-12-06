package io.github.raghavsatyadev.openplayer.data.voice

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import io.github.raghavsatyadev.openplayer.R
import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.utils.MediaItemBuilder

/**
 * The library tree that media browsers (Android Auto, Assistant, Wear) see through
 * `MusicService`'s `MediaLibrarySession`, plus search and the expansion of a chosen
 * browse item into the songs to queue.
 *
 * Ids look like `op:album/<key>` for a node and `op:album/<key>/<songId>` for a song inside
 * it, so playing that song queues it and the rest of the album after it. Keys and song ids
 * are [Uri.encode]d, so `/` only ever separates parts.
 */
class LibraryBrowseTree(
    private val context: Context,
    private val libraryQueryService: LibraryQueryService,
) {
    fun root(): MediaItem = folder(ROOT, context.getString(R.string.app_name), MediaMetadata.MEDIA_TYPE_FOLDER_MIXED)

    /** Extras for the root's `LibraryParams`: search is supported, and lists show as lists. */
    fun rootExtras(): Bundle = Bundle().apply {
        putBoolean(EXTRA_SEARCH_SUPPORTED, true)
        putInt(EXTRA_CONTENT_STYLE_BROWSABLE, CONTENT_STYLE_LIST)
        putInt(EXTRA_CONTENT_STYLE_PLAYABLE, CONTENT_STYLE_LIST)
    }

    /** The children of [parentId], one page of them, or null when the id is unknown. */
    suspend fun children(parentId: String, page: Int, pageSize: Int): List<MediaItem>? =
        pagedChildren(parentId, page, pageSize)

    /** The item for [mediaId], or null when it no longer exists. */
    suspend fun item(mediaId: String): MediaItem? {
        if (mediaId == ROOT) return root()
        val id = BrowseId.parse(mediaId) ?: return null
        val resolver = libraryQueryService.browseResolver()
        if (id.songId != null) {
            return resolver.song(id.songId)?.let { songItem(mediaId, it) }
        }
        val key = id.key ?: return categories().firstOrNull { it.mediaId == mediaId }
        return when (id.type) {
            ARTIST -> resolver.artistSongs(key)?.let { artistItem(key, it.first, it.second) }
            ALBUM -> resolver.albumTracks(key)?.let { albumItem(key, it) }
            PLAYLIST -> resolver.playlist(key)?.let { playlistItem(key, it.name, resolver.playlistSongs(it)) }
            else -> null
        }
    }

    /** Songs, artists, albums and playlists matching [query], best first. */
    suspend fun search(query: String): List<MediaItem> {
        if (query.isBlank()) return emptyList()
        val resolver = libraryQueryService.resolver()
        return buildList {
            resolver.searchSongs(query).take(SEARCH_SONGS).forEach {
                add(songItem(BrowseId(SONG, null, it.item.id).encode(), it.item))
            }
            resolver.searchArtists(query).take(SEARCH_OTHERS).forEach {
                add(artistItem(LibraryQueryResolver.normalize(it.item.first), it.item.first, it.item.second))
            }
            resolver.searchAlbums(query).take(SEARCH_OTHERS).forEach {
                add(albumItem(LibraryQueryResolver.albumKey(it.item.first()), it.item))
            }
            resolver.searchPlaylists(query).take(SEARCH_OTHERS).forEach {
                add(playlistItem(it.item.id, it.item.name, resolver.playlistSongs(it.item)))
            }
        }
    }

    /**
     * The songs to queue for a played browse id, the chosen song first; null when [mediaId]
     * is not a browse id, empty when it no longer matches anything.
     */
    suspend fun songsFor(mediaId: String): List<Song>? {
        val id = BrowseId.parse(mediaId) ?: return null
        val resolver = libraryQueryService.resolver()
        val list = when (id.type) {
            SHUFFLE -> return resolver.libraryMatch().songs.shuffled()
            SONG -> return id.songId?.let(resolver::song)?.let { resolver.songMatch(it).songs }.orEmpty()
            SONGS -> resolver.allSongs()
            ARTIST -> id.key?.let(resolver::artistSongs)?.second
            ALBUM -> id.key?.let(resolver::albumTracks)
            PLAYLIST -> id.key?.let(resolver::playlist)?.let(resolver::playlistSongs)
            else -> null
        }.orEmpty()
        val start = id.songId ?: return list
        return list.dropWhile { it.id != start }
    }

    /**
     * Turns a play request that holds a search query or browse ids into id-only song items
     * for the session's normal id resolution; null when it holds neither.
     *
     * One browse item expands to its whole list from the chosen song on. In a longer request
     * each song item stays one song, so the result keeps the request's size and start index.
     *
     * @throws NoLibraryMatchException when nothing matches, so the caller fails the request
     *   instead of replacing the queue with an empty one.
     */
    suspend fun expandRequest(requested: List<MediaItem>): List<MediaItem>? {
        libraryQueryService.expandSearchRequest(requested)?.let { return it }
        if (requested.none { isBrowseId(it.mediaId) }) return null
        val single = requested.size == 1
        val ids = requested.flatMap { item ->
            val songId = BrowseId.parse(item.mediaId)?.songId
            when {
                !isBrowseId(item.mediaId) -> listOf(item.mediaId)
                !single && songId != null -> listOf(songId)
                else -> songsFor(item.mediaId).orEmpty().map { it.id }
            }
        }
        if (ids.isEmpty()) throw NoLibraryMatchException(requested.first().mediaId)
        return ids.map { MediaItem.Builder().setMediaId(it).build() }
    }

    /**
     * One page of [parentId]'s children. The page is cut from the raw list before any item is
     * built, so a 1,500-song folder builds (and later grants artwork for) one page of items.
     */
    private suspend fun pagedChildren(parentId: String, page: Int, pageSize: Int): List<MediaItem>? {
        if (parentId == ROOT) return pageOf(categories(), page, pageSize)
        val id = BrowseId.parse(parentId) ?: return null
        if (id.songId != null) return null
        val resolver = libraryQueryService.browseResolver()
        val key = id.key
        return when (id.type) {
            ARTISTS -> pageOf(resolver.artistKeys(), page, pageSize).map { (k, name) ->
                artistItem(k, name, resolver.artistSongs(k)?.second.orEmpty())
            }
            ALBUMS -> pageOf(resolver.albumKeys(), page, pageSize).map { (k, tracks) -> albumItem(k, tracks) }
            PLAYLISTS -> pageOf(resolver.playablePlaylists(), page, pageSize)
                .map { playlistItem(it.id, it.name, resolver.playlistSongs(it)) }
            SONGS -> pageOf(resolver.allSongs(), page, pageSize)
                .map { songItem(BrowseId(SONGS, null, it.id).encode(), it) }
            ARTIST -> key?.let(resolver::artistSongs)?.second?.let { pageOf(it, page, pageSize) }
                ?.map { songItem(BrowseId(ARTIST, key, it.id).encode(), it) }
            ALBUM -> key?.let(resolver::albumTracks)?.let { pageOf(it, page, pageSize) }
                ?.map { songItem(BrowseId(ALBUM, key, it.id).encode(), it) }
            PLAYLIST -> key?.let(resolver::playlist)?.let(resolver::playlistSongs)?.let { pageOf(it, page, pageSize) }
                ?.map { songItem(BrowseId(PLAYLIST, key, it.id).encode(), it) }
            else -> null
        }
    }

    private fun categories(): List<MediaItem> = listOf(
        folder(BrowseId(SHUFFLE).encode(), context.getString(R.string.voice_browse_shuffle),
            MediaMetadata.MEDIA_TYPE_PLAYLIST, browsable = false, playable = true),
        folder(BrowseId(PLAYLISTS).encode(), context.getString(R.string.voice_browse_playlists),
            MediaMetadata.MEDIA_TYPE_FOLDER_PLAYLISTS),
        folder(BrowseId(ARTISTS).encode(), context.getString(R.string.voice_browse_artists),
            MediaMetadata.MEDIA_TYPE_FOLDER_ARTISTS),
        folder(BrowseId(ALBUMS).encode(), context.getString(R.string.voice_browse_albums),
            MediaMetadata.MEDIA_TYPE_FOLDER_ALBUMS),
        folder(BrowseId(SONGS).encode(), context.getString(R.string.voice_browse_songs),
            MediaMetadata.MEDIA_TYPE_FOLDER_MIXED),
    )

    private fun artistItem(key: String, name: String, songs: List<Song>) = folder(
        BrowseId(ARTIST, key).encode(), name, MediaMetadata.MEDIA_TYPE_ARTIST,
        playable = true, subtitle = songCount(songs.size), art = songs.firstOrNull(),
    )

    private fun albumItem(key: String, tracks: List<Song>): MediaItem {
        val first = tracks.first()
        return folder(
            BrowseId(ALBUM, key).encode(), first.album, MediaMetadata.MEDIA_TYPE_ALBUM,
            playable = true, subtitle = first.albumArtist ?: first.displayArtist, art = first,
        )
    }

    private fun playlistItem(id: String, name: String, songs: List<Song>) = folder(
        BrowseId(PLAYLIST, id).encode(), name, MediaMetadata.MEDIA_TYPE_PLAYLIST,
        playable = songs.isNotEmpty(), subtitle = songCount(songs.size), art = songs.firstOrNull(),
    )

    private fun songItem(mediaId: String, song: Song): MediaItem = MediaItem.Builder()
        .setMediaId(mediaId)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(song.title)
                .setArtist(song.displayArtist)
                .setAlbumTitle(song.album)
                .setArtworkUri(artworkOf(song))
                .setIsBrowsable(false)
                .setIsPlayable(true)
                .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
                .build()
        )
        .build()

    private fun folder(
        mediaId: String,
        title: String,
        mediaType: Int,
        browsable: Boolean = true,
        playable: Boolean = false,
        subtitle: String? = null,
        art: Song? = null,
    ): MediaItem = MediaItem.Builder()
        .setMediaId(mediaId)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(title)
                .setSubtitle(subtitle)
                .setArtworkUri(art?.let(::artworkOf))
                .setIsBrowsable(browsable)
                .setIsPlayable(playable)
                .setMediaType(mediaType)
                .build()
        )
        .build()

    private fun artworkOf(song: Song): Uri? =
        MediaItemBuilder.externalControllerArtworkUri(context, song.albumArtUriString)

    private fun songCount(count: Int): String =
        context.resources.getQuantityString(R.plurals.song_count, count, count)

    /** A parsed browse id: `op:<type>[/<key>[/<songId>]]`, or `op:song/-/<songId>`. */
    private data class BrowseId(val type: String, val key: String? = null, val songId: String? = null) {
        fun encode(): String = buildString {
            append(PREFIX).append(type)
            if (key != null || songId != null) append('/').append(key?.let(Uri::encode) ?: NO_KEY)
            if (songId != null) append('/').append(Uri.encode(songId))
        }

        companion object {
            fun parse(mediaId: String): BrowseId? {
                if (!mediaId.startsWith(PREFIX)) return null
                val parts = mediaId.removePrefix(PREFIX).split('/')
                if (parts.size > 3 || parts[0] !in TYPES) return null
                val key = parts.getOrNull(1)?.takeIf { it != NO_KEY }?.let(Uri::decode)
                return BrowseId(parts[0], key, parts.getOrNull(2)?.let(Uri::decode))
            }
        }
    }

    companion object {
        const val ROOT = "op:root"
        private const val PREFIX = "op:"
        private const val NO_KEY = "-"

        private const val SHUFFLE = "shuffle"
        private const val ARTISTS = "artists"
        private const val ALBUMS = "albums"
        private const val PLAYLISTS = "playlists"
        private const val SONGS = "songs"
        private const val ARTIST = "artist"
        private const val ALBUM = "album"
        private const val PLAYLIST = "playlist"
        private const val SONG = "song"
        private val TYPES = setOf(SHUFFLE, ARTISTS, ALBUMS, PLAYLISTS, SONGS, ARTIST, ALBUM, PLAYLIST, SONG)

        private const val SEARCH_SONGS = 10
        private const val SEARCH_OTHERS = 5

        // androidx.media.utils.MediaConstants keys, which Android Auto reads.
        private const val EXTRA_SEARCH_SUPPORTED = "android.media.browse.SEARCH_SUPPORTED"
        private const val EXTRA_CONTENT_STYLE_BROWSABLE = "android.media.browse.CONTENT_STYLE_BROWSABLE_HINT"
        private const val EXTRA_CONTENT_STYLE_PLAYABLE = "android.media.browse.CONTENT_STYLE_PLAYABLE_HINT"
        private const val CONTENT_STYLE_LIST = 1

        /** One page of [all]; everything when [pageSize] is unset or unbounded. */
        fun <T> pageOf(all: List<T>, page: Int, pageSize: Int): List<T> {
            if (pageSize <= 0 || pageSize == Int.MAX_VALUE) return all
            val from = page.toLong() * pageSize
            if (page < 0 || from >= all.size) return emptyList()
            return all.subList(from.toInt(), minOf(all.size.toLong(), from + pageSize).toInt())
        }

        /** True for ids this tree hands out, which must be expanded before playing. */
        fun isBrowseId(mediaId: String): Boolean = mediaId.startsWith(PREFIX)
    }
}
