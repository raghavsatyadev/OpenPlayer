package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.PlaylistUiState

@Preview
@Composable
private fun PlaylistDetailScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        PlaylistDetailScreenContent(
            uiState = PlaylistUiState(
                playlists = PreviewFixtures.samplePlaylists,
                currentPlaylistDetails = PreviewFixtures.samplePlaylists.first(),
                currentPlaylistSongs = PreviewFixtures.sampleSongs,
                isLoading = false,
            ),
            playerStableState = PreviewFixtures.sampleStablePlayerState,
        )
    }
}

@Preview
@Composable
private fun PlaylistDetailScreenDarkEmptyPreview() {
    OpenPlayerPreview(darkTheme = true) {
        PlaylistDetailScreenContent(
            uiState = PlaylistUiState(
                playlists = PreviewFixtures.samplePlaylists,
                currentPlaylistDetails = PreviewFixtures.samplePlaylists.last().copy(songIds = emptyList()),
                currentPlaylistSongs = emptyList(),
                isLoading = false,
            ),
            playerStableState = PreviewFixtures.sampleStablePlayerState,
        )
    }
}
