package io.github.raghavsatyadev.openplayer.presentation.splash

import androidx.core.splashscreen.SplashScreenViewProvider

/**
 * How long the system splash icon (splash_icon_animated) still has to play. OpenPlayerSplash
 * starts from the icon's last frame, so the system view should only hand over once it is there;
 * otherwise the mark would jump from mid-animation to its settled pose. Zero when it is done or
 * the platform does not report the animation (API 30, where the icon does not animate).
 */
internal fun SplashScreenViewProvider.remainingIconAnimationMillis(): Long {
    val duration = iconAnimationDurationMillis
    val start = iconAnimationStartMillis
    if (duration <= 0L || start <= 0L) return 0L
    // iconAnimationStartMillis is wall-clock (System.currentTimeMillis), not uptime.
    return (start + duration - System.currentTimeMillis()).coerceIn(0L, duration)
}
