package io.github.raghavsatyadev.openplayer.presentation.navigation

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import io.github.raghavsatyadev.appkit.motion.animationsEnabled
import io.github.raghavsatyadev.appkit.nav.LocalSharedTransitionScope
import io.github.raghavsatyadev.appkit.nav.ProvideNavVisibility
import io.github.raghavsatyadev.openplayer.presentation.components.LocalScreenKey
import io.github.raghavsatyadev.openplayer.presentation.components.ScreenWrapper
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.PlayerViewModel

/** What every destination needs from the host. */
internal class AppEntryDeps(
    val navController: AppNavigator,
    val playerViewModel: PlayerViewModel,
    val paddingValues: PaddingValues,
    val onSearchBarActiveChange: (Boolean) -> Unit,
    val onOpenSidebar: () -> Unit,
)

@Composable
fun AppNavigation(
    playerViewModel: PlayerViewModel,
    navController: AppNavigator,
    paddingValues: PaddingValues,
    onSearchBarActiveChange: (Boolean) -> Unit,
    onOpenSidebar: () -> Unit,
) {
    val deps = AppEntryDeps(
        navController = navController,
        playerViewModel = playerViewModel,
        paddingValues = paddingValues,
        onSearchBarActiveChange = onSearchBarActiveChange,
        onOpenSidebar = onOpenSidebar,
    )
    val motion = animationsEnabled()
    SharedTransitionLayout {
        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
            NavHost(
                navController = navController.rawController,
                startDestination = navController.startDestination,
                enterTransition = { resolveEnterTransition(motion) },
                exitTransition = { resolveExitTransition(motion) },
                popEnterTransition = { resolvePopEnterTransition(motion) },
                popExitTransition = { resolvePopExitTransition(motion) },
                predictivePopEnterTransition = { resolvePopEnterTransition(motion) },
                predictivePopExitTransition = { resolvePopExitTransition(motion) },
            ) {
                mainEntries(deps)
                settingsEntries(deps)
            }
        }
    }
}

/**
 * Registers a typed `@Serializable` destination on [NavHost], wrapping content in AppKit's
 * [ProvideNavVisibility] (`LocalNavAnimatedVisibilityScope`) and [LocalScreenKey].
 */
internal inline fun <reified K : Screen> NavGraphBuilder.screen(
    noinline content: @Composable (K) -> Unit
) {
    composable<K> { entry ->
        val key = entry.toRoute<K>()
        ProvideNavVisibility(this) {
            CompositionLocalProvider(LocalScreenKey provides key) {
                content(key)
            }
        }
    }
}

/** [screen] plus [ScreenWrapper], grown out of its card when it was opened from one. */
internal inline fun <reified K : Screen> NavGraphBuilder.wrappedScreen(
    deps: AppEntryDeps,
    noinline content: @Composable (K) -> Unit
) {
    screen<K> { key ->
        val container = key.container
        val modifier = if (container != null) {
            Modifier.sharedContainer(container, fullScreen = true, cardCorner = key.containerCorner)
        } else {
            Modifier
        }
        Box(modifier) {
            ScreenWrapper(navController = deps.navController, playerViewModel = deps.playerViewModel) {
                content(key)
            }
        }
    }
}
