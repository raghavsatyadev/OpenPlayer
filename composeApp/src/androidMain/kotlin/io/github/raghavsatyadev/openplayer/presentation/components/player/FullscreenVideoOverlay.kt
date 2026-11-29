package io.github.raghavsatyadev.openplayer.presentation.components.player

import android.content.pm.ActivityInfo
import io.github.raghavsatyadev.openplayer.presentation.utils.AppBackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.ui.AspectRatioFrameLayout
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.PlayerVideoViewModel
import io.github.raghavsatyadev.openplayer.utils.PhoneOrientationPolicy
import kotlinx.coroutines.delay
import io.github.raghavsatyadev.openplayer.resources.*
import io.github.raghavsatyadev.openplayer.resources.stringResource

/**
 * The video over the whole app: immersive, edge to edge, turned to landscape for wide videos, with
 * playback controls that hide after a few seconds and come back on a tap. Back leaves it.
 *
 * It sits at the activity root, not in the player sheet, so turning the screen never removes it.
 */
@Composable
fun FullscreenVideoOverlay(viewModel: PlayerVideoViewModel = activityPlayerVideoViewModel()) {
    val fullscreen by viewModel.fullscreen.collectAsStateWithLifecycle()
    val inPip by viewModel.inPictureInPicture.collectAsStateWithLifecycle()
    val video by viewModel.videoOnScreen.collectAsStateWithLifecycle()
    if (!fullscreen || inPip || video == null) return

    val aspect by viewModel.videoAspect.collectAsStateWithLifecycle()
    val landscape = (aspect ?: 1f) >= 1f
    ImmersiveWindow(landscape)
    AppBackHandler { viewModel.setFullscreen(false) }
    LifecycleStartEffect(Unit) {
        viewModel.attach()
        onStopOrDispose { viewModel.detach() }
    }

    val player by viewModel.player.collectAsStateWithLifecycle()
    val state by viewModel.playerState.collectAsStateWithLifecycle()
    val song = state.currentSong
    val audio = viewModel.audioPlayer
    var position by remember { mutableLongStateOf(audio?.currentPosition ?: 0L) }
    var dragging by remember { mutableStateOf(false) }
    var dragValue by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(audio) {
        while (true) {
            if (!dragging) position = audio?.currentPosition ?: 0L
            delay(POSITION_TICK_MS)
        }
    }
    val duration = (audio?.duration?.takeIf { it > 0 } ?: state.totalDuration).coerceAtLeast(1L)

    var controlsVisible by remember { mutableStateOf(true) }
    var lastTouch by remember { mutableLongStateOf(0L) }
    LaunchedEffect(controlsVisible, lastTouch) {
        if (controlsVisible) {
            delay(CONTROLS_HIDE_MS)
            controlsVisible = false
        }
    }

    FullscreenVideoOverlayContent(
        title = song?.title.orEmpty(),
        subtitle = song?.displayArtist.orEmpty(),
        isPlaying = state.isPlaying,
        positionMs = if (dragging) (dragValue * duration).toLong() else position,
        durationMs = duration,
        controlsVisible = controlsVisible,
        sliderFraction = if (dragging) dragValue else (position.toFloat() / duration).coerceIn(0f, 1f),
        videoSurface = {
            VideoView(player, Modifier.fillMaxSize(), AspectRatioFrameLayout.RESIZE_MODE_FIT)
        },
        onToggleControls = {
            controlsVisible = !controlsVisible
            lastTouch = System.currentTimeMillis()
        },
        onExit = { viewModel.setFullscreen(false) },
        onPrevious = {
            lastTouch = System.currentTimeMillis()
            audio?.seekToPrevious()
        },
        onPlayPause = {
            lastTouch = System.currentTimeMillis()
            audio?.let { if (it.isPlaying) it.pause() else it.play() }
        },
        onNext = {
            lastTouch = System.currentTimeMillis()
            audio?.seekToNext()
        },
        onSliderValueChange = {
            lastTouch = System.currentTimeMillis()
            dragging = true
            dragValue = it
        },
        onSliderValueChangeFinished = {
            val target = (dragValue * duration).toLong()
            audio?.seekTo(target)
            position = target
            dragging = false
        },
    )
}

