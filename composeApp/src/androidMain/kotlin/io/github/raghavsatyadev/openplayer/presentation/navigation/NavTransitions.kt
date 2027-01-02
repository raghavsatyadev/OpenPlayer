package io.github.raghavsatyadev.openplayer.presentation.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.ui.unit.IntOffset
import androidx.navigation.NavBackStackEntry
import io.github.raghavsatyadev.appkit.nav.AppNavTransitions

private const val BOTTOM_NAV_TRANSITION_DURATION = 380

private val BottomNavEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

private val MAIN_ROOT_TRANSITION_SPEC =
    tween<IntOffset>(durationMillis = BOTTOM_NAV_TRANSITION_DURATION, easing = BottomNavEasing)

private val MAIN_ROOT_FADE_SPEC =
    tween<Float>(durationMillis = BOTTOM_NAV_TRANSITION_DURATION / 2, easing = BottomNavEasing)

private fun tabDirection(from: Screen?, to: Screen?): Int? {
    val fromIndex = from?.mainTabIndex ?: return null
    val toIndex = to?.mainTabIndex ?: return null
    if (fromIndex == toIndex) return null
    return if (toIndex > fromIndex) 1 else -1
}

private fun tabSlideEnter(direction: Int): EnterTransition =
    slideInHorizontally(MAIN_ROOT_TRANSITION_SPEC) { (it * 0.5f).toInt() * direction } +
        fadeIn(MAIN_ROOT_FADE_SPEC)

private fun tabSlideExit(direction: Int): ExitTransition =
    slideOutHorizontally(MAIN_ROOT_TRANSITION_SPEC) { -(it * 0.5f).toInt() * direction } +
        fadeOut(MAIN_ROOT_FADE_SPEC)

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.resolveEnterTransition(
    motion: Boolean
): EnterTransition {
    if (!motion) return EnterTransition.None
    val from = initialState.toScreenOrNull()
    val to = targetState.toScreenOrNull()
    if (to?.container != null) return AppNavTransitions.containerEnter(enabled = true)
    return tabDirection(from, to)?.let(::tabSlideEnter) ?: AppNavTransitions.pushEnter(enabled = true)
}

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.resolveExitTransition(
    motion: Boolean
): ExitTransition {
    if (!motion) return ExitTransition.None
    val from = initialState.toScreenOrNull()
    val to = targetState.toScreenOrNull()
    if (to?.container != null) return AppNavTransitions.containerExit(enabled = true)
    return tabDirection(from, to)?.let(::tabSlideExit) ?: AppNavTransitions.pushExit(enabled = true)
}

/**
 * Pop, hardware Back key, and predictive edge-swipe share identical fixed-duration tweens and
 * zero-hack `EnterTransition.None` container background holds so `SeekableTransitionState` scrubs
 * 1:1 with finger displacement without any curve jump on commit.
 */
internal fun AnimatedContentTransitionScope<NavBackStackEntry>.resolvePopEnterTransition(
    motion: Boolean
): EnterTransition {
    if (!motion) return EnterTransition.None
    val from = initialState.toScreenOrNull()
    val to = targetState.toScreenOrNull()
    if (from?.container != null) return AppNavTransitions.containerPopEnter(enabled = true)
    return tabDirection(from, to)?.let(::tabSlideEnter) ?: AppNavTransitions.popEnter(enabled = true)
}

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.resolvePopExitTransition(
    motion: Boolean
): ExitTransition {
    if (!motion) return ExitTransition.None
    val from = initialState.toScreenOrNull()
    val to = targetState.toScreenOrNull()
    if (from?.container != null) return AppNavTransitions.containerPopExit(enabled = true)
    return tabDirection(from, to)?.let(::tabSlideExit) ?: AppNavTransitions.popExit(enabled = true)
}
