package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.ArtistAlbumSection
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.ArtistDetailUiState

private val sampleArtistDetailUiState = ArtistDetailUiState(
    artist = PreviewFixtures.sampleArtists.first(),
    songs = PreviewFixtures.sampleSongs.take(4),
    albumSections = listOf(
        ArtistAlbumSection(
            albumId = PreviewFixtures.sampleAlbums[0].id,
            title = PreviewFixtures.sampleAlbums[0].title,
            year = PreviewFixtures.sampleAlbums[0].year,
            albumArtUriString = null,
            songs = PreviewFixtures.sampleSongs.take(2),
        ),
        ArtistAlbumSection(
            albumId = PreviewFixtures.sampleAlbums[1].id,
            title = PreviewFixtures.sampleAlbums[1].title,
            year = PreviewFixtures.sampleAlbums[1].year,
            albumArtUriString = null,
            songs = PreviewFixtures.sampleSongs.drop(2).take(2),
        ),
    ),
    albumsCollapsedByDefault = false,
    isLoading = false,
)

@Preview
@Composable
private fun ArtistDetailScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        ArtistDetailScreenContent(
            uiState = sampleArtistDetailUiState,
            stablePlayerState = PreviewFixtures.sampleStablePlayerState,
        )
    }
}

@Preview
@Composable
private fun ArtistDetailScreenDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        ArtistDetailScreenContent(
            uiState = sampleArtistDetailUiState,
            stablePlayerState = PreviewFixtures.sampleStablePlayerState,
        )
    }
}
