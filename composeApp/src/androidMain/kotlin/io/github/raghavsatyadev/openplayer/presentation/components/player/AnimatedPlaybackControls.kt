package io.github.raghavsatyadev.openplayer.presentation.components.player

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.OnEnergy
import io.github.raghavsatyadev.appkit.energy.fill
import io.github.raghavsatyadev.openplayer.presentation.components.LocalMaterialTheme
import kotlinx.coroutines.delay
import racra.compose.smooth_corner_rect_library.AbsoluteSmoothCornerShape
import kotlin.math.roundToInt
import io.github.raghavsatyadev.openplayer.resources.*
import io.github.raghavsatyadev.openplayer.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

private enum class PlaybackButtonType { NONE, PREVIOUS, PLAY_PAUSE, NEXT }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AnimatedPlaybackControls(
    isPlayingProvider: () -> Boolean,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 90.dp,
    baseWeight: Float = 0.86f,
    playPauseBaseWeight: Float = 1.48f,
    expansionWeight: Float = 1.15f,
    compressionWeight: Float = 0.68f,
    skipHeightFraction: Float = 0.84f,
    pressAnimationSpec: AnimationSpec<Float>,
    releaseDelay: Long = 220L,
    playPauseCornerPlaying: Dp = 60.dp,
    playPauseCornerPaused: Dp = 26.dp,
    colorOtherButtons: Color = LocalMaterialTheme.current.secondaryContainer,
    colorPlayPause: Color = LocalMaterialTheme.current.primary,
    tintPlayPauseIcon: Color = LocalMaterialTheme.current.onPrimary,
    tintOtherIcons: Color = LocalMaterialTheme.current.onSecondaryContainer,
    colorPreviousButton: Color = colorOtherButtons,
    colorNextButton: Color = colorOtherButtons,
    tintPreviousIcon: Color = tintOtherIcons,
    tintNextIcon: Color = tintOtherIcons,
    playPauseIconSize: Dp = 36.dp,
    iconSize: Dp = 28.dp,
) {
    val activeScheme = LocalMaterialTheme.current
    val usesLegacyCompetingPastels =
        colorPlayPause == activeScheme.tertiaryFixedDim &&
            colorPreviousButton == activeScheme.secondaryFixedDim
    val resolvedPlayPauseBg = if (usesLegacyCompetingPastels) activeScheme.primary else colorPlayPause
    val resolvedPlayPauseTint = if (usesLegacyCompetingPastels) activeScheme.onPrimary else tintPlayPauseIcon
    val resolvedPrevBg = if (usesLegacyCompetingPastels) activeScheme.secondaryContainer else colorPreviousButton
    val resolvedNextBg = if (usesLegacyCompetingPastels) activeScheme.secondaryContainer else colorNextButton
    val resolvedPrevTint = if (usesLegacyCompetingPastels) activeScheme.onSecondaryContainer else tintPreviousIcon
    val resolvedNextTint = if (usesLegacyCompetingPastels) activeScheme.onSecondaryContainer else tintNextIcon
    val isPlaying = isPlayingProvider()
    var lastClicked by remember { mutableStateOf<PlaybackButtonType?>(null) }
    val latestIsPlayingProvider by rememberUpdatedState(newValue = isPlayingProvider)
    val latestLastClicked by rememberUpdatedState(newValue = lastClicked)
    val isPlayPauseLocked =
        lastClicked == PlaybackButtonType.NEXT || lastClicked == PlaybackButtonType.PREVIOUS
    var playPauseVisualState by remember { mutableStateOf(isPlaying) }
    var pendingPlayPauseState by remember { mutableStateOf<Boolean?>(null) }
    var playPauseTapCount by remember { mutableIntStateOf(0) }
    val hapticFeedback = LocalHapticFeedback.current

    LaunchedEffect(lastClicked) {
        if (lastClicked != null) {
            delay(releaseDelay)
            lastClicked = null
        }
    }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            pendingPlayPauseState = true
            return@LaunchedEffect
        }

        val tapsBeforeDelay = playPauseTapCount
        val shouldDelay = latestLastClicked != PlaybackButtonType.PLAY_PAUSE
        if (shouldDelay) {
            delay(releaseDelay)
        }
        // A play/pause tap during the delay is newer than this "not playing" report.
        if (playPauseTapCount == tapsBeforeDelay && !latestIsPlayingProvider()) {
            pendingPlayPauseState = false
        }
    }

    LaunchedEffect(isPlayPauseLocked, pendingPlayPauseState) {
        if (!isPlayPauseLocked) {
            pendingPlayPauseState?.let {
                playPauseVisualState = it
                pendingPlayPauseState = null
            }
        }
    }

    // A tap flips the icon right away. If the player never follows (playback could not
    // start), fall back to its real state.
    LaunchedEffect(playPauseTapCount) {
        if (playPauseTapCount == 0) return@LaunchedEffect
        delay(PLAY_PAUSE_CONFIRM_TIMEOUT_MS)
        playPauseVisualState = latestIsPlayingProvider()
    }

    fun restingWeight(button: PlaybackButtonType): Float =
        if (button == PlaybackButtonType.PLAY_PAUSE) playPauseBaseWeight else baseWeight

    fun weightFor(button: PlaybackButtonType): Float = when (lastClicked) {
        button -> restingWeight(button) * expansionWeight
        null -> restingWeight(button)
        else -> restingWeight(button) * compressionWeight
    }

    val prevWeight = animateFloatAsState(
        targetValue = weightFor(PlaybackButtonType.PREVIOUS),
        animationSpec = pressAnimationSpec,
        label = "prevWeight"
    )
    val playWeight = animateFloatAsState(
        targetValue = weightFor(PlaybackButtonType.PLAY_PAUSE),
        animationSpec = pressAnimationSpec,
        label = "playWeight"
    )
    val nextWeight = animateFloatAsState(
        targetValue = weightFor(PlaybackButtonType.NEXT),
        animationSpec = pressAnimationSpec,
        label = "nextWeight"
    )

    val playHue = remember(resolvedPlayPauseBg) { EnergyHue.from(resolvedPlayPauseBg) }
    val playFill = remember(playHue) { playHue.fill() }
    val glassBg = activeScheme.surfaceContainerLow
    val glassHairline = activeScheme.outlineVariant.copy(alpha = 0.6f)
    Layout(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        content = {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(glassBg)
                    .border(1.dp, glassHairline, CircleShape)
                    .clickable {
                        lastClicked = PlaybackButtonType.PREVIOUS
                        onPrevious()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = vectorResource(Res.drawable.rounded_skip_previous_filled_24),
                    contentDescription = stringResource(Res.string.previous_track),
                    tint = activeScheme.onSurface,
                    modifier = Modifier.size(iconSize)
                )
            }

            val playCorner by animateDpAsState(
                targetValue = if (!playPauseVisualState) playPauseCornerPlaying else playPauseCornerPaused,
                animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                label = "playCorner"
            )
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        val safeCorner = playCorner.coerceAtLeast(0.dp)
                        clip = true
                        shape = AbsoluteSmoothCornerShape(
                            cornerRadiusTL = safeCorner,
                            smoothnessAsPercentTR = 60,
                            cornerRadiusBL = safeCorner,
                            smoothnessAsPercentTL = 60,
                            cornerRadiusTR = safeCorner,
                            smoothnessAsPercentBL = 60,
                            cornerRadiusBR = safeCorner,
                            smoothnessAsPercentBR = 60
                        )
                    }
                    .drawBehind {
                        drawRect(Brush.linearGradient(playFill))
                        drawRect(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFFE6FAFF).copy(alpha = 0.45f), Color.Transparent),
                                center = Offset(size.width * 0.74f, size.height * 0.78f),
                                radius = size.maxDimension * 0.85f,
                            )
                        )
                    }
                    .clickable {
                        lastClicked = PlaybackButtonType.PLAY_PAUSE
                        playPauseVisualState = !playPauseVisualState
                        pendingPlayPauseState = null
                        playPauseTapCount++
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onPlayPause()
                    },
                contentAlignment = Alignment.Center
            ) {
                MorphingPlayPauseIcon(
                    isPlaying = playPauseVisualState,
                    tint = OnEnergy,
                    size = playPauseIconSize
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(glassBg)
                    .border(1.dp, glassHairline, CircleShape)
                    .clickable {
                        lastClicked = PlaybackButtonType.NEXT
                        onNext()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = vectorResource(Res.drawable.rounded_skip_next_filled_24),
                    contentDescription = stringResource(Res.string.next_track),
                    tint = activeScheme.onSurface,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
    ) { measurables, constraints ->
        // Weights are read during layout so the press stretch relayouts instead of
        // recomposing the controls on every frame.
        val weights = floatArrayOf(prevWeight.value, playWeight.value, nextWeight.value)
        val gap = ButtonGap.roundToPx()
        val available = (constraints.maxWidth - gap * (measurables.size - 1)).coerceAtLeast(0)
        val totalWeight = weights.sum()
        val skipHeightPx = (constraints.maxHeight * skipHeightFraction.coerceIn(0.6f, 1f)).roundToInt()
        var cumulativeWeight = 0f
        var start = 0
        val placeables = measurables.mapIndexed { index, measurable ->
            cumulativeWeight += weights[index]
            val end = (available * cumulativeWeight / totalWeight).roundToInt()
            val itemHeight = if (index == 1) constraints.maxHeight else skipHeightPx
            measurable.measure(Constraints.fixed(end - start, itemHeight))
                .also { start = end }
        }
        layout(constraints.maxWidth, constraints.maxHeight) {
            var x = 0
            placeables.forEach { placeable ->
                val y = (constraints.maxHeight - placeable.height) / 2
                placeable.placeRelative(x, y)
                x += placeable.width + gap
            }
        }
    }
}

private val ButtonGap = 10.dp
private const val PLAY_PAUSE_CONFIRM_TIMEOUT_MS = 1_000L

