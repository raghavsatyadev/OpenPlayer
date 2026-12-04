package io.github.raghavsatyadev.openplayer.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.raghavsatyadev.openplayer.resources.Res
import io.github.raghavsatyadev.openplayer.resources.gflex_variable
import org.jetbrains.compose.resources.Font

private const val TabularNumerals = "tnum"
private const val ExpDisplayWidth = 120f
private const val ExpDisplayOpsz = 96f
private const val ExpDisplayRond = 85f
private const val RoundedDisplayOpsz = 96f
private const val RoundedHeadlineOpsz = 36f
private const val RoundedBodyOpsz = 16f
private const val RoundedSansFlexRond = 85f
private const val BodySansFlexRond = 20f

@Composable
private fun currentOpticalGrade(): Int = if (LocalOpenPlayerDarkTheme.current) -25 else 0

@OptIn(ExperimentalTextApi::class)
@Composable
private fun googleSansFlexFamily(
    opsz: Float,
    rond: Float,
    wdth: Float = 100f,
    grade: Int = currentOpticalGrade(),
): FontFamily {
    val weights = listOf(
        FontWeight.Light,
        FontWeight.Normal,
        FontWeight.Medium,
        FontWeight.SemiBold,
        FontWeight.Bold,
        FontWeight.ExtraBold,
        FontWeight.Black,
    )
    return FontFamily(
        weights.map { weight ->
            Font(
                resource = Res.font.gflex_variable,
                weight = weight,
                variationSettings = FontVariation.Settings(
                    FontVariation.weight(weight.weight),
                    FontVariation.width(wdth),
                    FontVariation.grade(grade),
                    FontVariation.Setting("opsz", opsz),
                    FontVariation.Setting("ROND", rond),
                )
            )
        }
    )
}

/**
 * Wide expressive display family driven natively by Google Sans Flex variable axes
 * (`wdth = 120`, `opsz = 96`, `ROND = 85`) — never fake `TextGeometricTransform(scaleX)`.
 */
val MontserratFamily: FontFamily
    @Composable
    get() = googleSansFlexFamily(
        opsz = ExpDisplayOpsz,
        rond = ExpDisplayRond,
        wdth = ExpDisplayWidth,
    )

val ExpTitleTypography: Typography
    @Composable
    get() {
        val expFamily = MontserratFamily
        return Typography(
            displayLarge = TextStyle(
                fontFamily = expFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 56.sp,
                letterSpacing = (-0.025).em,
                lineHeight = 0.98.em,
                fontFeatureSettings = TabularNumerals,
            ),
            displayMedium = TextStyle(
                fontFamily = expFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 46.sp,
                letterSpacing = (-0.02).em,
                lineHeight = 1.02.em,
                fontFeatureSettings = TabularNumerals,
            ),
            displaySmall = TextStyle(
                fontFamily = expFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                letterSpacing = (-0.02).em,
                lineHeight = 1.06.em,
                fontFeatureSettings = TabularNumerals,
            ),
            headlineLarge = TextStyle(
                fontFamily = expFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                letterSpacing = (-0.02).em,
                lineHeight = 1.08.em,
                fontFeatureSettings = TabularNumerals,
            ),
            titleMedium = TextStyle(
                fontFamily = expFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                letterSpacing = (-0.02).em,
                lineHeight = 1.05.em,
                fontFeatureSettings = TabularNumerals,
            )
        )
    }

val RoundedSans: FontFamily
    @Composable
    get() = googleSansFlexFamily(
        opsz = 20f,
        rond = RoundedSansFlexRond,
        wdth = 100f,
    )

val Typography: Typography
    @Composable
    get() {
        val displayFamily = googleSansFlexFamily(
            opsz = RoundedDisplayOpsz,
            rond = 100f,
            wdth = 108f,
        )
        val headlineFamily = googleSansFlexFamily(
            opsz = RoundedHeadlineOpsz,
            rond = RoundedSansFlexRond,
            wdth = 102f,
        )
        val bodyFamily = googleSansFlexFamily(
            opsz = RoundedBodyOpsz,
            rond = BodySansFlexRond,
            wdth = 100f,
        )
        return Typography(
            displayLarge = TextStyle(
                fontFamily = displayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 48.sp,
                lineHeight = 54.sp,
                letterSpacing = (-0.8).sp,
                fontFeatureSettings = TabularNumerals,
            ),
            displayMedium = TextStyle(
                fontFamily = displayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                lineHeight = 42.sp,
                letterSpacing = (-0.5).sp,
                fontFeatureSettings = TabularNumerals,
            ),
            displaySmall = TextStyle(
                fontFamily = displayFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 30.sp,
                lineHeight = 36.sp,
                letterSpacing = (-0.3).sp,
                fontFeatureSettings = TabularNumerals,
            ),
            headlineLarge = TextStyle(
                fontFamily = headlineFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 32.sp,
                lineHeight = 38.sp,
                letterSpacing = (-0.4).sp,
                fontFeatureSettings = TabularNumerals,
            ),
            headlineMedium = TextStyle(
                fontFamily = headlineFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                letterSpacing = (-0.25).sp,
                fontFeatureSettings = TabularNumerals,
            ),
            headlineSmall = TextStyle(
                fontFamily = headlineFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp,
                lineHeight = 30.sp,
                letterSpacing = (-0.15).sp,
                fontFeatureSettings = TabularNumerals,
            ),
            titleLarge = TextStyle(
                fontFamily = headlineFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                letterSpacing = 0.sp,
                fontFeatureSettings = TabularNumerals,
            ),
            titleMedium = TextStyle(
                fontFamily = bodyFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                letterSpacing = 0.1.sp,
            ),
            titleSmall = TextStyle(
                fontFamily = bodyFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.1.sp,
            ),
            bodyLarge = TextStyle(
                fontFamily = bodyFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                letterSpacing = 0.25.sp,
            ),
            bodyMedium = TextStyle(
                fontFamily = bodyFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.2.sp,
            ),
            bodySmall = TextStyle(
                fontFamily = bodyFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.25.sp,
            ),
            labelLarge = TextStyle(
                fontFamily = bodyFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.1.sp,
                fontFeatureSettings = TabularNumerals,
            ),
            labelMedium = TextStyle(
                fontFamily = bodyFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.3.sp,
                fontFeatureSettings = TabularNumerals,
            ),
            labelSmall = TextStyle(
                fontFamily = bodyFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.35.sp,
                fontFeatureSettings = TabularNumerals,
            )
        )
    }
