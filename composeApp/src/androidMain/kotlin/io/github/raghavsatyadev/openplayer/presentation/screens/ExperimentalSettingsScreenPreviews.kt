package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.data.preferences.FullPlayerLoadingTweaks
import io.github.raghavsatyadev.openplayer.presentation.preview.AndroidPreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview

@Preview
@Composable
private fun ExperimentalSettingsScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        ExperimentalSettingsScreenContent(
            uiState = AndroidPreviewFixtures.sampleSettingsUiState,
        )
    }
}

@Preview
@Composable
private fun ExperimentalSettingsScreenDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        ExperimentalSettingsScreenContent(
            uiState = AndroidPreviewFixtures.sampleSettingsUiState.copy(
                useAnimatedLyrics = true,
                fullPlayerLoadingTweaks = FullPlayerLoadingTweaks(delayAll = true),
            ),
        )
    }
}
