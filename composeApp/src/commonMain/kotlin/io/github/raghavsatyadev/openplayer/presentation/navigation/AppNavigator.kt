package io.github.raghavsatyadev.openplayer.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import io.github.raghavsatyadev.appkit.nav.selectTopLevelTab
import kotlin.reflect.KClass

/**
 * Pure Android `androidx.navigation:navigation-compose:2.10.2` navigator wrapper.
 *
 * Delegates multi-back-stack tab state (`saveState` / `restoreState`) and predictive-back
 * `SeekableTransitionState` directly to Google's [NavHostController], preserving the exact
 * helper API consumed across all OpenPlayer screens.
 */
@Stable
class AppNavigator(
    val rawController: NavHostController,
    val startDestination: Screen = Screen.Home,
) {
    private var currentState by mutableStateOf<Screen?>(startDestination)
    private var previousState by mutableStateOf<Screen?>(null)
    private var activeTabState by mutableStateOf<Screen>(
        startDestination.takeIf { it.mainTabIndex != null } ?: Screen.Home
    )

    val current: Screen? get() = currentState

    val previous: Screen? get() = previousState

    /** The main tab whose stack is showing. */
    val currentTab: Screen? get() = activeTabState

    internal fun syncFromController(activeTabKeyOverride: String? = null) {
        val currentScreen = rawController.currentBackStackEntry?.toScreenOrNull()
        val previousScreen = rawController.previousBackStackEntry?.toScreenOrNull()
        if (currentScreen != null) {
            currentState = currentScreen
            if (currentScreen.mainTabIndex != null) {
                activeTabState = currentScreen
            }
        }
        previousState = previousScreen
        if (activeTabKeyOverride != null && currentScreen?.mainTabIndex == null) {
            tabFromKey(activeTabKeyOverride)?.let { activeTabState = it }
        }
    }

    /**
     * Pushes [route] unless the same screen with the same arguments is already on top. Routes that
     * differ only in [Screen.withoutTransitionFlags] flags (`fromCard`) count as the same.
     */
    fun navigateSafely(route: Screen): Boolean {
        if (current?.withoutTransitionFlags() == route.withoutTransitionFlags()) return false
        rawController.navigate(route)
        return true
    }

    /**
     * Pushes [route] after removing the topmost [patternToPop] entry and everything above it, so
     * jumping from one album to another doesn't pile up album screens.
     */
    fun navigateSafelyReplacing(route: Screen, patternToPop: KClass<out Screen>): Boolean {
        rawController.navigate(route) {
            popUpTo(patternToPop) { inclusive = true }
        }
        return true
    }

    /** Pops the top screen. Returns false at the root, where the OS handles back-to-home. */
    fun popBackStack(): Boolean {
        if (rawController.previousBackStackEntry == null) return false
        return rawController.popBackStack()
    }

    /** Pops back to the topmost [screen] entry (also removing it when [inclusive]). */
    fun popBackStack(screen: KClass<out Screen>, inclusive: Boolean): Boolean {
        return rawController.popBackStack(route = screen, inclusive = inclusive)
    }

    fun navigateUp(): Boolean = popBackStack()

    /** Switches to main tab [tab], restoring the detail screens it had open via `NavHost`. */
    fun navigateToTopLevelSafely(tab: Screen): Boolean {
        if (current == tab) return false
        if (tab.mainTabIndex != null) activeTabState = tab
        rawController.selectTopLevelTab(tab)
        return true
    }

    /** Switches to main tab [tab] and drops any detail screens it had open. */
    fun navigateToTabRoot(tab: Screen): Boolean {
        if (tab.mainTabIndex != null) activeTabState = tab
        if (rawController.popBackStack(route = tab, inclusive = false)) {
            return true
        }
        if (current == tab) return false
        rawController.navigate(tab) {
            popUpTo(rawController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = false
        }
        return true
    }

    /** Replaces the whole stack with [root]. */
    fun resetRoot(root: Screen) {
        if (root.mainTabIndex != null) activeTabState = root
        if (current == root && rawController.previousBackStackEntry == null) return
        val graphId = runCatching { rawController.graph.id }.getOrNull() ?: return
        rawController.navigate(root) {
            popUpTo(graphId) { inclusive = true }
            launchSingleTop = true
        }
    }
}

@Composable
fun rememberAppNavigator(
    startDestination: Screen = Screen.Home,
    navController: NavHostController = rememberNavController(),
): AppNavigator {
    var savedTabKey by rememberSaveable {
        mutableStateOf(tabKeyOf(startDestination))
    }
    val navigator = remember(navController, startDestination) {
        AppNavigator(rawController = navController, startDestination = startDestination)
    }
    DisposableEffect(navController, navigator) {
        navigator.syncFromController(savedTabKey)
        val listener = NavController.OnDestinationChangedListener { _, _, _ ->
            navigator.syncFromController()
            navigator.currentTab?.let { savedTabKey = tabKeyOf(it) }
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose { navController.removeOnDestinationChangedListener(listener) }
    }
    return navigator
}

private fun tabKeyOf(screen: Screen): String = when (screen) {
    Screen.Search -> "search"
    Screen.Library -> "library"
    else -> "home"
}

private fun tabFromKey(key: String): Screen? = when (key) {
    "home" -> Screen.Home
    "search" -> Screen.Search
    "library" -> Screen.Library
    else -> null
}

/** Compile-time type-safe decoder from a [NavBackStackEntry] back to its [Screen] route. */
internal fun NavBackStackEntry.toScreenOrNull(): Screen? {
    val dest = destination
    return runCatching {
        when {
            dest.hasRoute<Screen.Home>() -> Screen.Home
            dest.hasRoute<Screen.Search>() -> Screen.Search
            dest.hasRoute<Screen.Library>() -> Screen.Library
            dest.hasRoute<Screen.Settings>() -> Screen.Settings
            dest.hasRoute<Screen.Setup>() -> Screen.Setup
            dest.hasRoute<Screen.Accounts>() -> toRoute<Screen.Accounts>()
            dest.hasRoute<Screen.SettingsCategory>() -> toRoute<Screen.SettingsCategory>()
            dest.hasRoute<Screen.PaletteStyle>() -> toRoute<Screen.PaletteStyle>()
            dest.hasRoute<Screen.Experimental>() -> toRoute<Screen.Experimental>()
            dest.hasRoute<Screen.LyricsSettings>() -> toRoute<Screen.LyricsSettings>()
            dest.hasRoute<Screen.NavBarCrRad>() -> toRoute<Screen.NavBarCrRad>()
            dest.hasRoute<Screen.PlaylistDetail>() -> toRoute<Screen.PlaylistDetail>()
            dest.hasRoute<Screen.DailyMixScreen>() -> Screen.DailyMixScreen
            dest.hasRoute<Screen.RecentlyPlayed>() -> Screen.RecentlyPlayed
            dest.hasRoute<Screen.Stats>() -> toRoute<Screen.Stats>()
            dest.hasRoute<Screen.Recap>() -> toRoute<Screen.Recap>()
            dest.hasRoute<Screen.Duplicates>() -> toRoute<Screen.Duplicates>()
            dest.hasRoute<Screen.GenreDetail>() -> toRoute<Screen.GenreDetail>()
            dest.hasRoute<Screen.DJSpace>() -> Screen.DJSpace
            dest.hasRoute<Screen.AlbumDetail>() -> toRoute<Screen.AlbumDetail>()
            dest.hasRoute<Screen.ArtistDetail>() -> toRoute<Screen.ArtistDetail>()
            dest.hasRoute<Screen.EditTransition>() -> toRoute<Screen.EditTransition>()
            dest.hasRoute<Screen.About>() -> toRoute<Screen.About>()
            dest.hasRoute<Screen.Licenses>() -> Screen.Licenses
            dest.hasRoute<Screen.EasterEgg>() -> Screen.EasterEgg
            dest.hasRoute<Screen.ArtistSettings>() -> toRoute<Screen.ArtistSettings>()
            dest.hasRoute<Screen.DelimiterConfig>() -> Screen.DelimiterConfig
            dest.hasRoute<Screen.WordDelimiterConfig>() -> Screen.WordDelimiterConfig
            dest.hasRoute<Screen.ExcludedDirectories>() -> Screen.ExcludedDirectories
            dest.hasRoute<Screen.Equalizer>() -> toRoute<Screen.Equalizer>()
            dest.hasRoute<Screen.DeviceCapabilities>() -> toRoute<Screen.DeviceCapabilities>()
            dest.hasRoute<Screen.NavidromeDashboard>() -> Screen.NavidromeDashboard
            dest.hasRoute<Screen.JellyfinDashboard>() -> Screen.JellyfinDashboard
            dest.hasRoute<Screen.CloudDownloads>() -> toRoute<Screen.CloudDownloads>()
            dest.hasRoute<Screen.Updates>() -> toRoute<Screen.Updates>()
            dest.hasRoute<Screen.AudioBookmarks>() -> Screen.AudioBookmarks
            dest.hasRoute<Screen.AudioBookmarkFolder>() -> toRoute<Screen.AudioBookmarkFolder>()
            else -> null
        }
    }.getOrNull()
}
