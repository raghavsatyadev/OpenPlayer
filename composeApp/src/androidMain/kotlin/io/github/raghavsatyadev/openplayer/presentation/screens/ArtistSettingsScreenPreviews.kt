package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.ArtistSettingsUiState

@Preview
@Composable
private fun ArtistSettingsScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        ArtistSettingsScreenContent(
            uiState = ArtistSettingsUiState(),
        )
    }
}

@Preview
@Composable
private fun ArtistSettingsScreenDarkRescanPreview() {
    OpenPlayerPreview(darkTheme = true) {
        ArtistSettingsScreenContent(
            uiState = ArtistSettingsUiState(
                extractArtistsFromTitle = true,
                groupByAlbumArtist = true,
                albumsCollapsedByDefault = true,
                rescanRequired = true,
            ),
        )
    }
}
