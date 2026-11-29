package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.data.model.PlaylistShapeType
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview

@Preview
@Composable
private fun CreatePlaylistScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        CreatePlaylistStepContent()
    }
}

@Preview
@Composable
private fun EditPlaylistScreenDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        EditPlaylistContent(
            initialName = "Late Night Synth",
            initialImageUri = null,
            initialColor = 0xFF3F51B5.toInt(),
            initialIconName = "MusicNote",
            initialShapeType = PlaylistShapeType.Circle,
            initialShapeDetail1 = null,
            initialShapeDetail2 = null,
            initialShapeDetail3 = null,
            initialShapeDetail4 = null,
            onDismiss = {},
            onSave = { _, _, _, _, _, _, _, _, _, _, _, _ -> },
        )
    }
}
