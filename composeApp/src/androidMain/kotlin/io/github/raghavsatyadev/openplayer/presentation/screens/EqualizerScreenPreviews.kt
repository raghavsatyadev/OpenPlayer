package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.data.preferences.UserPreferencesRepository
import io.github.raghavsatyadev.openplayer.presentation.preview.AndroidPreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.ParametricEqUiState

@Preview
@Composable
private fun EqualizerScreenGraphicLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        EqualizerScreenContent(
            uiState = AndroidPreviewFixtures.sampleEqualizerUiState.copy(
                viewMode = UserPreferencesRepository.EqualizerViewMode.HYBRID,
            ),
            parametricState = ParametricEqUiState(enabled = false, available = true),
            systemVolume = 0.72f,
        )
    }
}

@Preview
@Composable
private fun EqualizerScreenParametricDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        EqualizerScreenContent(
            uiState = AndroidPreviewFixtures.sampleEqualizerUiState,
            parametricState = AndroidPreviewFixtures.sampleParametricEqUiState,
            systemVolume = 0.6f,
        )
    }
}
