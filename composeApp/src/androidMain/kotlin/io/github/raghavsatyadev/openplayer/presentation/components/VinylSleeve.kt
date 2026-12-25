package io.github.raghavsatyadev.openplayer.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.motion.AppMotion
import io.github.raghavsatyadev.appkit.motion.animationsEnabled
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import kotlinx.coroutines.delay

/** The sleeve's share of the square while its record is out, so both fit side by side. */
private const val SLEEVE_OUT_SCALE = 0.775f
/** Record diameter relative to the sleeve. */
private const val RECORD_SIZE = 0.96f
/** How far the record's centre slides right, relative to its diameter. */
private const val RECORD_SLIDE = 0.32f
private const val SPIN_DEGREES_PER_SECOND = 45f
private const val SPIN_EASE_SECONDS = 0.45f

private val VinylBlack = Color(0xFF161618)
/** How long a stall (buffering, a track change) may last before the record tucks back. */
private const val STALL_TUCK_MILLIS = 1500L

/**
 * Whether the record should be out: from the moment audio plays until a pause. A stall with
 * play still requested keeps it out for a while, and the end of the queue tucks it.
 */
@Composable
internal fun rememberRecordOut(isPlaying: Boolean, playWhenReady: Boolean): Boolean {
    var out by remember { mutableStateOf(isPlaying) }
    LaunchedEffect(isPlaying, playWhenReady) {
        if (!isPlaying && playWhenReady) delay(STALL_TUCK_MILLIS)
        out = isPlaying
    }
    return out
}

/**
 * A square album cover with a record behind it. When [recordOut] the sleeve steps left and the
 * record slides out past its right edge, turning while [spinning]. With motion reduced the record
 * stays tucked and nothing turns.
 */
@Composable
internal fun VinylSleeve(
    recordOut: Boolean,
    spinning: Boolean,
    labelColor: Color,
    labelMarkColor: Color,
    modifier: Modifier = Modifier,
    sleeve: @Composable BoxScope.() -> Unit,
) {
    val motion = animationsEnabled()
    val progress = animateFloatAsState(
        targetValue = if (recordOut && motion) 1f else 0f,
        animationSpec = AppMotion.spatial(),
        label = "VinylSlide",
    )
    val showRecord by remember { derivedStateOf { progress.value > 0.001f } }

    Box(modifier) {
        if (showRecord) {
            val angle = rememberSpinAngle(spinning && recordOut && motion)
            VinylRecord(
                labelColor = labelColor,
                labelMarkColor = labelMarkColor,
                angle = angle,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val p = progress.value
                        val sleeveScale = 1f - p * (1f - SLEEVE_OUT_SCALE)
                        val scale = sleeveScale * RECORD_SIZE
                        scaleX = scale
                        scaleY = scale
                        val sleeveCentre = sleeveScale * size.width / 2f
                        translationX =
                            sleeveCentre - size.width / 2f + p * RECORD_SLIDE * scale * size.width
                    },
            )
        }
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val scale = 1f - progress.value * (1f - SLEEVE_OUT_SCALE)
                    scaleX = scale
                    scaleY = scale
                    transformOrigin = TransformOrigin(0f, 0.5f)
                },
            content = sleeve,
        )
    }
}

/** The record's angle: eases up to speed, and coasts to a stop when [spinning] ends. */
@Composable
private fun rememberSpinAngle(spinning: Boolean): FloatState {
    val angle = remember { mutableFloatStateOf(0f) }
    val speed = remember { floatArrayOf(0f) }
    LaunchedEffect(spinning) {
        val target = if (spinning) 1f else 0f
        var last = withFrameNanos { it }
        while (spinning || speed[0] > 0.02f) {
            withFrameNanos { now ->
                val seconds = ((now - last) / 1_000_000_000f).coerceIn(0f, 0.05f)
                last = now
                speed[0] += (target - speed[0]) * (seconds / SPIN_EASE_SECONDS)
                angle.floatValue =
                    (angle.floatValue + speed[0] * SPIN_DEGREES_PER_SECOND * seconds) % 360f
            }
        }
        speed[0] = 0f
    }
    return angle
}

/** A matte disc with grooves. Only the label layer turns, so a frame costs one layer transform. */
@Composable
private fun VinylRecord(
    labelColor: Color,
    labelMarkColor: Color,
    angle: FloatState,
    modifier: Modifier = Modifier,
) {
    Box(modifier) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            drawCircle(VinylBlack, radius)
            var groove = 0.62f
            while (groove < 0.95f) {
                drawCircle(Color.White.copy(alpha = 0.07f), radius * groove, style = Stroke(1.dp.toPx()))
                groove += 0.055f
            }
            drawCircle(
                Color.White.copy(alpha = 0.18f),
                radius - 0.75.dp.toPx(),
                style = Stroke(1.5.dp.toPx()),
            )
        }
        Canvas(
            Modifier
                .fillMaxSize()
                .graphicsLayer { rotationZ = angle.floatValue }
        ) {
            val radius = size.minDimension / 2f
            // The label is wide enough to peek past the sleeve, so its turning can be seen.
            drawCircle(labelColor, radius * 0.56f)
            val markRadius = radius * 0.48f
            val markTopLeft = Offset(center.x - markRadius, center.y - markRadius)
            val markSize = Size(markRadius * 2f, markRadius * 2f)
            listOf(0f to 70f, 130f to 35f, 225f to 70f).forEach { (start, sweep) ->
                drawArc(
                    color = labelMarkColor.copy(alpha = 0.55f),
                    startAngle = start,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = markTopLeft,
                    size = markSize,
                    style = Stroke(radius * 0.035f),
                )
            }
            drawCircle(VinylBlack, radius * 0.035f)
        }
    }
}

@Composable
private fun VinylSleeveSample() {
    VinylSleeve(
        recordOut = true,
        spinning = false,
        labelColor = MaterialTheme.colorScheme.primaryContainer,
        labelMarkColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.padding(16.dp).size(320.dp),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.tertiaryContainer),
            contentAlignment = Alignment.Center,
        ) {}
    }
}

@Preview(name = "Vinyl sleeve light", showBackground = true)
@Composable
private fun VinylSleeveLightPreview() {
    OpenPlayerPreview(darkTheme = false) { VinylSleeveSample() }
}

@Preview(name = "Vinyl sleeve dark", showBackground = true)
@Composable
private fun VinylSleeveDarkPreview() {
    OpenPlayerPreview(darkTheme = true) { VinylSleeveSample() }
}
