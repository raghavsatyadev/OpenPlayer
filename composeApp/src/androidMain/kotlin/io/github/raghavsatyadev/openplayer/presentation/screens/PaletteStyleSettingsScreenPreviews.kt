package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.data.preferences.AlbumArtColorAccuracy
import io.github.raghavsatyadev.openplayer.data.preferences.AlbumArtPaletteStyle
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures

@Preview
@Composable
private fun PaletteStyleSettingsScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        PaletteStyleSettingsScreenContent(
            appliedStyle = AlbumArtPaletteStyle.TONAL_SPOT,
            appliedAccuracy = AlbumArtColorAccuracy.DEFAULT,
            currentSong = PreviewFixtures.sampleSongs.first(),
            albumSchemePair = PreviewFixtures.sampleColorSchemePair,
        )
    }
}

@Preview
@Composable
private fun PaletteStyleSettingsScreenDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        PaletteStyleSettingsScreenContent(
            appliedStyle = AlbumArtPaletteStyle.VIBRANT,
            appliedAccuracy = AlbumArtColorAccuracy.MAX,
            currentSong = PreviewFixtures.sampleSongs.first(),
            albumSchemePair = PreviewFixtures.sampleColorSchemePair,
        )
    }
}
