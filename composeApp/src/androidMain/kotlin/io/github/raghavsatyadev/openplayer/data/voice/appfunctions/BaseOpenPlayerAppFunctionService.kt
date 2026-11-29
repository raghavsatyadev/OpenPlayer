package io.github.raghavsatyadev.openplayer.data.voice.appfunctions

import androidx.annotation.RequiresApi
import androidx.appfunctions.AppFunctionAppUnknownException
import androidx.appfunctions.AppFunctionDeclaration
import androidx.appfunctions.AppFunctionElementNotFoundException
import androidx.appfunctions.AppFunctionException
import androidx.appfunctions.AppFunctionInvalidArgumentException
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import co.touchlab.kermit.Logger
import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.data.model.isSmartPlaylist
import io.github.raghavsatyadev.openplayer.data.preferences.PlaylistPreferencesRepository
import io.github.raghavsatyadev.openplayer.data.voice.LibraryQueryService
import io.github.raghavsatyadev.openplayer.data.voice.MatchKind
import io.github.raghavsatyadev.openplayer.data.voice.PlaybackMatch
import io.github.raghavsatyadev.openplayer.data.voice.VoicePlaybackController
import kotlinx.coroutines.CancellationException
import org.koin.android.ext.android.inject

/**
 * Exposes OpenPlayer's local music library and playback to on-device agents. KSP generates
 * the concrete `OpenPlayerAppFunctionService` registered in the manifest.
 */
@RequiresApi(36)
@AppFunctionServiceEntryPoint(
    serviceName = "OpenPlayerAppFunctionService",
    appFunctionXmlFileName = "openplayer_app_function_service",
)
abstract class BaseOpenPlayerAppFunctionService : AppFunctionService() {

    private val libraryQueryService: LibraryQueryService by inject()
    private val playback: VoicePlaybackController by inject()
    private val playlistRepository: PlaylistPreferencesRepository by inject()

