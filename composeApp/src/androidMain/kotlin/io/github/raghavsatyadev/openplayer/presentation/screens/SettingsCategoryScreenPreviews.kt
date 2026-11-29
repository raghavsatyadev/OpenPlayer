package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.model.SettingsCategory
import io.github.raghavsatyadev.openplayer.presentation.preview.AndroidPreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview

@Preview
@Composable
private fun SettingsCategoryAppearanceLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        SettingsCategoryScreenContent(
            category = SettingsCategory.APPEARANCE,
            uiState = AndroidPreviewFixtures.sampleSettingsUiState,
        )
    }
}

@Preview
@Composable
private fun SettingsCategoryPlaybackDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        SettingsCategoryScreenContent(
            category = SettingsCategory.PLAYBACK,
            uiState = AndroidPreviewFixtures.sampleSettingsUiState,
        )
    }
}

@Preview
@Composable
private fun SettingsCategoryLibraryLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        SettingsCategoryScreenContent(
            category = SettingsCategory.LIBRARY,
            uiState = AndroidPreviewFixtures.sampleSettingsUiState,
        )
    }
}
