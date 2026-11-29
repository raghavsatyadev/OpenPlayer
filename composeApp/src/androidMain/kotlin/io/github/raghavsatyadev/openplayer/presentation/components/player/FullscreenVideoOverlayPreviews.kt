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

@Preview(widthDp = 640, heightDp = 360)
@Composable
private fun FullscreenVideoOverlayPlayingPreview() {
    OpenPlayerPreview(darkTheme = true) {
        FullscreenVideoOverlayContent(
            title = "Orbiting Amber (Live Session)",
            subtitle = "Aether Waves",
            isPlaying = true,
            positionMs = 84_000L,
            durationMs = 234_000L,
            controlsVisible = true,
            videoSurface = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF1B1F3A), Color(0xFF0E111B))
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "16:9 Video Frame",
                        color = Color.White.copy(alpha = 0.45f),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            },
        )
    }
}