@Composable
internal fun FullscreenVideoOverlayContent(
    title: String,
    subtitle: String,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    controlsVisible: Boolean = true,
    sliderFraction: Float = if (durationMs > 0L) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f,
    videoSurface: @Composable () -> Unit = {},
    onToggleControls: () -> Unit = {},
    onExit: () -> Unit = {},
    onPrevious: () -> Unit = {},
    onPlayPause: () -> Unit = {},
    onNext: () -> Unit = {},
    onSliderValueChange: (Float) -> Unit = {},
    onSliderValueChangeFinished: () -> Unit = {},
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                onToggleControls()
            }
    ) {
        videoSurface()
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            FullscreenControlsContent(
                title = title,
                subtitle = subtitle,
                isPlaying = isPlaying,
                positionMs = positionMs,
                durationMs = durationMs,
                sliderFraction = sliderFraction,
                onExit = onExit,
                onPrevious = onPrevious,
                onPlayPause = onPlayPause,
                onNext = onNext,
                onSliderValueChange = onSliderValueChange,
                onSliderValueChangeFinished = onSliderValueChangeFinished,
            )
        }
    }
}

@Preview(widthDp = 640, heightDp = 360)
@Composable
private fun FullscreenVideoOverlayPlayingPreview() {
    OpenPlayerPreview(darkTheme = true) {
        FullscreenVideoOverlayContent(
            title = "Orbiting Amber (Live Session)",
            subtitle = "Aether Waves",
            isPlaying = true,
            positionMs = 84_000L,
            durationMs = 234_000L,
            controlsVisible = true,
            videoSurface = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF1B1F3A), Color(0xFF0E111B))
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "16:9 Video Frame",
                        color = Color.White.copy(alpha = 0.45f),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            },
        )
    }
}

@Composable
private fun FullscreenControlsContent(
    title: String,
    subtitle: String,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    sliderFraction: Float,
    onExit: () -> Unit,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onSliderValueChange: (Float) -> Unit,
    onSliderValueChangeFinished: () -> Unit,
) {
    val scrim = Brush.verticalGradient(
        0f to Color.Black.copy(alpha = 0.6f),
        0.3f to Color.Transparent,
        0.6f to Color.Transparent,
        1f to Color.Black.copy(alpha = 0.7f),
    )
    Box(
        Modifier
            .fillMaxSize()
            .background(scrim)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().align(Alignment.TopStart),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            OverlayIcon(Res.drawable.rounded_fullscreen_exit_24, stringResource(Res.string.video_exit_fullscreen), onExit)
        }

        Row(
            Modifier.align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(28.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OverlayIcon(Res.drawable.rounded_skip_previous_24, stringResource(Res.string.video_previous), onPrevious)
            FilledIconButton(
                onClick = onPlayPause,
                modifier = Modifier.size(72.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = Color.White.copy(alpha = 0.9f),
                    contentColor = Color.Black,
                ),
            ) {
                Icon(
                    painterResource(if (isPlaying) Res.drawable.rounded_pause_24 else Res.drawable.rounded_play_arrow_24),
                    contentDescription = stringResource(if (isPlaying) Res.string.video_pause else Res.string.video_play),
                    modifier = Modifier.size(36.dp),
                )
            }
            OverlayIcon(Res.drawable.rounded_skip_next_24, stringResource(Res.string.video_next), onNext)
        }

        Column(Modifier.fillMaxWidth().align(Alignment.BottomStart)) {
            Slider(
                value = sliderFraction.coerceIn(0f, 1f),
                onValueChange = onSliderValueChange,
                onValueChangeFinished = onSliderValueChangeFinished,
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color.White,
                    inactiveTrackColor = Color.White.copy(alpha = 0.3f),
                ),
            )
            Row(Modifier.fillMaxWidth()) {
                Text(formatTime(positionMs), color = Color.White, style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.weight(1f))
                Text(formatTime(durationMs), color = Color.White, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun OverlayIcon(iconRes: DrawableResource, description: String, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(52.dp),
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = Color.Black.copy(alpha = 0.35f),
            contentColor = Color.White,
        ),
    ) {
        Icon(painterResource(iconRes), contentDescription = description, modifier = Modifier.size(30.dp))
    }
}

/** Hides the system bars and turns the screen for as long as this is shown. */
@Composable
private fun ImmersiveWindow(landscape: Boolean) {
    val activity = LocalActivity.current ?: return
    DisposableEffect(activity, landscape) {
        val window = activity.window
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
        PhoneOrientationPolicy.override = if (landscape) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        PhoneOrientationPolicy.apply(activity)
        onDispose {
            controller.show(WindowInsetsCompat.Type.systemBars())
            PhoneOrientationPolicy.override = null
            PhoneOrientationPolicy.apply(activity)
        }
    }
}

private val io.github.raghavsatyadev.openplayer.data.model.Song.displayArtist: String
    get() = artists.firstOrNull { it.isPrimary }?.name ?: artists.firstOrNull()?.name ?: artist

private fun formatTime(ms: Long): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}

private const val CONTROLS_HIDE_MS = 3_500L
private const val POSITION_TICK_MS = 250L
