package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.AndroidPreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.MashupUiState

@Preview
@Composable
private fun MashupScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        MashupScreenContent(
            mashupUiState = AndroidPreviewFixtures.sampleMashupUiState,
        )
    }
}

@Preview
@Composable
private fun MashupScreenDarkEmptyDecksPreview() {
    OpenPlayerPreview(darkTheme = true) {
        MashupScreenContent(
            mashupUiState = MashupUiState(),
        )
    }
}
