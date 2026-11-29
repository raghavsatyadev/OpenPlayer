package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures

@Preview
@Composable
private fun QuickFillScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        QuickFillContent(
            songs = PreviewFixtures.sampleSongs,
            customGenres = setOf("Lo-Fi Beats", "Dream Pop"),
            customGenreIcons = emptyMap(),
            onDismiss = {},
            onApply = { _, _ -> },
            onAddCustomGenre = { _, _ -> },
        )
    }
}

@Preview
@Composable
private fun QuickFillScreenDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        QuickFillContent(
            songs = PreviewFixtures.sampleSongs,
            customGenres = setOf("Ambient"),
            customGenreIcons = emptyMap(),
            onDismiss = {},
            onApply = { _, _ -> },
            onAddCustomGenre = { _, _ -> },
        )
    }
}
