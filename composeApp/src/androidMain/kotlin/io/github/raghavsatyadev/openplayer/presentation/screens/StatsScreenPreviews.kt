package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.AndroidPreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.recap.RecapEntry
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.StatsViewModel
import kotlinx.collections.immutable.persistentListOf

@Preview
@Composable
private fun StatsScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        StatsScreenContent(
            uiState = StatsViewModel.StatsUiState(
                isLoading = false,
                isRefreshing = false,
                summary = AndroidPreviewFixtures.sampleStatsSummary,
            ),
            recapEntries = persistentListOf(RecapEntry(year = 2026, isSoFar = true)),
        )
    }
}

@Preview
@Composable
private fun StatsScreenEmptyDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        StatsScreenContent(
            uiState = StatsViewModel.StatsUiState(
                isLoading = false,
                isRefreshing = false,
                summary = null,
            ),
        )
    }
}
