package io.github.raghavsatyadev.openplayer.data.voice.appfunctions

import androidx.appfunctions.AppFunctionSerializable

/** What started playing after a play or shuffle request. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class PlaybackStarted(
    /** The kind of item playing: SONG, ARTIST, ALBUM, PLAYLIST or LIBRARY. */
    val kind: String,
    /** The matched song title, artist name, album title or playlist name. "All songs" for LIBRARY. */
    val name: String,
    /** The artist of the matched song or album; null for artists, playlists and the library. */
    val artistName: String?,
    /** The title of the song that is playing first. */
    val firstSongTitle: String,
    /** How many songs are now in the play queue. */
    val queueLength: Int,
)

/** A song in the user's library. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class SongSummary(
    /** The song title. */
    val title: String,
    /** The song's artists, comma-separated. */
    val artistName: String,
    /** The album the song belongs to. */
    val albumTitle: String,
)

/** An artist in the user's library. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class ArtistSummary(
    /** The artist name. */
    val name: String,
    /** How many of the artist's songs are in the library. */
    val songCount: Int,
)

/** An album in the user's library. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class AlbumSummary(
    /** The album title. */
    val title: String,
    /** The album artist. */
    val artistName: String,
    /** How many of the album's tracks are in the library. */
    val trackCount: Int,
)

/** A playlist the user made in the app. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class PlaylistSummary(
    /** The playlist name. */
    val name: String,
    /** How many playable songs the playlist holds. */
    val songCount: Int,
)

/** Library items that match a search, best match first in each list. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class LibrarySearchResults(
    /** Songs whose title matches. */
    val songs: List<SongSummary>,
    /** Artists whose name matches. */
    val artists: List<ArtistSummary>,
    /** Albums whose title matches. */
    val albums: List<AlbumSummary>,
    /** Playlists whose name matches. */
    val playlists: List<PlaylistSummary>,
)

/** The favorite state of the current song after a change. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class FavoriteChange(
    /** The song whose favorite state changed. */
    val song: SongSummary,
    /** True when the song is now a favorite, false when it was removed from favorites. */
    val isFavorite: Boolean,
)

/** The result of adding the current song to a playlist. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class PlaylistAddition(
    /** The song that was added. */
    val song: SongSummary,
    /** The playlist the song was added to. */
    val playlistName: String,
    /** True when the song was already in the playlist, so nothing changed. */
    val wasAlreadyInPlaylist: Boolean,
)

/** The result of queueing a song to play next. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class QueuedSong(
    /** The song that was queued. */
    val song: SongSummary,
    /** True when the queue was empty, so the song started playing right away. */
    val startedPlayback: Boolean,
)
