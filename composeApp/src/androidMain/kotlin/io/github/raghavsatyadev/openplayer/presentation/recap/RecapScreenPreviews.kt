package io.github.raghavsatyadev.openplayer.presentation.recap

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.AndroidPreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview

@Preview
@Composable
private fun RecapScreenReadyLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        RecapScreenContent(
            uiState = RecapUiState.Ready(AndroidPreviewFixtures.sampleRecapUiModel),
        )
    }
}

@Preview
@Composable
private fun RecapScreenNotEnoughDataDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        RecapScreenContent(
            uiState = RecapUiState.NotEnoughData(year = 2026),
        )
    }
}
