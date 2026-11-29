package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.AlbumData
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.GenreDetailListItem
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.GenreDetailUiState

private val sampleGenreDetailUiState = GenreDetailUiState(
    genre = PreviewFixtures.sampleGenres.first(),
    songs = PreviewFixtures.sampleSongs.take(4),
    sortedSongs = PreviewFixtures.sampleSongs.take(4),
    flattenedItems = listOf(
        GenreDetailListItem.ArtistHeader(
            key = "artist-1",
            artistName = PreviewFixtures.sampleArtists.first().name,
            artistImageUrl = null,
        ),
        GenreDetailListItem.AlbumHeader(
            key = "album-1",
            album = AlbumData(
                name = PreviewFixtures.sampleAlbums.first().title,
                artUri = null,
                songs = PreviewFixtures.sampleSongs.take(3),
            ),
            useArtistStyle = true,
        ),
        GenreDetailListItem.SongItem(
            key = "song-1",
            song = PreviewFixtures.sampleSongs[0],
            isFirstInAlbum = true,
            isLastInAlbum = false,
            isLastAlbumInSection = true,
            useArtistStyle = true,
        ),
        GenreDetailListItem.SongItem(
            key = "song-2",
            song = PreviewFixtures.sampleSongs[1],
            isFirstInAlbum = false,
            isLastInAlbum = false,
            isLastAlbumInSection = true,
            useArtistStyle = true,
        ),
        GenreDetailListItem.SongItem(
            key = "song-3",
            song = PreviewFixtures.sampleSongs[2],
            isFirstInAlbum = false,
            isLastInAlbum = true,
            isLastAlbumInSection = true,
            useArtistStyle = true,
        ),
    ),
)

@Preview
@Composable
private fun GenreDetailScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        GenreDetailScreenContent(
            decodedGenreId = "electronic",
            uiState = sampleGenreDetailUiState,
            stablePlayerState = PreviewFixtures.sampleStablePlayerState,
        )
    }
}

@Preview
@Composable
private fun GenreDetailScreenDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        GenreDetailScreenContent(
            decodedGenreId = "electronic",
            uiState = sampleGenreDetailUiState,
            stablePlayerState = PreviewFixtures.sampleStablePlayerState,
        )
    }
}
