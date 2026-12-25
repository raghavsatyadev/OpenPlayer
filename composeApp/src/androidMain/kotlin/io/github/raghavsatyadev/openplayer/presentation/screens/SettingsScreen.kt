package io.github.raghavsatyadev.openplayer.presentation.screens

import io.github.raghavsatyadev.appkit.diagnostics.ui.DiagnosticsSettingsSection
import io.github.raghavsatyadev.appkit.theme.AppThemeMode
import io.github.raghavsatyadev.appkit.theme.ui.ExpressiveThemeSwitchRow
import io.github.raghavsatyadev.openplayer.presentation.components.MiniPlayerBottomSpacer
import io.github.raghavsatyadev.openplayer.presentation.navigation.container
import io.github.raghavsatyadev.openplayer.presentation.navigation.sharedContainer
import io.github.raghavsatyadev.openplayer.presentation.utils.AppBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.openplayer.presentation.components.CollapsibleCommonTopBar
import io.github.raghavsatyadev.openplayer.presentation.components.MiniPlayerHeight
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.settings.search.SearchResultSection
import io.github.raghavsatyadev.openplayer.presentation.settings.search.SettingsFuzzySearchEngine
import io.github.raghavsatyadev.openplayer.presentation.settings.search.SettingsRegistry
import io.github.raghavsatyadev.openplayer.presentation.settings.search.SettingsSearchResultsContent
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.PlayerViewModel
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.SettingsViewModel
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import io.github.raghavsatyadev.openplayer.presentation.navigation.AppNavigator
import io.github.raghavsatyadev.openplayer.presentation.navigation.Screen
import io.github.raghavsatyadev.openplayer.resources.*
import io.github.raghavsatyadev.openplayer.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
        navController: AppNavigator,
        playerViewModel: PlayerViewModel,
        onNavigationIconClick: () -> Unit,
        settingsViewModel: SettingsViewModel = koinViewModel()
) {
    val uiState by settingsViewModel.uiState.collectAsStateWithLifecycle()

    SettingsScreenContent(
        appThemeMode = uiState.appThemeMode,
        onAppThemeModeChange = settingsViewModel::setAppThemeMode,
        onNavigationIconClick = onNavigationIconClick,
        onNavigate = { navController.navigateSafely(it) },
        onReplayOnboarding = settingsViewModel::resetSetupFlow,
        searchResultsContent = { query, results, contentPadding, modifier ->
            SettingsSearchResultsContent(
                query = query,
                results = results,
                uiState = uiState,
                settingsViewModel = settingsViewModel,
                navController = navController,
                contentPadding = contentPadding,
                modifier = modifier
            )
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsScreenContent(
    appThemeMode: AppThemeMode = AppThemeMode.DARK,
    onAppThemeModeChange: (AppThemeMode) -> Unit = {},
    onNavigationIconClick: () -> Unit = {},
    onNavigate: (Screen) -> Unit = {},
    onReplayOnboarding: () -> Unit = {},
    searchResultsContent: @Composable (query: String, results: List<SearchResultSection>, contentPadding: PaddingValues, modifier: Modifier) -> Unit = { _, _, _, _ -> },
) {
    val inPreview = androidx.compose.ui.platform.LocalInspectionMode.current
    val transitionState = remember { MutableTransitionState(inPreview) }
    LaunchedEffect(true) { transitionState.targetState = true }

    val transition = rememberTransition(transitionState, label = "SettingsAppearTransition")

    val contentAlpha by
            transition.animateFloat(
                    label = "ContentAlpha",
                    transitionSpec = { tween(durationMillis = 500) }
            ) { if (it) 1f else 0f }

    val contentOffset by
            transition.animateDp(
                    label = "ContentOffset",
                    transitionSpec = { tween(durationMillis = 400, easing = FastOutSlowInEasing) }
            ) { if (it) 0.dp else 40.dp }

    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    val lazyListState = rememberLazyListState()

    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val minTopBarHeight = 64.dp + statusBarHeight
    val maxTopBarHeight = 180.dp 

    val minTopBarHeightPx = with(density) { minTopBarHeight.toPx() }
    val maxTopBarHeightPx = with(density) { maxTopBarHeight.toPx() }

    val topBarHeight = remember { Animatable(maxTopBarHeightPx) }
    var collapseFraction by remember { mutableStateOf(0f) }

    LaunchedEffect(topBarHeight.value) {
        collapseFraction =
                1f -
                        ((topBarHeight.value - minTopBarHeightPx) /
                                        (maxTopBarHeightPx - minTopBarHeightPx))
                                .coerceIn(0f, 1f)
    }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                val isScrollingDown = delta < 0

                if (!isScrollingDown &&
                                (lazyListState.firstVisibleItemIndex > 0 ||
                                        lazyListState.firstVisibleItemScrollOffset > 0)
                ) {
                    return Offset.Zero
                }

                val previousHeight = topBarHeight.value
                val newHeight =
                        (previousHeight + delta).coerceIn(minTopBarHeightPx, maxTopBarHeightPx)
                val consumed = newHeight - previousHeight

                if (consumed.roundToInt() != 0) {
                    coroutineScope.launch { topBarHeight.snapTo(newHeight) }
                }

                val canConsumeScroll = !(isScrollingDown && newHeight == minTopBarHeightPx)
                return if (canConsumeScroll) Offset(0f, consumed) else Offset.Zero
            }
        }
    }

    LaunchedEffect(lazyListState.isScrollInProgress) {
        if (!lazyListState.isScrollInProgress) {
            val shouldExpand = topBarHeight.value > (minTopBarHeightPx + maxTopBarHeightPx) / 2
            val canExpand =
                    lazyListState.firstVisibleItemIndex == 0 &&
                            lazyListState.firstVisibleItemScrollOffset == 0

            val targetValue =
                    if (shouldExpand && canExpand) maxTopBarHeightPx else minTopBarHeightPx

            if (topBarHeight.value != targetValue) {
                coroutineScope.launch {
                    topBarHeight.animateTo(targetValue, spring(stiffness = Spring.StiffnessMedium))
                }
            }
        }
    }

    // Kept as a TextFieldValue so the caret survives navigating into a result and back;
    // a plain String restored the field with the cursor parked at the start.
    var searchFieldValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(""))
    }
    val searchQuery = searchFieldValue.text
    var isSearchActive by rememberSaveable { mutableStateOf(false) }

    val searchFocusRequester = remember { FocusRequester() }
    LaunchedEffect(isSearchActive) {
        if (isSearchActive) {
            if (searchFieldValue.selection != TextRange(searchFieldValue.text.length)) {
                searchFieldValue = searchFieldValue.copy(selection = TextRange(searchFieldValue.text.length))
            }
            kotlinx.coroutines.delay(150)
            searchFocusRequester.requestFocus()
        }
    }

    // The search overlay is a state of this screen, not a destination, so the system Back
    // gesture has to dismiss it first instead of popping Settings entirely.
    AppBackHandler(enabled = isSearchActive) {
        isSearchActive = false
        searchFieldValue = TextFieldValue("")
    }

    val searchResults by produceState(emptyList<SearchResultSection>(), searchQuery) {
        value = if (searchQuery.isNotBlank()) {
            SettingsFuzzySearchEngine.search(searchQuery, SettingsRegistry.allSettings)
        } else {
            emptyList()
        }
    }
    Box(
            modifier =
                    Modifier.nestedScroll(nestedScrollConnection).fillMaxSize().graphicsLayer {
                        alpha = contentAlpha
                        translationY = contentOffset.toPx()
                    }
    ) {
        val currentTopBarHeightDp = with(density) { topBarHeight.value.toDp() }
        LazyColumn(
                state = lazyListState,
                contentPadding = PaddingValues(
                    top = currentTopBarHeightDp + 8.dp,
                    start = 16.dp,
                    end = 16.dp,
                    bottom = MiniPlayerHeight + MiniPlayerBottomSpacer +
                    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
        ) {
            // Persistent docked search bar
            item {
                Surface(
                    onClick = { isSearchActive = true },
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp)
                    ) {
                        Icon(
                            imageVector = vectorResource(Res.drawable.rounded_search_24),
                            contentDescription = stringResource(Res.string.search),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = stringResource(Res.string.settings_search_hint),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            item {
                val colorScheme = MaterialTheme.colorScheme
                SettingsSectionHeader("Appearance")
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    ExpressiveThemeSwitchRow(
                        mode = appThemeMode,
                        onModeChange = onAppThemeModeChange,
                        title = stringResource(Res.string.setcat_app_theme_label),
                        lightLabel = stringResource(Res.string.setup_theme_light_title),
                        darkLabel = stringResource(Res.string.setup_theme_dark_title),
                        leading = {
                            Icon(
                                imageVector = vectorResource(Res.drawable.rounded_light_mode_24),
                                contentDescription = null,
                                tint = colorScheme.secondary,
                            )
                        },
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                ExpressiveSettingsGroup {
                    mainSettingsEntries.forEachIndexed { index, entry ->
                        val shape = settingsGroupItemShape(index, mainSettingsEntries.size)
                        val colors = colorScheme.settingsIconColors(entry.iconTone)

                        // Every row grows into the screen it opens; the route names the container.
                        Box(entry.route.container?.let { Modifier.sharedContainer(it) } ?: Modifier) {
                            when (entry) {
                                is MainSettingsEntry.Category -> ExpressiveCategoryItem(
                                    category = entry.category,
                                    customColors = colors,
                                    onClick = { onNavigate(entry.route) },
                                    shape = shape
                                )
                                is MainSettingsEntry.Destination -> ExpressiveNavigationItem(
                                    title = stringResource(entry.titleRes),
                                    subtitle = stringResource(entry.subtitleRes),
                                    icon = vectorResource(entry.iconRes),
                                    colors = colors,
                                    onClick = { onNavigate(entry.route) },
                                    shape = shape
                                )
                            }
                        }
                        if (index < mainSettingsEntries.lastIndex) {
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                SettingsSectionHeader("Re-run Setup Guide")
                ExpressiveSettingsGroup {
                    ExpressiveNavigationItem(
                        title = "Re-run Setup Guide",
                        subtitle = "Permissions, folders, servers & lyrics",
                        icon = vectorResource(Res.drawable.rounded_refresh_24),
                        colors = colorScheme.primaryContainer to colorScheme.onPrimaryContainer,
                        onClick = onReplayOnboarding,
                        shape = RoundedCornerShape(24.dp),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                SettingsSectionHeader("Diagnostics & Logs")
                DiagnosticsSettingsSection()
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
        CollapsibleCommonTopBar(
                title = stringResource(Res.string.settings_top_bar_title),
                collapseFraction = collapseFraction,
                headerHeight = currentTopBarHeightDp,
                onBackClick = onNavigationIconClick
        )

        SettingsSearchOverlay(
            visible = isSearchActive,
            searchFieldValue = searchFieldValue,
            onSearchFieldValueChange = { searchFieldValue = it },
            searchFocusRequester = searchFocusRequester,
            searchResults = searchResults,
            onClose = {
                isSearchActive = false
                searchFieldValue = TextFieldValue("")
            },
            searchResultsContent = searchResultsContent,
        )

        var isTransitioning by remember { mutableStateOf(!inPreview) }
        LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(io.github.raghavsatyadev.openplayer.presentation.navigation.TRANSITION_DURATION.toLong())
            isTransitioning = false
        }

        if (isTransitioning) {
            Box(modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                     awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent()
                        }
                    }
                }
            )
        }
    }
}

@Preview
@Composable
private fun SettingsScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        SettingsScreenContent(appThemeMode = AppThemeMode.LIGHT)
    }
}

@Preview
@Composable
private fun SettingsScreenDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        SettingsScreenContent(appThemeMode = AppThemeMode.DARK)
    }
}