    /**
     * Plays a song from the user's music library, followed by the rest of its album.
     *
     * @param songTitle The song title, or part of it.
     * @param artistName The song's artist, to pick between songs with the same title.
     * @return The song that started playing and the queue length.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun playSong(songTitle: String, artistName: String? = null): PlaybackStarted = guard {
        val resolver = libraryQueryService.resolver()
        val song = resolver.searchSongs(requireText(songTitle, "songTitle"), artistName)
            .firstOrNull()?.item ?: notFound("song", songTitle)
        start(resolver.songMatch(song))
    }

    /**
     * Plays every song by an artist in the user's music library, in album order.
     *
     * @param artistName The artist name, or part of it.
     * @param shuffle True to play the artist's songs in random order.
     * @return The artist that started playing and the queue length.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun playArtist(artistName: String, shuffle: Boolean = false): PlaybackStarted = guard {
        val resolver = libraryQueryService.resolver()
        val (name, songs) = resolver.searchArtists(requireText(artistName, "artistName"))
            .firstOrNull()?.item ?: notFound("artist", artistName)
        start(PlaybackMatch(MatchKind.ARTIST, name, null, songs), shuffle)
    }

    /**
     * Plays an album from the user's music library in track order.
     *
     * @param albumTitle The album title, or part of it.
     * @param artistName The album's artist, to pick between albums with the same title.
     * @param shuffle True to play the album's tracks in random order.
     * @return The album that started playing and the queue length.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun playAlbum(
        albumTitle: String,
        artistName: String? = null,
        shuffle: Boolean = false,
    ): PlaybackStarted = guard {
        val resolver = libraryQueryService.resolver()
        val tracks = resolver.searchAlbums(requireText(albumTitle, "albumTitle"), artistName)
            .firstOrNull()?.item ?: notFound("album", albumTitle)
        val first = tracks.first()
        start(
            PlaybackMatch(MatchKind.ALBUM, first.album, first.albumArtist ?: first.displayArtist, tracks),
            shuffle,
        )
    }

    /**
     * Plays a playlist the user made in OpenPlayer.
     *
     * @param playlistName The playlist name, or part of it.
     * @param shuffle True to play the playlist in random order.
     * @return The playlist that started playing and the queue length.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun playPlaylist(playlistName: String, shuffle: Boolean = false): PlaybackStarted = guard {
        val resolver = libraryQueryService.resolver()
        val playlist = resolver.searchPlaylists(requireText(playlistName, "playlistName"))
            .firstOrNull()?.item ?: notFound("playlist with songs", playlistName)
        start(
            PlaybackMatch(MatchKind.PLAYLIST, playlist.name, null, resolver.playlistSongs(playlist), playlist.id),
            shuffle,
        )
    }

    /**
     * Plays every song in the user's music library in random order.
     *
     * @return The first song playing and the queue length.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun shuffleLibrary(): PlaybackStarted = guard {
        val resolver = libraryQueryService.resolver()
        val match = resolver.libraryMatch()
        if (match.songs.isEmpty()) throw AppFunctionElementNotFoundException("The music library is empty")
        start(match, shuffle = true)
    }

    /**
     * Adds the song that is playing now to favorites, or removes it if it is already a favorite.
     *
     * @return The song and whether it is now a favorite.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun toggleFavoriteCurrent(): FavoriteChange = guard {
        val (song, isFavorite) = playback.toggleFavoriteCurrent() ?: nothingPlaying()
        FavoriteChange(song.toSummary(), isFavorite)
    }

    /**
     * Adds the song that is playing now to one of the user's playlists.
     *
     * @param playlistName The playlist name, or part of it.
     * @return The song, the playlist, and whether the song was already in it.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun addCurrentToPlaylist(playlistName: String): PlaylistAddition = guard {
        val resolver = libraryQueryService.resolver()
        val playlist = resolver.searchPlaylists(requireText(playlistName, "playlistName"), includeEmpty = true)
            .map { it.item }.firstOrNull { !it.isSmartPlaylist } ?: notFound("editable playlist", playlistName)
        val song = playback.currentSong() ?: nothingPlaying()
        val alreadyThere = song.id in playlist.songIds
        if (!alreadyThere) playlistRepository.addSongsToPlaylist(playlist.id, listOf(song.id))
        PlaylistAddition(song.toSummary(), playlist.name, alreadyThere)
    }

    /**
     * Adds a song from the user's music library to the play queue, right after the current song.
     * Starts playing it when the queue is empty.
     *
     * @param songTitle The song title, or part of it.
     * @param artistName The song's artist, to pick between songs with the same title.
     * @return The queued song and whether it started playing.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun queueNext(songTitle: String, artistName: String? = null): QueuedSong = guard {
        val song = libraryQueryService.resolver()
            .searchSongs(requireText(songTitle, "songTitle"), artistName)
            .firstOrNull()?.item ?: notFound("song", songTitle)
        QueuedSong(song.toSummary(), playback.queueNext(song))
    }

    /**
     * Searches the user's music library for songs, artists, albums and playlists by name.
     *
     * @param searchQuery Words from a song title, artist name, album title or playlist name.
     * @param maxResultsPerType The most results to return for each type; 5 when 0 or less.
     * @return The matching songs, artists, albums and playlists, best match first.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun searchLibrary(searchQuery: String, maxResultsPerType: Int = 0): LibrarySearchResults = guard {
        val text = requireText(searchQuery, "searchQuery")
        val limit = if (maxResultsPerType <= 0) DEFAULT_RESULTS else maxResultsPerType.coerceAtMost(MAX_RESULTS)
        val resolver = libraryQueryService.resolver()
        LibrarySearchResults(
            songs = resolver.searchSongs(text).take(limit).map { it.item.toSummary() },
            artists = resolver.searchArtists(text).take(limit)
                .map { ArtistSummary(it.item.first, it.item.second.size) },
            albums = resolver.searchAlbums(text).take(limit).map {
                val first = it.item.first()
                AlbumSummary(first.album, first.albumArtist ?: first.displayArtist, it.item.size)
            },
            playlists = resolver.searchPlaylists(text, includeEmpty = true).take(limit)
                .map { PlaylistSummary(it.item.name, resolver.playlistSongs(it.item).size) },
        )
    }

    private suspend fun start(match: PlaybackMatch, shuffle: Boolean = false): PlaybackStarted {
        val queue = if (shuffle) match.copy(songs = match.songs.shuffled()) else match
        if (queue.songs.isEmpty()) notFound("playable song for", match.label)
        playback.play(queue)
        return PlaybackStarted(
            kind = queue.kind.name,
            name = queue.label,
            artistName = queue.subtitle,
            firstSongTitle = queue.songs.first().title,
            queueLength = queue.songs.size,
        )
    }

    /** Lets [AppFunctionException]s through and turns anything else into an app error. */
    private suspend fun <T> guard(block: suspend () -> T): T = try {
        block()
    } catch (e: AppFunctionException) {
        throw e
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Logger.withTag(TAG).e(e) { "AppFunction failed" }
        throw AppFunctionAppUnknownException(e.message ?: e.javaClass.simpleName)
    }

    private fun requireText(value: String, name: String): String =
        value.trim().ifEmpty { throw AppFunctionInvalidArgumentException("$name must not be empty") }

    private fun notFound(kind: String, query: String): Nothing =
        throw AppFunctionElementNotFoundException("No $kind matching \"$query\" in the library")

    private fun nothingPlaying(): Nothing =
        throw AppFunctionElementNotFoundException("Nothing is playing or paused")

    private fun Song.toSummary() = SongSummary(
        title = title,
        artistName = displayArtist,
        albumTitle = album,
    )

    private companion object {
        const val TAG = "OpenPlayerAppFunctions"
        const val DEFAULT_RESULTS = 5
        const val MAX_RESULTS = 25
    }
}
