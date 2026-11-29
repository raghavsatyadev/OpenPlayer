package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.AlbumDetailUiState

@Preview
@Composable
private fun AlbumDetailScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        AlbumDetailScreenContent(
            uiState = AlbumDetailUiState(
                album = PreviewFixtures.sampleAlbums.first(),
                songs = PreviewFixtures.sampleSongs.take(4),
                isLoading = false,
            ),
            stablePlayerState = PreviewFixtures.sampleStablePlayerState,
            allArtists = PreviewFixtures.sampleArtists,
        )
    }
}

@Preview
@Composable
private fun AlbumDetailScreenDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        AlbumDetailScreenContent(
            uiState = AlbumDetailUiState(
                album = PreviewFixtures.sampleAlbums.first(),
                songs = PreviewFixtures.sampleSongs.take(4),
                isLoading = false,
            ),
            stablePlayerState = PreviewFixtures.sampleStablePlayerState,
            allArtists = PreviewFixtures.sampleArtists,
        )
    }
}
