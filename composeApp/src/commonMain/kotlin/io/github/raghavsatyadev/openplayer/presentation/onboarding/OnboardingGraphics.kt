package io.github.raghavsatyadev.openplayer.presentation.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.components.PreviewHost
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

/**
 * Animated Canvas player stage illustrating OpenPlayer's swipe-to-seek timeline,
 * side brightness/volume gesture bars, audio rhythm spectrum, and floating PiP badge.
 */
@Composable
fun PlayerGestureStageGraphic(
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    secondaryColor: Color = MaterialTheme.colorScheme.tertiary,
) {
    val transition = rememberInfiniteTransition(label = "openplayer_gesture_stage")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "gesture_phase",
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val frameW = w * 0.84f
        val frameH = h * 0.72f
        val left = (w - frameW) / 2f
        val top = (h - frameH) / 2f
        val corner = 18.dp.toPx()

        // Viewport backdrop with ambient radial wash.
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.16f),
                    secondaryColor.copy(alpha = 0.12f),
                ),
                start = Offset(left, top),
                end = Offset(left + frameW, top + frameH),
            ),
            topLeft = Offset(left, top),
            size = Size(frameW, frameH),
            cornerRadius = CornerRadius(corner),
        )
        drawRoundRect(
            color = accentColor.copy(alpha = 0.42f),
            topLeft = Offset(left, top),
            size = Size(frameW, frameH),
            cornerRadius = CornerRadius(corner),
            style = Stroke(width = 2.dp.toPx()),
        )

        val wave = (sin(phase * 2f * PI.toFloat()) + 1f) * 0.5f

        // Left-edge vertical brightness gesture bar.
        val barTop = top + frameH * 0.22f
        val barBottom = top + frameH * 0.68f
        val leftBarX = left + frameW * 0.09f
        drawLine(
            color = accentColor.copy(alpha = 0.24f),
            start = Offset(leftBarX, barTop),
            end = Offset(leftBarX, barBottom),
            strokeWidth = 5.dp.toPx(),
            cap = StrokeCap.Round,
        )
        val brightFillTop = barBottom - (barBottom - barTop) * (0.35f + 0.55f * wave)
        drawLine(
            color = accentColor,
            start = Offset(leftBarX, brightFillTop),
            end = Offset(leftBarX, barBottom),
            strokeWidth = 5.dp.toPx(),
            cap = StrokeCap.Round,
        )

        // Right-edge vertical volume gesture bar.
        val rightBarX = left + frameW * 0.91f
        drawLine(
            color = secondaryColor.copy(alpha = 0.24f),
            start = Offset(rightBarX, barTop),
            end = Offset(rightBarX, barBottom),
            strokeWidth = 5.dp.toPx(),
            cap = StrokeCap.Round,
        )
        val volFillTop = barBottom - (barBottom - barTop) * (0.85f - 0.45f * wave)
        drawLine(
            color = secondaryColor,
            start = Offset(rightBarX, volFillTop),
            end = Offset(rightBarX, barBottom),
            strokeWidth = 5.dp.toPx(),
            cap = StrokeCap.Round,
        )

        // Center audio-video rhythm bars + play badge.
        val cx = w / 2f
        val cy = top + frameH * 0.44f
        val eqCount = 7
        val eqSpacing = frameW * 0.07f
        val eqStartX = cx - (eqCount - 1) * eqSpacing / 2f
        for (i in 0 until eqCount) {
            val amp = 0.35f + 0.65f * ((sin(phase * 2f * PI.toFloat() + i * 0.85f) + 1f) * 0.5f)
            val eqH = frameH * 0.34f * amp
            drawLine(
                color = (if (i % 2 == 0) accentColor else secondaryColor).copy(alpha = 0.38f),
                start = Offset(eqStartX + i * eqSpacing, cy - eqH / 2f),
                end = Offset(eqStartX + i * eqSpacing, cy + eqH / 2f),
                strokeWidth = 4.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
        val crestR = min(frameW, frameH) * 0.16f
        drawCircle(color = accentColor, radius = crestR, center = Offset(cx, cy))
        val playTri = Path().apply {
            moveTo(cx - crestR * 0.26f, cy - crestR * 0.38f)
            lineTo(cx + crestR * 0.44f, cy)
            lineTo(cx - crestR * 0.26f, cy + crestR * 0.38f)
            close()
        }
        drawPath(path = playTri, color = Color.White.copy(alpha = 0.95f))

        // Floating PiP mini-window indicator in top-right corner.
        val pipW = frameW * 0.22f
        val pipH = frameH * 0.22f
        val pipLeft = left + frameW - pipW - frameW * 0.14f
        val pipTop = top + frameH * 0.10f
        drawRoundRect(
            color = secondaryColor.copy(alpha = 0.26f),
            topLeft = Offset(pipLeft, pipTop),
            size = Size(pipW, pipH),
            cornerRadius = CornerRadius(7.dp.toPx()),
        )
        drawRoundRect(
            color = secondaryColor.copy(alpha = 0.78f),
            topLeft = Offset(pipLeft, pipTop),
            size = Size(pipW, pipH),
            cornerRadius = CornerRadius(7.dp.toPx()),
            style = Stroke(width = 1.6.dp.toPx()),
        )

        // Bottom horizontal swipe-to-seek scrubber track + animated thumb.
        val trackStart = left + frameW * 0.14f
        val trackEnd = left + frameW * 0.86f
        val trackY = top + frameH * 0.84f
        val seekProgress = 0.18f + 0.64f * wave
        val thumbX = trackStart + (trackEnd - trackStart) * seekProgress
        drawLine(
            color = accentColor.copy(alpha = 0.24f),
            start = Offset(trackStart, trackY),
            end = Offset(trackEnd, trackY),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = accentColor,
            start = Offset(trackStart, trackY),
            end = Offset(thumbX, trackY),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawCircle(
            color = accentColor.copy(alpha = 0.28f),
            radius = 10.dp.toPx(),
            center = Offset(thumbX, trackY),
        )
        drawCircle(
            color = accentColor,
            radius = 5.5.dp.toPx(),
            center = Offset(thumbX, trackY),
        )
    }
}

/**
 * Animated Canvas showing a self-hosted Navidrome / Jellyfin media server streaming
 * glowing audio packets into OpenPlayer.
 */
@Composable
fun ServerStreamBridgeGraphic(
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    secondaryColor: Color = MaterialTheme.colorScheme.tertiary,
) {
    val transition = rememberInfiniteTransition(label = "server_stream_bridge")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "stream_phase",
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cy = h / 2f

        // Left server rack card.
        val rackW = w * 0.22f
        val rackH = h * 0.48f
        val rackLeft = w * 0.12f
        val rackTop = cy - rackH / 2f
        drawRoundRect(
            color = secondaryColor.copy(alpha = 0.18f),
            topLeft = Offset(rackLeft, rackTop),
            size = Size(rackW, rackH),
            cornerRadius = CornerRadius(12.dp.toPx()),
        )
        drawRoundRect(
            color = secondaryColor.copy(alpha = 0.65f),
            topLeft = Offset(rackLeft, rackTop),
            size = Size(rackW, rackH),
            cornerRadius = CornerRadius(12.dp.toPx()),
            style = Stroke(width = 2.dp.toPx()),
        )
        for (slot in 0 until 3) {
            val sy = rackTop + rackH * (0.26f + slot * 0.24f)
            drawLine(
                color = secondaryColor.copy(alpha = 0.72f),
                start = Offset(rackLeft + rackW * 0.22f, sy),
                end = Offset(rackLeft + rackW * 0.78f, sy),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }

        // Right player badge.
        val playerCx = w * 0.78f
        val playerR = min(w, h) * 0.18f
        drawCircle(
            color = accentColor.copy(alpha = 0.20f),
            radius = playerR * 1.28f,
            center = Offset(playerCx, cy),
        )
        drawCircle(
            color = accentColor,
            radius = playerR,
            center = Offset(playerCx, cy),
        )
        val tri = Path().apply {
            moveTo(playerCx - playerR * 0.26f, cy - playerR * 0.36f)
            lineTo(playerCx + playerR * 0.42f, cy)
            lineTo(playerCx - playerR * 0.26f, cy + playerR * 0.36f)
            close()
        }
        drawPath(path = tri, color = Color.White.copy(alpha = 0.94f))

        // Animated streaming packets traveling across the bridge.
        val bridgeStart = rackLeft + rackW + 10.dp.toPx()
        val bridgeEnd = playerCx - playerR - 10.dp.toPx()
        val bridgeSpan = (bridgeEnd - bridgeStart).coerceAtLeast(1f)
        drawLine(
            color = accentColor.copy(alpha = 0.22f),
            start = Offset(bridgeStart, cy),
            end = Offset(bridgeEnd, cy),
            strokeWidth = 2.5.dp.toPx(),
            cap = StrokeCap.Round,
        )
        for (i in 0 until 3) {
            val t = (phase + i / 3f) % 1f
            val px = bridgeStart + bridgeSpan * t
            val py = cy + sin(t * 2f * PI.toFloat()) * h * 0.08f
            drawCircle(
                color = if (i % 2 == 0) accentColor else secondaryColor,
                radius = 5.dp.toPx(),
                center = Offset(px, py),
            )
        }
    }
}

/**
 * Interactive mini-preview embedded in the onboarding walkthrough so users can try
 * scrubbing, synced lyrics preview, and PiP mode before entering the app.
 */
@Composable
fun InteractivePlayerGestureDemo(
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    var selectedTab by remember { mutableIntStateOf(0) }
    var seekPosition by remember { mutableFloatStateOf(0.38f) }
    val tabs = listOf("Swipe Seek", "Synced Lyrics", "PiP Video")

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            tabs.forEachIndexed { index, label ->
                val selected = selectedTab == index
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) colors.primaryContainer else colors.surfaceContainerHigh,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { selectedTab = index },
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        AnimatedContent(targetState = selectedTab, label = "interactive_demo_tab") { tab ->
            when (tab) {
                0 -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val totalSeconds = 214
                    val currentSeconds = (seekPosition * totalSeconds).toInt()
                    val formattedCurrent = "${currentSeconds / 60}:${(currentSeconds % 60).toString().padStart(2, '0')}"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Drag to preview scrubbing",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant,
                        )
                        Text(
                            text = "$formattedCurrent / 3:34",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.primary,
                        )
                    }
                    Slider(
                        value = seekPosition,
                        onValueChange = { seekPosition = it },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                1 -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "01:12  Feel the bassline roll through the room",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant.copy(alpha = 0.65f),
                    )
                    Text(
                        text = "01:16  Synced lyrics stay locked to every beat",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary,
                    )
                    Text(
                        text = "01:21  Tap any line in the player to jump there",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant.copy(alpha = 0.65f),
                    )
                }

                else -> Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 64.dp, height = 42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(colors.primary),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Floating PiP & Fullscreen Video",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Keep local music videos playing in a draggable window while browsing.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "OpenPlayer Onboarding Graphics Light", showBackground = true)
@Composable
private fun OpenPlayerOnboardingGraphicsLightPreview() {
    PreviewHost(darkTheme = false, fillMaxSize = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PlayerGestureStageGraphic(modifier = Modifier.fillMaxWidth().height(150.dp))
            ServerStreamBridgeGraphic(modifier = Modifier.fillMaxWidth().height(120.dp))
            InteractivePlayerGestureDemo(modifier = Modifier.fillMaxWidth())
        }
    }
}

@Preview(name = "OpenPlayer Onboarding Graphics Dark", showBackground = true)
@Composable
private fun OpenPlayerOnboardingGraphicsDarkPreview() {
    PreviewHost(darkTheme = true, fillMaxSize = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PlayerGestureStageGraphic(modifier = Modifier.fillMaxWidth().height(150.dp))
            InteractivePlayerGestureDemo(modifier = Modifier.fillMaxWidth())
        }
    }
}
