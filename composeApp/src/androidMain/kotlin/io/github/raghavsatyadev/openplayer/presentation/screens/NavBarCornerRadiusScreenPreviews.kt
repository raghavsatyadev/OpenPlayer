package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview

@Preview
@Composable
private fun NavBarCornerRadiusScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        NavBarCornerRadiusContent(
            initialRadius = 28f,
            onRadiusChange = {},
            onDone = {},
            onBack = {},
            isFullWidth = false,
            isCompactMode = false,
        )
    }
}

@Preview
@Composable
private fun NavBarCornerRadiusScreenFullWidthDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        NavBarCornerRadiusContent(
            initialRadius = 18f,
            onRadiusChange = {},
            onDone = {},
            onBack = {},
            isFullWidth = true,
            isCompactMode = true,
        )
    }
}
