package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.data.preferences.UserPreferencesRepository
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview

@Preview
@Composable
private fun WordDelimiterConfigScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        WordDelimiterConfigScreenContent(
            wordDelimiters = UserPreferencesRepository.DEFAULT_ARTIST_WORD_DELIMITERS,
        )
    }
}

@Preview
@Composable
private fun WordDelimiterConfigScreenDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        WordDelimiterConfigScreenContent(
            wordDelimiters = listOf("feat.", "ft.", "vs.", "with"),
        )
    }
}
