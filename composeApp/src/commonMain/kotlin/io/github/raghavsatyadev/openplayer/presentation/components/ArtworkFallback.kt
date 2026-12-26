package io.github.raghavsatyadev.openplayer.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.openplayer.resources.Res
import io.github.raghavsatyadev.openplayer.resources.ic_music_placeholder
import io.github.raghavsatyadev.openplayer.ui.theme.OpenPlayerTheme
import io.github.raghavsatyadev.openplayer.ui.theme.TonalPalette
import io.github.raghavsatyadev.openplayer.ui.theme.isDarkPalette
import org.jetbrains.compose.resources.painterResource

/** Gradient and icon colour for a cover that has no art; the pair always stays above 4.5:1. */
internal class ArtworkFallbackColors(val brush: Brush, val icon: Color)

private val ember = TonalPalette.SolarEmber.stops

private val DarkFallback =
    ArtworkFallbackColors(
        brush = Brush.linearGradient(listOf(ember[0], ember[1], lerp(ember[1], ember[2], 0.36f))),
        icon = ember[4],
    )

private val LightFallback =
    ArtworkFallbackColors(
        brush =
            Brush.linearGradient(
                listOf(lerp(Color.White, ember[4], 0.55f), ember[4], lerp(ember[4], ember[3], 0.7f))
            ),
        icon = ember[1],
    )

@Composable
internal fun artworkFallbackColors(): ArtworkFallbackColors =
    if (MaterialTheme.colorScheme.isDarkPalette) DarkFallback else LightFallback

/** The missing-cover gradient as a background. */
@Composable
internal fun Modifier.artworkFallbackWash(): Modifier = background(artworkFallbackColors().brush)

/** Missing-cover tile for slots that only take a [Painter]: the gradient with [icon] centred. */
@Composable
internal fun rememberArtworkFallbackPainter(icon: Painter): Painter {
    val colors = artworkFallbackColors()
    return remember(icon, colors) { ArtworkFallbackPainter(icon, colors) }
}

private class ArtworkFallbackPainter(
    private val icon: Painter,
    private val colors: ArtworkFallbackColors,
) : Painter() {
    private val tint = ColorFilter.tint(colors.icon)

    // Unspecified, so the tile fills its slot instead of being cropped like a photo.
    override val intrinsicSize = Size.Unspecified

    override fun DrawScope.onDraw() {
        drawRect(colors.brush)
        val side = minOf(32.dp.toPx(), size.minDimension * 0.6f)
        translate((size.width - side) / 2f, (size.height - side) / 2f) {
            with(icon) { draw(Size(side, side), colorFilter = tint) }
        }
    }
}

@Composable
private fun ArtworkFallbackSamples() {
    Surface {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val painter = rememberArtworkFallbackPainter(painterResource(Res.drawable.ic_music_placeholder))
            listOf(44.dp, 84.dp, 160.dp).forEach { side ->
                Image(painter, contentDescription = null, modifier = Modifier.size(side))
            }
        }
    }
}

@Preview(name = "Artwork fallback light")
@Composable
private fun ArtworkFallbackLightPreview() {
    OpenPlayerTheme(darkTheme = false) { ArtworkFallbackSamples() }
}

@Preview(name = "Artwork fallback dark")
@Composable
private fun ArtworkFallbackDarkPreview() {
    OpenPlayerTheme(darkTheme = true) { ArtworkFallbackSamples() }
}
