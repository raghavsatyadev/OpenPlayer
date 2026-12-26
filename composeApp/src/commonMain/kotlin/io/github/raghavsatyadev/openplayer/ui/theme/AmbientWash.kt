package io.github.raghavsatyadev.openplayer.ui.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Shifts [this] colour's hue by [hueDeltaDegrees] (±10–20° toward warmer/brighter neighbours) and
 * nudges lightness so luminous washes and glows avoid flat chalky tint ramps.
 */
fun Color.shiftHueLuminance(
  hueDeltaDegrees: Float,
  lightnessDelta: Float = 0f,
  saturationDelta: Float = 0f,
): Color {
  val maxC = max(red, max(green, blue))
  val minC = min(red, min(green, blue))
  val delta = maxC - minC
  var h =
    when {
      delta == 0f -> 0f
      maxC == red -> 60f * (((green - blue) / delta) % 6f)
      maxC == green -> 60f * (((blue - red) / delta) + 2f)
      else -> 60f * (((red - green) / delta) + 4f)
    }
  if (h < 0f) h += 360f
  val lBase = (maxC + minC) / 2f
  val l = (lBase + lightnessDelta).coerceIn(0.06f, 0.94f)
  val sBase = if (delta == 0f) 0f else delta / (1f - abs(2f * lBase - 1f))
  val s = (sBase + saturationDelta).coerceIn(0f, 1f)
  val hNew = ((h + hueDeltaDegrees) % 360f + 360f) % 360f
  val c = (1f - abs(2f * l - 1f)) * s
  val x = c * (1f - abs((hNew / 60f) % 2f - 1f))
  val m = l - c / 2f
  val (r1, g1, b1) =
    when {
      hNew < 60f -> Triple(c, x, 0f)
      hNew < 120f -> Triple(x, c, 0f)
      hNew < 180f -> Triple(0f, c, x)
      hNew < 240f -> Triple(0f, x, c)
      hNew < 300f -> Triple(x, 0f, c)
      else -> Triple(c, 0f, x)
    }
  return Color(
    red = (r1 + m).coerceIn(0f, 1f),
    green = (g1 + m).coerceIn(0f, 1f),
    blue = (b1 + m).coerceIn(0f, 1f),
    alpha = alpha,
  )
}

/**
 * Calm translucent "1 + 1 = 3" hue-shifted ambient wash driven by the active album art / theme
 * seed (`primary` and `tertiary`), shifting stops ±16° into warm/cool neighbouring hues. The brand
 * palette uses [TonalPalette.TerracottaDusk] instead, to match the Home hero below it.
 */
fun Modifier.ambientHeaderWash(intensity: Float = 1f): Modifier = composed {
  val colors = MaterialTheme.colorScheme
  val dusk = TonalPalette.TerracottaDusk.stops
  val warmLobe =
    if (colors.isBrandPalette) dusk[2]
    else colors.primary.shiftHueLuminance(hueDeltaDegrees = 16f, lightnessDelta = 0.08f)
  val coolLobe =
    if (colors.isBrandPalette) dusk[3]
    else colors.tertiary.shiftHueLuminance(hueDeltaDegrees = -16f, lightnessDelta = 0.06f)
  drawBehind {
    val scale = intensity.coerceIn(0f, 1.5f)
    drawRect(
      brush =
        Brush.radialGradient(
          colors = listOf(warmLobe.copy(alpha = 0.16f * scale), Color.Transparent),
          center = Offset(size.width * 0.22f, size.height * 0.25f),
          radius = size.maxDimension * 0.65f,
        )
    )
    drawRect(
      brush =
        Brush.radialGradient(
          colors = listOf(coolLobe.copy(alpha = 0.14f * scale), Color.Transparent),
          center = Offset(size.width * 0.80f, size.height * 0.40f),
          radius = size.maxDimension * 0.60f,
        )
    )
  }
}

@Preview
@Composable
private fun AmbientHeaderWashPreview() {
  OpenPlayerTheme {
    Surface(color = MaterialTheme.colorScheme.surface) {
      Box(Modifier.fillMaxWidth().height(96.dp).ambientHeaderWash())
    }
  }
}
