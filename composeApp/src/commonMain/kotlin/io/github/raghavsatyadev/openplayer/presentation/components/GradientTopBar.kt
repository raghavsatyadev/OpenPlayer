package io.github.raghavsatyadev.openplayer.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.openplayer.AppBuildInfo
import io.github.raghavsatyadev.openplayer.ui.theme.RoundedSans
import io.github.raghavsatyadev.openplayer.ui.theme.OpenPlayerStatusBarStyle
import io.github.raghavsatyadev.openplayer.resources.*
import io.github.raghavsatyadev.openplayer.resources.stringResource
import io.github.raghavsatyadev.openplayer.ui.theme.ambientHeaderWash
import io.github.raghavsatyadev.openplayer.ui.theme.rememberThemeRevealTrigger
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenreGradientTopBar(
    title: String,
    startColor: Color,
    endColor: Color,
    contentColor: Color,
    scrollBehavior: TopAppBarScrollBehavior,
    onNavigationIconClick: () -> Unit,
) {
    val gradientBrush = remember(startColor, endColor) {
        Brush.verticalGradient(colors = listOf(startColor, endColor))
    }

    OpenPlayerStatusBarStyle(color = startColor)

    LargeTopAppBar(
        scrollBehavior = scrollBehavior,
        title = {
            Text(
                modifier = Modifier.padding(start = 6.dp),
                text = title,
                color = contentColor,
                fontFamily = RoundedSans
            )
        },
        expandedHeight = 160.dp,
        modifier = Modifier.background(brush = gradientBrush),
        navigationIcon = {
            val backLabel = stringResource(Res.string.auth_cd_back)
            IconTooltip(backLabel) {
                IconButton(
                    modifier = Modifier.padding(start = 10.dp),
                    onClick = onNavigationIconClick,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = contentColor
                    )
                ) {
                    Icon(
                        imageVector = vectorResource(Res.drawable.rounded_arrow_back_24),
                        contentDescription = backLabel,
                        tint = startColor
                    )
                }
            }
        },
        colors = topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeGradientTopBar(
    onNavigationIconClick: () -> Unit,
    onMoreOptionsClick: () -> Unit,
    onBetaClick: () -> Unit,
    onStreamingClick: () -> Unit,
    onMenuClick: () -> Unit,
    isScrolled: Boolean = false,
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    onThemeToggle: ((toDark: Boolean) -> Unit)? = null,
) {
    val surfaceContainerHigh = MaterialTheme.colorScheme.surfaceContainerHighest

    OpenPlayerStatusBarStyle(color = surfaceContainerHigh)

    val animatedAlpha by animateFloatAsState(
        targetValue = if (isScrolled) 1f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "topbar_alpha_transition"
    )

    TopAppBar(
        modifier = Modifier
            .ambientHeaderWash(intensity = if (isScrolled) 0.5f else 1f)
            .background(surfaceContainerHigh.copy(alpha = animatedAlpha)),
        title = { },
        navigationIcon = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(start = 12.dp)
            ) {
                // Opens the app sidebar (shortcuts such as Listening Stats and Equalizer).
                val menuLabel = stringResource(Res.string.sidebar_open)
                IconTooltip(menuLabel) {
                    FilledIconButton(
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        onClick = onMenuClick
                    ) {
                        Icon(
                            imageVector = vectorResource(Res.drawable.rounded_menu_24),
                            contentDescription = menuLabel
                        )
                    }
                }
                FilledTonalButton(
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    onClick = onBetaClick
                ) {
                    Text(
                        text = when (AppBuildInfo.buildType) {
                            "release" -> stringResource(Res.string.presentation_batch_g_topbar_build_stable)
                            "debug" -> stringResource(Res.string.presentation_batch_g_topbar_build_debug)
                            else -> AppBuildInfo.buildType.replaceFirstChar { it.uppercase() }
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        actions = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 14.dp)
            ) {
                if (onThemeToggle != null) {
                    // Sun while dark, moon while light; one tap flips Light <-> Dark with a circular reveal.
                    val reveal = rememberThemeRevealTrigger()
                    val themeLabel = stringResource(
                        if (isDarkTheme) Res.string.setcat_theme_light else Res.string.setcat_theme_dark
                    )
                    IconTooltip(themeLabel) {
                        FilledIconButton(
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            onClick = { reveal.run(!isDarkTheme) { onThemeToggle(!isDarkTheme) } },
                            modifier = reveal.modifier
                        ) {
                            Icon(
                                imageVector = vectorResource(
                                    if (isDarkTheme) Res.drawable.rounded_wb_sunny_filled_24
                                    else Res.drawable.rounded_dark_mode_filled_24
                                ),
                                contentDescription = themeLabel
                            )
                        }
                    }
                }
                val streamingLabel = stringResource(Res.string.presentation_batch_g_streaming_title)
                IconTooltip(streamingLabel) {
                    FilledIconButton(
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        onClick = onStreamingClick
                    ) {
                        Icon(
                            imageVector = vectorResource(Res.drawable.rounded_cloud_filled_24),
                            contentDescription = streamingLabel
                        )
                    }
                }
                val changelogLabel = stringResource(Res.string.presentation_batch_g_topbar_cd_changelog)
                IconTooltip(changelogLabel) {
                    FilledIconButton(
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        onClick = onMoreOptionsClick
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.round_newspaper_24),
                            contentDescription = changelogLabel
                        )
                    }
                }
                val settingsLabel = stringResource(Res.string.settings_top_bar_title)
                IconTooltip(settingsLabel) {
                    FilledIconButton(
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        onClick = onNavigationIconClick
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.rounded_settings_24),
                            contentDescription = settingsLabel
                        )
                    }
                }
            }
        },
        colors = topAppBarColors(
            containerColor = Color.Transparent
        )
    )
}
