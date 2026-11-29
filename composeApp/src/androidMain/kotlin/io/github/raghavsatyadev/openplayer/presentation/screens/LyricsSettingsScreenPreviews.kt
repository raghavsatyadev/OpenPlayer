package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.AndroidPreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview

@Preview
@Composable
private fun LyricsSettingsScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        LyricsSettingsScreenContent(
            uiState = AndroidPreviewFixtures.sampleSettingsUiState,
        )
    }
}

@Preview
@Composable
private fun LyricsSettingsScreenDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        LyricsSettingsScreenContent(
            uiState = AndroidPreviewFixtures.sampleSettingsUiState.copy(
                lyricsFontSizeSp = 20f,
                lyricsDuetLayoutEnabled = true,
                animatedLyricsBlurEnabled = true,
            ),
        )
    }
}
