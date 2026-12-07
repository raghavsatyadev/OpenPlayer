@file:OptIn(ExperimentalSharedTransitionApi::class)

package io.github.raghavsatyadev.openplayer.presentation.navigation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.Scene

/** The [SharedTransitionScope] around the nav host, or null outside it (previews). */
// Album and playlist cards sit several layers below the nav host; a parameter would have to pass
// through every screen and tab in between.
@Suppress("CompositionLocalAllowlist")
val LocalSharedTransitionScope = staticCompositionLocalOf<SharedTransitionScope?> { null }

/** The visibility scope of the nav entry this content is in, or null outside the nav host. */
@Suppress("CompositionLocalAllowlist")
val LocalEntryVisibilityScope = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

private const val GROWS = "openplayer.containerTransform"

/** Entry metadata for a screen that grows out of the card that opened it. */
internal fun growsMetadata(container: String?): Map<String, Any> =
    if (container != null) mapOf(GROWS to true) else emptyMap()

/** True when the top screen of this scene grows out of a card. */
internal fun Scene<NavKey>.grows(): Boolean = entries.lastOrNull()?.metadata?.get(GROWS) == true

/** The container of album [albumId]: its library card and its detail screen. */
fun albumContainerKey(albumId: Long): String = "album-$albumId"

/** The container of playlist [playlistId]: its library card and its detail screen. */
fun playlistContainerKey(playlistId: String): String = "playlist-$playlistId"

/** The container of artist [artistId]: its row and its detail screen. */
fun artistContainerKey(artistId: Long): String = "artist-$artistId"

/** The container of the genre with URL-encoded id [encodedGenreId]: its card and its screen. */
fun genreContainerKey(encodedGenreId: String): String = "genre-$encodedGenreId"

/** The container of settings category [categoryId]: its row and its screen. */
fun settingsContainerKey(categoryId: String): String = "settings-$categoryId"

/** The container of the bookmark folder of song [songId]: its card and its screen. */
fun bookmarkFolderContainerKey(songId: String): String = "bookmarks-$songId"

/** The container of the Settings row [id] that opens its own screen: the row and that screen. */
fun settingsDestinationContainerKey(id: String): String = "settings-dest-$id"

/** The container of the listening stats card on Home and the Stats screen. */
const val STATS_CONTAINER_KEY = "home-stats"

/** The container of the Recap card for [year] on Home and that year's Recap. */
fun recapContainerKey(year: Int): String = "recap-$year"

/** Corner of the Home cards (stats, recap) that their screens grow out of. */
internal val HomeCardCorner: Dp = 28.dp

/** The container a destination grows out of, or null when it was not opened from a card. */
internal val Screen.container: String?
    get() = when (this) {
        is Screen.AlbumDetail -> if (fromCard) albumContainerKey(albumId) else null
        is Screen.PlaylistDetail -> if (fromCard) playlistContainerKey(playlistId) else null
        is Screen.ArtistDetail -> if (fromCard) artistContainerKey(artistId) else null
        is Screen.GenreDetail -> if (fromCard) genreContainerKey(genreId) else null
        is Screen.SettingsCategory -> if (fromCard) settingsContainerKey(categoryId) else null
        is Screen.AudioBookmarkFolder -> if (fromCard) bookmarkFolderContainerKey(songId) else null
        is Screen.Stats -> if (fromCard) STATS_CONTAINER_KEY else null
        is Screen.Recap -> if (fromCard) recapContainerKey(year) else null
        is Screen.Equalizer -> if (fromCard) settingsDestinationContainerKey("equalizer") else null
        is Screen.DeviceCapabilities -> if (fromCard) settingsDestinationContainerKey("device") else null
        is Screen.About -> if (fromCard) settingsDestinationContainerKey("about") else null
        is Screen.LyricsSettings -> if (fromCard) settingsDestinationContainerKey("lyrics") else null
        is Screen.CloudDownloads -> if (fromCard) settingsDestinationContainerKey("downloads") else null
        is Screen.Accounts -> if (fromCard) settingsDestinationContainerKey("accounts") else null
        is Screen.Updates -> if (fromCard) settingsDestinationContainerKey("updates") else null
        else -> null
    }

/** Corner radius of the card [Screen.container] grows out of. */
internal val Screen.containerCorner: Dp
    get() = when (this) {
        is Screen.Stats, is Screen.Recap -> HomeCardCorner
        else -> CardCorner
    }

private const val DURATION = 400
private val Emphasized = CubicBezierEasing(0.2f, 0f, 0f, 1f)
private val CardCorner: Dp = 20.dp

/**
 * A container transform: the card and the detail screen mark their containers with the same
 * [key], and the screen grows out of the card. Back plays the same motion in reverse for the back
 * arrow, the Back key and the edge swipe alike (NavDisplay seeks it under the finger).
 *
 * Each side keeps its own final layout, clipped by the moving bounds, so text never reflows
 * mid-flight. The [fullScreen] side rounds its corners from [cardCorner] to square as it opens,
 * and stays an opaque rounded surface while it shrinks back. Does nothing outside the nav host.
 * With animations off Compose finishes it at once.
 */
@Composable
fun Modifier.sharedContainer(
    key: String,
    fullScreen: Boolean = false,
    cardCorner: Dp = CardCorner,
): Modifier {
    val transition = LocalSharedTransitionScope.current ?: return this
    val visibility = LocalEntryVisibilityScope.current ?: return this
    // The screen stays opaque while it shrinks and fades only at the end, where the card fades
    // back in; on open the card fades out fast and the screen fades in.
    val enter = if (fullScreen) fadeIn(tween(150)) else fadeIn(tween(90, delayMillis = 240))
    val exit = if (fullScreen) fadeOut(tween(90, delayMillis = 240)) else fadeOut(tween(90))
    val corner by visibility.transition.animateDp(
        transitionSpec = { tween(DURATION, easing = Emphasized) },
        label = "container corner",
    ) {
        if (fullScreen && it == EnterExitState.Visible) 0.dp else cardCorner
    }
    val containerShape = RoundedCornerShape(corner)
    val backdrop = MaterialTheme.colorScheme.background
    return with(transition) {
        // navigation3 1.3 runs predictive back as a deferred transition, and by default
        // (FollowContainer) a shared element only copies the scene's own scale and offset.
        // The grow/shrink scenes have neither, so the screen sat frozen until release.
        // SeekToTarget moves the bounds with the gesture's progress instead.
        val sharedState = rememberSharedContentState(
            key = key,
            config = SharedContentConfig(SharedTransitionScope.DeferredTransitionBehavior.SeekToTarget),
        )
        this@sharedContainer.sharedBounds(
            sharedContentState = sharedState,
            animatedVisibilityScope = visibility,
            enter = enter,
            exit = exit,
            boundsTransform = BoundsTransform { _, _ -> tween(DURATION, easing = Emphasized) },
            resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(
                ContentScale.FillWidth,
                Alignment.TopCenter,
            ),
            clipInOverlayDuringTransition = OverlayClip(containerShape),
        ).skipToLookaheadSize()
            // A screen shrinking into its card stays an opaque rounded surface the whole way:
            // nothing in it (a FAB, the nav bar) draws past the bounds, and the screen behind
            // never shows through. With no matching card (a deeper route pushed on top) there
            // is nothing to shrink into, so the corners stay square.
            .then(
                if (fullScreen) {
                    Modifier.graphicsLayer {
                        val shouldClip = sharedState.isMatchFound && corner > 0.dp
                        shape = containerShape
                        clip = shouldClip
                    }.background(backdrop)
                } else {
                    Modifier
                },
            )
    }
}
