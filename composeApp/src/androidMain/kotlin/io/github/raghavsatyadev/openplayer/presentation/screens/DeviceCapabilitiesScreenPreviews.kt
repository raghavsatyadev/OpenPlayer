package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.AndroidPreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview

@Preview
@Composable
private fun DeviceCapabilitiesScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        DeviceCapabilitiesScreenContent(
            state = AndroidPreviewFixtures.sampleDeviceCapabilitiesState,
        )
    }
}

@Preview
@Composable
private fun DeviceCapabilitiesScreenDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        DeviceCapabilitiesScreenContent(
            state = AndroidPreviewFixtures.sampleDeviceCapabilitiesState,
        )
    }
}
