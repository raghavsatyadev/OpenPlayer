package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.CloudDownloadsUiState

@Preview
@Composable
private fun CloudDownloadsScreenPopulatedLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        CloudDownloadsScreenContent(
            state = PreviewFixtures.sampleCloudDownloadsState,
            onBack = {},
            onRemove = {},
            onRetry = {},
        )
    }
}

@Preview
@Composable
private fun CloudDownloadsScreenEmptyDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        CloudDownloadsScreenContent(
            state = CloudDownloadsUiState(),
            onBack = {},
            onRemove = {},
            onRetry = {},
        )
    }
}
