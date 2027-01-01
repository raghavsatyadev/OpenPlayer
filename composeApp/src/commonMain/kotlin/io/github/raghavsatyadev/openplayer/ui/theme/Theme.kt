package io.github.raghavsatyadev.openplayer.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergyMotion
import io.github.raghavsatyadev.appkit.energy.LocalAppEnergyHue
import io.github.raghavsatyadev.openplayer.data.preferences.ThemePreset
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.ColorSchemePair

val LocalOpenPlayerDarkTheme = staticCompositionLocalOf { false }
val LocalOpenPlayerAmoledTheme = staticCompositionLocalOf { false }

@Composable
expect fun OpenPlayerStatusBarStyle(
    color: Color,
    useDarkIcons: Boolean = color.luminance() > 0.55f,
    navigationColor: Color? = null,
    useDarkNavigationIcons: Boolean = navigationColor
        ?.let { it.luminance() > 0.55f }
        ?: useDarkIcons
)

/** Google AI-Era Borealis energy schemes (see BrandColorScheme.kt). */
val DarkColorScheme: ColorScheme = BrandDarkScheme

val LightColorScheme: ColorScheme = BrandLightScheme

fun isAmoledThemePreset(preset: String): Boolean = preset == ThemePreset.AMOLED

/** Keep the source palette's accents and content colors, enforcing pure black/white AI-Era glass surfaces. */
fun ColorScheme.withAmoledSurfaces(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceDim = Color.Black,
    surfaceBright = Color(0xFF242B28),
    surfaceContainerLowest = Color(0xFF05070A),
    surfaceContainerLow = Color(0xFF0A0E10),
    surfaceContainer = Color(0xFF0F1417),
    surfaceContainerHigh = Color(0xFF161D21),
    surfaceContainerHighest = Color(0xFF1F282D),
    surfaceVariant = Color(0xFF161D21),
    outlineVariant = Color(0xFF283339),
)

private fun ColorScheme.withEnergyLightSurfaces(): ColorScheme = copy(
    background = Color.White,
    surface = Color.White,
    surfaceBright = Color.White,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF4F7FA),
    surfaceContainer = Color(0xFFEDF2F7),
    surfaceContainerHigh = Color(0xFFE4EBF2),
    surfaceContainerHighest = Color(0xFFD9E3EC),
    outlineVariant = Color(0xFFCFD9E3),
)

internal fun resolveAmoledColorScheme(
    colorSchemePairOverride: ColorSchemePair?,
): ColorScheme = (colorSchemePairOverride?.dark ?: DarkColorScheme).withAmoledSurfaces()

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OpenPlayerTheme(
    darkTheme: Boolean = true,
    colorSchemePairOverride: ColorSchemePair? = null,
    themePreset: String = ThemePreset.DEFAULT,
    content: @Composable () -> Unit
) {
    val isAmoled = darkTheme && isAmoledThemePreset(themePreset)
    val effectiveDark = darkTheme || isAmoled
    val finalColorScheme = when {
        isAmoled -> remember(colorSchemePairOverride) {
            resolveAmoledColorScheme(colorSchemePairOverride)
        }
        colorSchemePairOverride != null -> remember(colorSchemePairOverride, darkTheme) {
            if (darkTheme) colorSchemePairOverride.dark.withAmoledSurfaces()
            else colorSchemePairOverride.light.withEnergyLightSurfaces()
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val appHue = remember(colorSchemePairOverride, finalColorScheme.primary) {
        if (colorSchemePairOverride != null) EnergyHue.from(finalColorScheme.primary)
        else EnergyHue.Emerald
    }

    OpenPlayerStatusBarStyle(
        color = finalColorScheme.background,
        navigationColor = finalColorScheme.background
    )

    CompositionLocalProvider(
        LocalAppEnergyHue provides appHue,
        LocalContentColor provides finalColorScheme.onBackground,
        LocalOpenPlayerDarkTheme provides effectiveDark,
        LocalOpenPlayerAmoledTheme provides effectiveDark,
    ) {
        MaterialExpressiveTheme(
            colorScheme = finalColorScheme,
            motionScheme = EnergyMotion,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}
