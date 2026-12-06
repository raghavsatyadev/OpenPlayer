package io.github.raghavsatyadev.openplayer.data.voice

import io.github.raghavsatyadev.openplayer.data.model.Playlist
import io.github.raghavsatyadev.openplayer.data.model.Song
import kotlin.random.Random

/** The kind of thing a [PlaybackMatch] plays. */
enum class MatchKind { SONG, ARTIST, ALBUM, PLAYLIST, GENRE, LIBRARY }

/**
 * A resolved play request: the queue to play, in order, plus a label that names it.
 *
 * @property label the matched song title, artist, album, playlist or genre name.
 * @property subtitle extra context, such as the artist of a matched song or album.
 * @property playlistId set when [kind] is [MatchKind.PLAYLIST].
 */
data class PlaybackMatch(
    val kind: MatchKind,
    val label: String,
    val subtitle: String?,
    val songs: List<Song>,
    val playlistId: String? = null,
)

/** One ranked search hit. */
data class Ranked<T>(val item: T, val score: Int)

/**
 * Resolves free-text library requests to songs, without touching storage, so the same
 * rules serve Media3 play-from-search and AppFunctions and stay unit-testable.
 *
 * Matching is case- and punctuation-insensitive. A candidate matches when it equals the
 * text, starts with it, contains it, or contains every word of it.
 */
