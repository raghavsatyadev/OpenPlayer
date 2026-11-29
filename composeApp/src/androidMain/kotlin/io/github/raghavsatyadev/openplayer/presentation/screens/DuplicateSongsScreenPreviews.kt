package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.DuplicateSongsUiState

@Preview
@Composable
private fun DuplicateSongsScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        DuplicateSongsScreenContent(
            uiState = PreviewFixtures.sampleDuplicateSongsState,
            onBackClick = {},
            onSongClick = { _, _ -> },
        )
    }
}

@Preview
@Composable
private fun DuplicateSongsScreenEmptyDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        DuplicateSongsScreenContent(
            uiState = DuplicateSongsUiState(isLoading = false, groups = emptyList()),
            onBackClick = {},
            onSongClick = { _, _ -> },
        )
    }
}
