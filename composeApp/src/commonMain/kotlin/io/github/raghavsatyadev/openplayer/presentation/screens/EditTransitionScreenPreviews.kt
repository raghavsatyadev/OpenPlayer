package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.TransitionUiState

@Preview
@Composable
private fun EditTransitionScreenPlaylistLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        EditTransitionScreenContent(
            uiState = PreviewFixtures.sampleTransitionUiState,
            onBackClick = {},
            onSaveClick = {},
            onResetToGlobal = {},
            onEnableOverride = {},
            onModeSelected = {},
            onDurationChange = {},
            onCurveInSelected = {},
            onCurveOutSelected = {},
        )
    }
}

@Preview
@Composable
private fun EditTransitionScreenGlobalDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        EditTransitionScreenContent(
            uiState = TransitionUiState(isLoading = false, playlistId = null),
            onBackClick = {},
            onSaveClick = {},
            onResetToGlobal = {},
            onEnableOverride = {},
            onModeSelected = {},
            onDurationChange = {},
            onCurveInSelected = {},
            onCurveOutSelected = {},
        )
    }
}
