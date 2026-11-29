package io.github.raghavsatyadev.openplayer.presentation.components.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview

@Preview(widthDp = 280, heightDp = 158)
@Composable
private fun PipVideoOverlayPreview() {
    OpenPlayerPreview(darkTheme = true) {
        PipVideoOverlayContent {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFF28355E), Color(0xFF0B0E17))
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "PiP Video",
                    color = Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
