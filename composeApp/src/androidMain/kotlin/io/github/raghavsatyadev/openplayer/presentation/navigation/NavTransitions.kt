package io.github.raghavsatyadev.openplayer.presentation.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.IntOffset
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.Scene
import androidx.navigationevent.NavigationEvent

/** Entry metadata key holding a main tab's index, set by [screen]. */
internal const val MAIN_TAB_INDEX = "openplayer.mainTabIndex"

private const val BOTTOM_NAV_TRANSITION_DURATION = 380

private val BottomNavEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

private val MAIN_ROOT_TRANSITION_SPEC =
    tween<IntOffset>(durationMillis = BOTTOM_NAV_TRANSITION_DURATION, easing = BottomNavEasing)

private val MAIN_ROOT_FADE_SPEC =
    tween<Float>(durationMillis = BOTTOM_NAV_TRANSITION_DURATION / 2, easing = BottomNavEasing)

private fun Scene<NavKey>.tabIndex(): Int? =
    entries.lastOrNull()?.metadata?.get(MAIN_TAB_INDEX) as? Int

/**
 * Switching between main tabs slides toward the tab's side (+1 forward, -1 backward);
 * null when either side isn't a main tab or both are the same tab.
 */
private fun tabDirection(from: Scene<NavKey>, to: Scene<NavKey>): Int? {
    val fromIndex = from.tabIndex() ?: return null
    val toIndex = to.tabIndex() ?: return null
    if (fromIndex == toIndex) return null
    return if (toIndex > fromIndex) 1 else -1
}

private fun tabSlide(direction: Int): ContentTransform =
    slideInHorizontally(MAIN_ROOT_TRANSITION_SPEC) { (it * 0.5f).toInt() * direction } +
        fadeIn(MAIN_ROOT_FADE_SPEC) togetherWith
        slideOutHorizontally(MAIN_ROOT_TRANSITION_SPEC) { -(it * 0.5f).toInt() * direction } +
        fadeOut(MAIN_ROOT_FADE_SPEC)

internal fun pushTransform(from: Scene<NavKey>, to: Scene<NavKey>): ContentTransform =
    tabDirection(from, to)?.let(::tabSlide) ?: (enterTransition() togetherWith exitTransition())

internal fun popTransform(from: Scene<NavKey>, to: Scene<NavKey>): ContentTransform =
    tabDirection(from, to)?.let(::tabSlide) ?: (popEnterTransition() togetherWith popExitTransition())

private const val PREDICTIVE_BACK_MS = 300

/**
 * Edge-aware linear predictive back: NavDisplay scrubs this with swipe progress (`0f..1f`), so
 * every enter/exit spec uses [LinearEasing] of equal length and fades out only in the final third.
 */
internal fun predictivePopTransform(swipeEdge: Int): ContentTransform {
    val slideDir = when (swipeEdge) {
        NavigationEvent.EDGE_LEFT -> 1
        NavigationEvent.EDGE_RIGHT -> -1
        else -> 0
    }
    val pivotX = when (swipeEdge) {
        NavigationEvent.EDGE_LEFT -> 0.75f
        NavigationEvent.EDGE_RIGHT -> 0.25f
        else -> 0.5f
    }
    val linearFloat = tween<Float>(PREDICTIVE_BACK_MS, easing = LinearEasing)
    val linearOffset = tween<IntOffset>(PREDICTIVE_BACK_MS, easing = LinearEasing)
    val enter = scaleIn(linearFloat, initialScale = 0.94f) +
        slideInHorizontally(linearOffset) { -slideDir * (it / 12) } +
        fadeIn(linearFloat, initialAlpha = 0.85f)
    val exit = scaleOut(
        linearFloat,
        targetScale = 0.88f,
        transformOrigin = TransformOrigin(pivotX, 0.5f),
    ) +
        slideOutHorizontally(linearOffset) { slideDir * (it / 8) } +
        fadeOut(
            tween(
                durationMillis = PREDICTIVE_BACK_MS / 3,
                delayMillis = PREDICTIVE_BACK_MS * 2 / 3,
                easing = LinearEasing,
            )
        )
    return enter togetherWith exit
}
