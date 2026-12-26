package io.github.raghavsatyadev.openplayer.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** Five gradient stops, darkest first, from the @lutzvis Gradient Archive. */
@Immutable
class TonalPalette internal constructor(internal val stops: List<Color>) {
  companion object {
    /** Fallback artwork. */
    val SolarEmber =
      TonalPalette(
        listOf(
          Color(0xFF150128),
          Color(0xFF37022C),
          Color(0xFFE87142),
          Color(0xFFF6AF57),
          Color(0xFFFBBE9F),
        )
      )

    /** Home hero and top bar. */
    val TerracottaDusk =
      TonalPalette(
        listOf(
          Color(0xFF130B3C),
          Color(0xFF2C1456),
          Color(0xFFCA5344),
          Color(0xFFEBAE39),
          Color(0xFFE7C5B1),
        )
      )

    /** Setup guide backdrop. */
    val RoseCrimson =
      TonalPalette(
        listOf(
          Color(0xFF812A3B),
          Color(0xFFB5376A),
          Color(0xFFCB6C74),
          Color(0xFFE093AA),
          Color(0xFFF8B4C1),
        )
      )
  }
}

/** True for the built-in palette (AMOLED included), false once colours come from album art. */
internal val ColorScheme.isBrandPalette: Boolean
  get() = primary == BrandDarkScheme.primary || primary == BrandLightScheme.primary

internal val ColorScheme.isDarkPalette: Boolean
  get() = surface.luminance() < 0.5f

/**
 * Opaque stops that melt from [palette] into [container]. The blend amounts keep `onSurface`,
 * `onSurfaceVariant` and `primary` text of the brand schemes at 4.5:1 or better on every brand
 * surface; recheck the contrast before raising them.
 */
private fun ColorScheme.tonalWashStops(
  palette: TonalPalette,
  container: Color,
): Array<Pair<Float, Color>> {
  if (!isBrandPalette) {
    return arrayOf(0f to lerp(container, primaryContainer, 0.36f), 1f to container)
  }
  val stops = palette.stops
  return if (isDarkPalette) {
    arrayOf(
      0f to lerp(container, stops[1], 0.62f),
      0.36f to lerp(container, stops[2], 0.26f),
      0.70f to lerp(container, stops[3], 0.08f),
      1f to container,
    )
  } else {
    arrayOf(
      0f to lerp(container, stops[4], 0.62f),
      0.36f to lerp(container, stops[3], 0.34f),
      0.70f to lerp(container, stops[2], 0.12f),
      1f to container,
    )
  }
}

/**
 * Fills the background with a diagonal wash of [palette] over [container]. When the theme already
 * follows album art, the artwork's own colours are used instead.
 */
@Composable
fun Modifier.tonalWash(palette: TonalPalette, container: Color): Modifier {
  val colors = MaterialTheme.colorScheme
  val brush =
    remember(colors, palette, container) {
      Brush.linearGradient(*colors.tonalWashStops(palette, container))
    }
  return background(brush)
}

/**
 * Full-screen backdrop for the setup guide: the wash covers the header and has faded into the plain
 * background halfway down. [content] sees a transparent `background`, so a Scaffold inside it lets
 * the wash through.
 */
@Composable
fun OnboardingBackdrop(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
  val colors = MaterialTheme.colorScheme
  val brush =
    remember(colors) {
      val stops = colors.tonalWashStops(TonalPalette.RoseCrimson, colors.background)
      Brush.verticalGradient(
        *stops.map { (position, color) -> position * 0.5f to color }.toTypedArray()
      )
    }
  val contentColors = remember(colors) { colors.copy(background = Color.Transparent) }
  Box(modifier.fillMaxSize().background(brush)) {
    MaterialTheme(colorScheme = contentColors, content = content)
  }
}

@Composable
private fun TonalWashSamples() {
  val colors = MaterialTheme.colorScheme
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    listOf(
        "Solar Ember" to TonalPalette.SolarEmber,
        "Terracotta Dusk" to TonalPalette.TerracottaDusk,
        "Rose Crimson" to TonalPalette.RoseCrimson,
      )
      .forEach { (name, palette) ->
        Column(
          Modifier.fillMaxWidth().tonalWash(palette, colors.surfaceContainerHigh).padding(20.dp)
        ) {
          Text("Continue Listening", color = colors.primary)
          Text(name, color = colors.onSurface)
          Text("Supporting text", color = colors.onSurfaceVariant)
        }
      }
  }
}

@Preview(name = "Tonal wash light")
@Composable
private fun TonalWashLightPreview() {
  OpenPlayerTheme(darkTheme = false) { TonalWashSamples() }
}

@Preview(name = "Tonal wash dark")
@Composable
private fun TonalWashDarkPreview() {
  OpenPlayerTheme(darkTheme = true) { TonalWashSamples() }
}
