package io.github.raghavsatyadev.openplayer.data.voice

import io.github.raghavsatyadev.openplayer.data.model.ArtistRef
import io.github.raghavsatyadev.openplayer.data.model.Playlist
import io.github.raghavsatyadev.openplayer.data.model.Song
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LibraryQueryResolverTest {

    private fun song(
        id: String,
        title: String,
        artist: String,
        album: String,
        albumId: Long,
        track: Int = 0,
        genre: String? = null,
        featured: List<String> = emptyList(),
    ) = Song.emptySong().copy(
        id = id,
        title = title,
        artist = artist,
        artists = (listOf(artist) + featured).mapIndexed { i, n -> ArtistRef(i.toLong(), n, i == 0) },
        album = album,
        albumId = albumId,
        trackNumber = track,
        genre = genre,
    )

    private val library = listOf(
        song("1", "Bohemian Rhapsody", "Queen", "A Night at the Opera", 10, 11, "Rock"),
        song("2", "Love of My Life", "Queen", "A Night at the Opera", 10, 9, "Rock"),
        song("3", "Death on Two Legs", "Queen", "A Night at the Opera", 10, 1, "Rock"),
        song("4", "Thriller", "Michael Jackson", "Thriller", 20, 4, "Pop"),
        song("5", "Beat It", "Michael Jackson", "Thriller", 20, 5, "Pop"),
        song("6", "Billie Jean", "Michael Jackson", "Thriller", 20, 6, "Pop"),
        song("7", "Don't Stop Me Now", "Queen", "Jazz", 30, 12, "Rock"),
        song("8", "Under Pressure", "Queen", "Hot Space", 40, 11, "Rock", featured = listOf("David Bowie")),
        song("9", "So What", "Miles Davis", "Kind of Blue", 50, 1, "Jazz"),
    )

    private val playlists = listOf(
        Playlist(id = "p1", name = "Morning Run", songIds = listOf("5", "7", "missing")),
        Playlist(id = "p2", name = "Empty", songIds = listOf("missing")),
    )

    private val resolver = LibraryQueryResolver(library, playlists, Random(42))

    private fun resolve(raw: String, focus: String? = null) =
        resolver.resolve(LibraryQuery.parse(raw, focus = focus))

    @Test
    fun parseStripsPlayShuffleAndAppName() {
        val q = LibraryQuery.parse("Shuffle songs by Queen on OpenPlayer")
        assertTrue(q.shuffle)
        assertEquals(QueryFocus.ARTIST, q.focus)
        assertEquals("queen", q.text)
    }

    @Test
    fun parseSplitsTitleByArtist() {
        val q = LibraryQuery.parse("play bohemian rhapsody by queen")
        assertEquals("bohemian rhapsody", q.title)
        assertEquals("queen", q.artist)
    }

    @Test
    fun parseReadsAssistantFocusExtra() {
        assertEquals(QueryFocus.ALBUM, LibraryQuery.parse("thriller", focus = LibraryQuery.FOCUS_ALBUM).focus)
        assertEquals(QueryFocus.ANY, LibraryQuery.parse("thriller", focus = "vnd.android.cursor.item/*").focus)
    }

    @Test
    fun emptyQueryShufflesWholeLibrary() {
        val match = resolve("")!!
        assertEquals(MatchKind.LIBRARY, match.kind)
        assertEquals(library.size, match.songs.size)
    }

    @Test
    fun songMatchPlaysSongThenRestOfAlbum() {
        val match = resolve("love of my life")!!
        assertEquals(MatchKind.SONG, match.kind)
        assertEquals(listOf("2", "1"), match.songs.map { it.id })
    }

    @Test
    fun titleByArtistPicksTheSong() {
        val match = resolve("under pressure by david bowie")!!
        assertEquals(MatchKind.SONG, match.kind)
        assertEquals("8", match.songs.first().id)
    }

    @Test
    fun artistNamePlaysArtistInAlbumOrder() {
        val match = resolve("queen")!!
        assertEquals(MatchKind.ARTIST, match.kind)
        assertEquals("Queen", match.label)
        assertEquals(listOf("3", "2", "1", "8", "7"), match.songs.map { it.id })
    }

    @Test
    fun featuredArtistIsFound() {
        val match = resolve("songs by david bowie")!!
        assertEquals(MatchKind.ARTIST, match.kind)
        assertEquals(listOf("8"), match.songs.map { it.id })
    }

    @Test
    fun albumWinsTieWithSameNamedSong() {
        val match = resolve("thriller")!!
        assertEquals(MatchKind.ALBUM, match.kind)
        assertEquals(listOf("4", "5", "6"), match.songs.map { it.id })
    }

    @Test
    fun songFocusPicksSongOverAlbum() {
        val match = resolve("thriller", focus = LibraryQuery.FOCUS_SONG)!!
        assertEquals(MatchKind.SONG, match.kind)
        assertEquals("4", match.songs.first().id)
    }

    @Test
    fun playlistByNameSkipsMissingSongs() {
        val match = resolve("my morning run playlist")!!
        assertEquals(MatchKind.PLAYLIST, match.kind)
        assertEquals("p1", match.playlistId)
        assertEquals(listOf("5", "7"), match.songs.map { it.id })
    }

    @Test
    fun emptyPlaylistIsNotAMatch() {
        assertNull(resolve("playlist empty"))
    }

    @Test
    fun punctuationAndCaseAreIgnored() {
        assertEquals("7", resolve("DONT STOP ME NOW")!!.songs.first().id)
    }

    @Test
    fun genreFocusPlaysGenre() {
        val match = resolve("genre pop")!!
        assertEquals(MatchKind.GENRE, match.kind)
        assertEquals(setOf("4", "5", "6"), match.songs.map { it.id }.toSet())
    }

    @Test
    fun jazzPrefersExactAlbumOverGenre() {
        // "Jazz" is both an album and a genre; the album wins the tie.
        assertEquals(MatchKind.ALBUM, resolve("jazz")!!.kind)
    }

    @Test
    fun wrongKindWordFallsBackToAnyKind() {
        // No album is called "Bohemian Rhapsody"; the song still plays.
        val match = resolve("album bohemian rhapsody")!!
        assertEquals(MatchKind.SONG, match.kind)
        assertEquals("1", match.songs.first().id)
    }

    @Test
    fun shuffleKeepsTheSameSongs() {
        val match = resolve("shuffle queen")!!
        assertEquals(5, match.songs.size)
        assertEquals(setOf("1", "2", "3", "7", "8"), match.songs.map { it.id }.toSet())
    }

    @Test
    fun noMatchReturnsNull() {
        assertNull(resolve("nonexistent band xyz"))
    }

    @Test
    fun emptyLibraryReturnsNull() {
        assertNull(LibraryQueryResolver(emptyList(), emptyList()).resolve(LibraryQuery.parse("")))
    }

    @Test
    fun scoreRanksExactAbovePrefixAboveWords() {
        val q = "beat it"
        assertTrue(LibraryQueryResolver.score("beat it", q) > LibraryQueryResolver.score("beat it remix", q))
        assertTrue(LibraryQueryResolver.score("beat it remix", q) > LibraryQueryResolver.score("it was a beat", q))
        assertEquals(0, LibraryQueryResolver.score("beatles", "beat it"))
    }

    @Test
    fun browseListsAreSortedAndKeyed() {
        val artists = resolver.artistKeys()
        assertEquals(listOf("david bowie", "michael jackson", "miles davis", "queen"), artists.map { it.first })
        // Album order: albums by title, then track number.
        assertEquals(listOf("3", "2", "1", "8", "7"), resolver.artistSongs("queen")!!.second.map { it.id })
        val albums = resolver.albumKeys()
        assertEquals(listOf("A Night at the Opera", "Hot Space", "Jazz", "Kind of Blue", "Thriller"),
            albums.map { it.second.first().album })
        assertEquals(listOf("3", "2", "1"), resolver.albumTracks(albums.first().first)!!.map { it.id })
        assertEquals("Beat It", resolver.allSongs().first().title)
        assertEquals(listOf("p1"), resolver.playablePlaylists().map { it.id })
        assertEquals("Morning Run", resolver.playlist("p1")?.name)
        assertEquals("Thriller", resolver.song("4")?.title)
    }
}
