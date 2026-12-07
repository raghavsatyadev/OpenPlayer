package io.github.raghavsatyadev.openplayer.presentation.navigation

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.NavigationBackHandler
import androidx.navigation3.scene.SinglePaneSceneStrategy
import androidx.navigation3.scene.rememberNavigationEventState
import androidx.navigation3.scene.rememberSceneState
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay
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
    onOpenSidebar: () -> Unit
) {
    val deps = AppEntryDeps(
        navController = navController,
        playerViewModel = playerViewModel,
        paddingValues = paddingValues,
        onSearchBarActiveChange = onSearchBarActiveChange,
        onOpenSidebar = onOpenSidebar,
    )
    val onBack: () -> Unit = { navController.popBackStack() }
    // Album and playlist cards grow into their detail screens (see sharedContainer). The scene
    // state is built inside the layout and handed its scope, so NavDisplay drives the shared
    // bounds from the same seekable transition the predictive back gesture scrubs.
    SharedTransitionLayout {
        val decoratedEntries = rememberDecoratedNavEntries(
            backStack = navController.backStack,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                mainEntries(deps)
                settingsEntries(deps)
            },
        )
        val sceneState = rememberSceneState(
            entries = decoratedEntries,
            sceneStrategies = listOf(SinglePaneSceneStrategy()),
            sharedTransitionScope = this,
            onBack = onBack,
        )
        // One state object for every back (edge swipe, back key, in-app button):
        // swapping it mid-gesture stops the screen following the finger.
        val backEventState = rememberNavigationEventState(sceneState)
        NavigationBackHandler(sceneState, backEventState, onBackCompleted = onBack)
        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
            NavDisplay(
                sceneState = sceneState,
                navigationEventState = backEventState,
                transitionSpec = { pushTransform(initialState, targetState) },
                popTransitionSpec = { popTransform(initialState, targetState) },
                predictivePopTransitionSpec = { popTransform(initialState, targetState) },
            )
        }
    }
}

/**
 * Registers a destination: tags main tabs with their index (for the tab slide) and provides the
 * entry's key to [ScreenWrapper], which uses it to round and dim screens that are covered.
 */
internal inline fun <reified K : Screen> EntryProviderScope<NavKey>.screen(
    noinline content: @Composable (K) -> Unit
) {
    entry<K>(
        metadata = { key ->
            (key.mainTabIndex?.let { mapOf(MAIN_TAB_INDEX to it) } ?: emptyMap()) +
                growsMetadata(key.container)
        }
    ) { key ->
        CompositionLocalProvider(
            LocalScreenKey provides key,
            LocalEntryVisibilityScope provides LocalNavAnimatedContentScope.current,
        ) { content(key) }
    }
}

/** [screen] plus the usual [ScreenWrapper], grown out of its card when it was opened from one. */
internal inline fun <reified K : Screen> EntryProviderScope<NavKey>.wrappedScreen(
    deps: AppEntryDeps,
    noinline content: @Composable (K) -> Unit
) {
    screen<K> { key ->
        // A screen opened from a card is wrapped whole, background included, so it grows out of it.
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
