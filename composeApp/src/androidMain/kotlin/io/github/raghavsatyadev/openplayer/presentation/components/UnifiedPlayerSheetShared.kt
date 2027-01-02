@file:kotlin.OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.openplayer.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularWavyProgressIndicator
import io.github.raghavsatyadev.openplayer.presentation.components.player.MorphingPlayPauseIcon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.getValue
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.size.Size
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergyOpenRing
import io.github.raghavsatyadev.appkit.energy.LocalAppEnergyHue
import io.github.raghavsatyadev.appkit.energy.OnEnergy
import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.ui.theme.DarkColorScheme
import io.github.raghavsatyadev.openplayer.ui.theme.RoundedSans
import io.github.raghavsatyadev.openplayer.resources.*
import io.github.raghavsatyadev.openplayer.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

internal val LocalMaterialTheme = staticCompositionLocalOf<ColorScheme> { DarkColorScheme }

const val ANIMATION_DURATION_MS = 255

@Composable
fun getNavigationBarHeight(): Dp {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    return sanitizeNavigationBarBottomInset(insets.calculateBottomPadding())
}

@Composable
internal fun MiniPlayerContentInternal(
    song: Song,
    isPlaying: Boolean,
    isOutputConnecting: Boolean,
    isPreparingPlayback: Boolean,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    onExpand: () -> Unit = {},
    expandContentDescription: String = "",
    canScroll: Boolean = true,
    artworkModifier: Modifier = Modifier
) {
    val hapticFeedback = LocalHapticFeedback.current
    val controlsEnabled = !isOutputConnecting && !isPreparingPlayback

    val expandInteraction = remember { MutableInteractionSource() }
    val previousInteraction = remember { MutableInteractionSource() }
    val playPauseInteraction = remember { MutableInteractionSource() }
    val nextInteraction = remember { MutableInteractionSource() }
    val miniPlayerIndication = remember { ripple(bounded = false) }
    val playPauseLabel = stringResource(if (isPlaying) Res.string.detail_hero_pause else Res.string.play_playback)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(MiniPlayerHeight)
            .padding(start = 10.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable(
                    interactionSource = expandInteraction,
                    indication = null,
                    role = Role.Button,
                    onClick = onExpand,
                )
                .semantics {
                    if (expandContentDescription.isNotBlank()) {
                        contentDescription = expandContentDescription
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val albumArtModel = song.albumArtUriString?.takeIf { it.isNotBlank() }
            Box(modifier = artworkModifier, contentAlignment = Alignment.Center) {
                key(song.id) {
                    SmartImage(
                        model = albumArtModel,
                        contentDescription = null,
                        shape = CircleShape,
                        targetSize = Size(150, 150),
                        modifier = Modifier.size(44.dp)
                    )
                }
                if (isOutputConnecting || isPreparingPlayback) {
                    EnergyOpenRing(size = 24.dp)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                val titleStyle = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp,
                    fontFamily = RoundedSans,
                    color = LocalMaterialTheme.current.onSurface
                )
                val artistStyle = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    letterSpacing = 0.sp,
                    fontFamily = RoundedSans,
                    color = LocalMaterialTheme.current.onSurfaceVariant
                )

                AutoScrollingText(
                    text = when {
                        isOutputConnecting -> stringResource(Res.string.mini_player_connecting_device)
                        isPreparingPlayback -> stringResource(Res.string.mini_player_preparing_playback)
                        else -> song.title
                    },
                    style = titleStyle,
                    gradientEdgeColor = LocalMaterialTheme.current.surfaceContainerHigh,
                    canScroll = canScroll
                )
                AutoScrollingText(
                    text = if (isPreparingPlayback) {
                        stringResource(Res.string.mini_player_loading_audio)
                    } else {
                        song.displayArtist
                    },
                    style = artistStyle,
                    gradientEdgeColor = LocalMaterialTheme.current.surfaceContainerHigh,
                    canScroll = canScroll
                )
            }
        }
        Spacer(modifier = Modifier.width(4.dp))

        val appHue = LocalAppEnergyHue.current
        val scheme = LocalMaterialTheme.current
        val glassBtnBg = scheme.surfaceContainerHighest.copy(alpha = 0.85f)
        val glassBtnBorder = scheme.outlineVariant.copy(alpha = 0.55f)

        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable(
                    interactionSource = previousInteraction,
                    indication = miniPlayerIndication,
                    enabled = controlsEnabled,
                    role = Role.Button,
                ) {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onPrevious()
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(glassBtnBg)
                    .border(1.dp, glassBtnBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = vectorResource(Res.drawable.rounded_skip_previous_filled_24),
                    contentDescription = stringResource(Res.string.previous_track),
                    tint = scheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        val playPauseCorner by animateDpAsState(
            targetValue = if (isPlaying) 12.dp else 20.dp,
            animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
            label = "MiniPlayerPlayPauseCorner"
        )
        val playShape = RoundedCornerShape(playPauseCorner)
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable(
                    interactionSource = playPauseInteraction,
                    indication = miniPlayerIndication,
                    enabled = controlsEnabled,
                    role = Role.Button,
                ) {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onPlayPause()
                }
                .semantics { contentDescription = playPauseLabel },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(playShape)
                    .background(Brush.linearGradient(listOf(appHue.core, appHue.mid, appHue.high))),
                contentAlignment = Alignment.Center
            ) {
                MorphingPlayPauseIcon(
                    isPlaying = isPlaying,
                    tint = OnEnergy,
                    size = 22.dp
                )
            }
        }

        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable(
                    interactionSource = nextInteraction,
                    indication = miniPlayerIndication,
                    enabled = controlsEnabled,
                    role = Role.Button,
                ) { onNext() },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(glassBtnBg)
                    .border(1.dp, glassBtnBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = vectorResource(Res.drawable.rounded_skip_next_filled_24),
                    contentDescription = stringResource(Res.string.next_track),
                    tint = scheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
