package io.github.raghavsatyadev.openplayer.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.appkit.motion.FlyToTargetHost
import io.github.raghavsatyadev.appkit.motion.rememberFlyToTargetState
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.PlayerViewModel

internal object OpenPlayerFlyKeys {
    /** Where a queued song lands: the full player's queue button, or the mini player's cover. */
    const val QUEUE_BUTTON = "openplayer.queueButton"
}

/** The screen point of the "add to queue" tap being handled, so its flight can start there. */
internal class QueueFlightOrigin {
    var armedOnScreen: Offset = Offset.Unspecified
}

internal val LocalQueueFlightOrigin = staticCompositionLocalOf<QueueFlightOrigin?> { null }

/**
 * A button that queues a song. Put [modifier] on it and run its click through [around]. It works
 * from a bottom sheet too, because the point is taken in screen coordinates before the sheet goes.
 */
internal class QueueFlightSource(private val origin: QueueFlightOrigin?) {
    private var coordinates: LayoutCoordinates? = null

    val modifier: Modifier = Modifier.onGloballyPositioned { coordinates = it }

    fun around(queue: () -> Unit) {
        val button = coordinates?.takeIf { it.isAttached }
        origin?.armedOnScreen = button
            ?.let { it.positionOnScreen() + Offset(it.size.width / 2f, it.size.height / 2f) }
            ?: Offset.Unspecified
        try {
            queue()
        } finally {
            origin?.armedOnScreen = Offset.Unspecified
        }
    }
}

@Composable
internal fun rememberQueueFlightSource(): QueueFlightSource {
    val origin = LocalQueueFlightOrigin.current
    return remember(origin) { QueueFlightSource(origin) }
}

/**
 * Hosts the add-to-queue flight over [content]. A cover only takes off after the player has really
 * accepted the song, and only for an add that started from a [QueueFlightSource].
 */
@Composable
internal fun QueueFlightHost(playerViewModel: PlayerViewModel, content: @Composable () -> Unit) {
    val flights = rememberFlyToTargetState()
    val origin = remember { QueueFlightOrigin() }
    val hapticsEnabled by playerViewModel.hapticsEnabled.collectAsStateWithLifecycle()
    val rootView = LocalView.current

    DisposableEffect(playerViewModel, flights, rootView) {
        playerViewModel.queueActions.onSongQueued = { song ->
            val tap = origin.armedOnScreen
            if (tap.isSpecified) {
                // One flight per tap, however many songs the action queued.
                origin.armedOnScreen = Offset.Unspecified
                val root = IntArray(2).also(rootView::getLocationOnScreen)
                flights.launchFrom(
                    sourceInRoot = tap - Offset(root[0].toFloat(), root[1].toFloat()),
                    targetKey = OpenPlayerFlyKeys.QUEUE_BUTTON,
                ) {
                    QueueFlightToken(song.albumArtUriString)
                }
            }
        }
        onDispose { playerViewModel.queueActions.onSongQueued = null }
    }

    CompositionLocalProvider(LocalQueueFlightOrigin provides origin) {
        FlyToTargetHost(
            modifier = Modifier.fillMaxSize(),
            state = flights,
            hapticsEnabled = hapticsEnabled,
            content = content,
        )
    }
}

/** The flying thumbnail. A plain Box, not a Surface, so it never takes a tap. */
@Composable
private fun QueueFlightToken(albumArtUri: String?) {
    Box(
        Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
    ) {
        SmartImage(
            model = albumArtUri,
            contentDescription = null,
            targetSize = SmartImageListTargetSize,
            // The flight is over in half a second: no fading in on the way.
            crossfadeDurationMillis = 0,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Preview(name = "Queue flight token light", showBackground = true)
@Composable
private fun QueueFlightTokenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        Box(Modifier.padding(16.dp)) { QueueFlightToken(albumArtUri = null) }
    }
}

@Preview(name = "Queue flight token dark", showBackground = true)
@Composable
private fun QueueFlightTokenDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        Box(Modifier.padding(16.dp)) { QueueFlightToken(albumArtUri = null) }
    }
}
