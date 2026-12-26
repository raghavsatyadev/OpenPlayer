package io.github.raghavsatyadev.openplayer.presentation.viewmodel

import androidx.compose.runtime.Immutable
import io.github.raghavsatyadev.openplayer.data.model.Song
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** The tracks of the centred home shelf album, kept together with its title so the two never disagree. */
@Immutable
data class HomeAlbumTracks(
    val albumId: Long,
    val title: String,
    val songs: ImmutableList<Song>,
)

/** Explicit state for the centred home shelf album's tracks. */
@Immutable
sealed interface HomeAlbumTracksState {
    /** No album is selected (e.g. library has no albums). */
    data object Idle : HomeAlbumTracksState

    /** Songs for [albumId] are loading; keeps the album header stable and retains previous tracks without collapsing the list. */
    data class Loading(
        val albumId: Long,
        val title: String,
        val previousSongs: ImmutableList<Song> = persistentListOf(),
    ) : HomeAlbumTracksState

    /** Songs for [albumId] loaded and non-empty. */
    data class Loaded(val tracks: HomeAlbumTracks) : HomeAlbumTracksState

    /** Songs for [albumId] loaded, but the album has no songs. */
    data class Empty(val albumId: Long) : HomeAlbumTracksState
}