class LibraryQueryResolver(
    private val songs: List<Song>,
    private val playlists: List<Playlist>,
    private val random: Random = Random.Default,
) {
    private val songsById: Map<String, Song> by lazy { songs.associateBy { it.id } }

    /** Resolves [query] to a queue, or null when nothing in the library matches. */
    fun resolve(query: LibraryQuery): PlaybackMatch? {
        if (songs.isEmpty()) return null
        if (query.isPlayAnything) return shuffled(libraryMatch(), true)

        // A kind word ("album X") or Assistant focus can be wrong; relax it before giving up.
        val match = resolveStructured(query) ?: resolveFocused(query)
            ?: query.takeIf { it.focus != QueryFocus.ANY }?.let { resolveAny(it.text, null) }
            ?: query.takeIf { it.fullText != it.text }?.let { resolveAny(it.fullText, null) }
        return match?.let { shuffled(it, query.shuffle) }
    }

    fun libraryMatch(): PlaybackMatch =
        PlaybackMatch(MatchKind.LIBRARY, "All songs", null, songs)

    fun searchSongs(text: String, artist: String? = null): List<Ranked<Song>> {
        val t = normalize(text)
        if (t.isEmpty()) return emptyList()
        val a = artist?.let(::normalize)?.takeIf { it.isNotEmpty() }
        return songs.mapNotNull { song ->
            var s = score(normalize(song.title), t)
            if (s == 0) return@mapNotNull null
            if (a != null) {
                val artistScore = artistNames(song).maxOf { score(normalize(it), a) }
                if (artistScore == 0) return@mapNotNull null
                s += artistScore / 4
            }
            Ranked(song, s)
        }.sortedWith(compareByDescending<Ranked<Song>> { it.score }.thenBy { it.item.title.length })
    }

    /** Normalized artist name → display name and songs in album order. */
    private val artistGroups: Map<String, Pair<String, List<Song>>> by lazy {
        val byName = LinkedHashMap<String, Pair<String, MutableList<Song>>>()
        songs.forEach { song ->
            artistNames(song).forEach { name ->
                val key = normalize(name)
                if (key.isNotEmpty()) byName.getOrPut(key) { name to mutableListOf() }.second += song
            }
        }
        byName.mapValues { (_, entry) -> entry.first to albumOrder(entry.second.distinct()) }
    }

    /** [albumKey] → tracks in order. */
    private val albumGroups: Map<String, List<Song>> by lazy {
        songs.groupBy(::albumKey).mapValues { albumOrder(it.value) }
    }

    /** Artists ranked by name, each with all of their songs in album order. */
    fun searchArtists(text: String): List<Ranked<Pair<String, List<Song>>>> {
        val t = normalize(text)
        if (t.isEmpty()) return emptyList()
        return artistGroups.mapNotNull { (key, entry) ->
            val s = score(key, t)
            if (s == 0) null else Ranked(entry, s)
        }.sortedWith(compareByDescending<Ranked<Pair<String, List<Song>>>> { it.score }
            .thenByDescending { it.item.second.size })
    }

    /** Albums ranked by title (optionally narrowed by artist), each with its tracks in order. */
    fun searchAlbums(text: String, artist: String? = null): List<Ranked<List<Song>>> {
        val t = normalize(text)
        if (t.isEmpty()) return emptyList()
        val a = artist?.let(::normalize)?.takeIf { it.isNotEmpty() }
        return albumGroups.values.mapNotNull { tracks ->
            var s = score(normalize(tracks.first().album), t)
            if (s == 0) return@mapNotNull null
            if (a != null) {
                val artistScore = tracks.flatMap(::artistNames).maxOfOrNull { score(normalize(it), a) } ?: 0
                if (artistScore == 0) return@mapNotNull null
                s += artistScore / 4
            }
            Ranked(tracks, s)
        }.sortedWith(compareByDescending<Ranked<List<Song>>> { it.score }.thenByDescending { it.item.size })
    }

    // Browsing (Android Auto and other media browsers): stable keys and sorted lists.

    /** Artist keys ([normalize]d names) with display names, sorted by name. */
    fun artistKeys(): List<Pair<String, String>> = sortedArtistKeys

    private val sortedArtistKeys: List<Pair<String, String>> by lazy {
        artistGroups.map { (key, entry) -> key to entry.first }.sortedBy { it.first.removePrefix("the ") }
    }

    fun artistSongs(key: String): Pair<String, List<Song>>? = artistGroups[key]

    /** Album keys with their tracks, sorted by album title. */
    fun albumKeys(): List<Pair<String, List<Song>>> = sortedAlbumKeys

    private val sortedAlbumKeys: List<Pair<String, List<Song>>> by lazy {
        albumGroups.entries.map { it.key to it.value }.sortedBy { normalize(it.second.first().album) }
    }

    fun albumTracks(key: String): List<Song>? = albumGroups[key]

    /** Every song, sorted by title. */
    fun allSongs(): List<Song> = sortedSongs

    // Sorted once per resolver: the browse tree reuses one resolver across paged requests.
    private val sortedSongs: List<Song> by lazy { songs.sortedBy { normalize(it.title) } }

    fun song(id: String): Song? = songsById[id]

    /** Playlists that have at least one song in the library, in saved order. */
    fun playablePlaylists(): List<Playlist> = playablePlaylistList

    private val playablePlaylistList: List<Playlist> by lazy { playlists.filter { playlistSongs(it).isNotEmpty() } }

    fun playlist(id: String): Playlist? = playlists.firstOrNull { it.id == id }

    /** Playlists ranked by name; empty ones only when [includeEmpty], since they can't play. */
    fun searchPlaylists(text: String, includeEmpty: Boolean = false): List<Ranked<Playlist>> {
        val t = normalize(text)
        if (t.isEmpty()) return emptyList()
        return playlists.mapNotNull { p ->
            val s = score(normalize(p.name), t)
            if (s == 0 || (!includeEmpty && playlistSongs(p).isEmpty())) null else Ranked(p, s)
        }.sortedByDescending { it.score }
    }

    fun searchGenres(text: String): List<Ranked<Pair<String, List<Song>>>> {
        val t = normalize(text)
        if (t.isEmpty()) return emptyList()
        return songs.filter { !it.genre.isNullOrBlank() }
            .groupBy { normalize(it.genre!!) }
            .mapNotNull { (key, tracks) ->
                val s = score(key, t)
                if (s == 0) null else Ranked(tracks.first().genre!! to tracks, s)
            }.sortedByDescending { it.score }
    }

    /** The playlist's songs in playlist order, skipping ids no longer in the library. */
    fun playlistSongs(playlist: Playlist): List<Song> = playlist.songIds.mapNotNull(songsById::get)

    private fun resolveStructured(q: LibraryQuery): PlaybackMatch? {
        q.playlist?.let { name -> searchPlaylists(name).firstOrNull()?.let { return playlistMatch(it.item) } }
        q.album?.let { name -> searchAlbums(name, q.artist).firstOrNull()?.let { return albumMatch(it.item) } }
        q.genre?.takeIf { q.focus == QueryFocus.GENRE || q.text.isBlank() }?.let { name ->
            searchGenres(name).firstOrNull()?.let { return genreMatch(it.item) }
        }
        if (q.focus == QueryFocus.ARTIST || (q.title == null && q.text.isBlank())) {
            q.artist?.let { name -> searchArtists(name).firstOrNull()?.let { return artistMatch(it.item) } }
        }
        return null
    }

    private fun resolveFocused(q: LibraryQuery): PlaybackMatch? {
        val text = q.title ?: q.text
        return when (q.focus) {
            QueryFocus.SONG -> searchSongs(text, q.artist).firstOrNull()?.let { songMatch(it.item) }
            QueryFocus.ARTIST -> searchArtists(q.text).firstOrNull()?.let { artistMatch(it.item) }
            QueryFocus.ALBUM -> searchAlbums(text, q.artist).firstOrNull()?.let { albumMatch(it.item) }
            QueryFocus.PLAYLIST -> searchPlaylists(q.text).firstOrNull()?.let { playlistMatch(it.item) }
            QueryFocus.GENRE -> searchGenres(q.text).firstOrNull()?.let { genreMatch(it.item) }
            QueryFocus.ANY -> resolveAny(q.text, q.title?.let { it to q.artist })
        }
    }

    /**
     * Picks the best match across every kind. On a score tie the order is playlist,
     * artist, album, song, genre: a named playlist is the most deliberate request, and an
     * album that shares a title with one of its songs plays the whole album.
     */
    private fun resolveAny(text: String, titleAndArtist: Pair<String, String?>?): PlaybackMatch? {
        val candidates = mutableListOf<Pair<Int, () -> PlaybackMatch>>()
        if (titleAndArtist != null) {
            val (title, artist) = titleAndArtist
            searchSongs(title, artist).firstOrNull()?.let { candidates += it.score + 5 to { songMatch(it.item) } }
            searchAlbums(title, artist).firstOrNull()?.let { candidates += it.score + 4 to { albumMatch(it.item) } }
        }
        searchPlaylists(text).firstOrNull()?.let { candidates += it.score + 4 to { playlistMatch(it.item) } }
        searchArtists(text).firstOrNull()?.let { candidates += it.score + 3 to { artistMatch(it.item) } }
        searchAlbums(text).firstOrNull()?.let { candidates += it.score + 2 to { albumMatch(it.item) } }
        searchSongs(text).firstOrNull()?.let { candidates += it.score + 1 to { songMatch(it.item) } }
        searchGenres(text).firstOrNull()?.let { candidates += it.score to { genreMatch(it.item) } }
        return candidates.maxByOrNull { it.first }?.second?.invoke()
    }

    /** A matched song plays first, then the rest of its album in track order. */
    fun songMatch(song: Song): PlaybackMatch {
        val album = albumOrder(songs.filter { it.albumId == song.albumId && it.album == song.album })
        val rest = album.dropWhile { it.id != song.id }.drop(1)
        return PlaybackMatch(MatchKind.SONG, song.title, song.displayArtist, listOf(song) + rest)
    }

    private fun artistMatch(entry: Pair<String, List<Song>>) =
        PlaybackMatch(MatchKind.ARTIST, entry.first, null, entry.second)

    private fun albumMatch(tracks: List<Song>): PlaybackMatch {
        val first = tracks.first()
        return PlaybackMatch(MatchKind.ALBUM, first.album, first.albumArtist ?: first.displayArtist, tracks)
    }

    private fun playlistMatch(p: Playlist) =
        PlaybackMatch(MatchKind.PLAYLIST, p.name, null, playlistSongs(p), playlistId = p.id)

    private fun genreMatch(entry: Pair<String, List<Song>>) =
        PlaybackMatch(MatchKind.GENRE, entry.first, null, entry.second.shuffled(random))

    private fun shuffled(match: PlaybackMatch, shuffle: Boolean): PlaybackMatch =
        if (shuffle) match.copy(songs = match.songs.shuffled(random)) else match

    companion object {
        /** Lowercases, turns punctuation into spaces, and collapses whitespace. */
        fun normalize(value: String): String {
            val sb = StringBuilder(value.length)
            var lastSpace = true
            for (c in value.lowercase()) {
                val keep = c.isLetterOrDigit()
                if (keep) {
                    sb.append(c); lastSpace = false
                } else if (c == '\'' || c == '’') {
                    continue // "don't" == "dont"
                } else if (!lastSpace) {
                    sb.append(' '); lastSpace = true
                }
            }
            return sb.toString().trim()
        }

        /**
         * Scores how well [candidate] matches [query]; both already normalized. 0 means no match.
         * Leading articles ("the") are ignored on both sides.
         */
        fun score(candidate: String, query: String): Int {
            if (candidate.isEmpty() || query.isEmpty()) return 0
            val c = candidate.removePrefix("the ")
            val q = query.removePrefix("the ")
            if (c == q) return 100
            if (c.startsWith("$q ") || c.startsWith(q) && q.length >= 4) return 80
            if (" $c ".contains(" $q ")) return 70
            if (q.length >= 4 && c.contains(q)) return 60
            val cWords = c.split(' ').toSet()
            val qWords = q.split(' ').filter { it.isNotEmpty() }
            if (qWords.isNotEmpty() && qWords.all { it in cWords }) return 50
            return 0
        }

        fun artistNames(song: Song): List<String> = buildList {
            song.artists.forEach { add(it.name) }
            add(song.artist)
            song.albumArtist?.let(::add)
        }.filter { it.isNotBlank() }.distinct()

        /** Groups an album's tracks: the same album id and title. */
        fun albumKey(song: Song): String = "${song.albumId}:${normalize(song.album)}"

        fun albumOrder(tracks: List<Song>): List<Song> = tracks.sortedWith(
            compareBy<Song>({ it.album.lowercase() }, { it.discNumber ?: 0 }, { it.trackNumber }, { it.title })
        )
    }
}
