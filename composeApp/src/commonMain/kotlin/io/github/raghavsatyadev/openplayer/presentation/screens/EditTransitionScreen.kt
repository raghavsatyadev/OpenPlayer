package io.github.raghavsatyadev.openplayer.presentation.screens


import io.github.raghavsatyadev.appkit.components.IconTooltip
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import io.github.raghavsatyadev.openplayer.presentation.navigation.AppNavigator
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.TransitionUiState
import io.github.raghavsatyadev.openplayer.data.model.Curve
import io.github.raghavsatyadev.openplayer.data.model.TransitionMode
import io.github.raghavsatyadev.openplayer.data.model.TransitionSettings
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.TransitionViewModel
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.components.MiniPlayerBottomSpacer
import io.github.raghavsatyadev.openplayer.presentation.components.MiniPlayerHeight
import io.github.raghavsatyadev.openplayer.presentation.components.rememberSyncedSliderState
import racra.compose.smooth_corner_rect_library.AbsoluteSmoothCornerShape
import java.util.concurrent.TimeUnit
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import io.github.raghavsatyadev.openplayer.resources.*
import io.github.raghavsatyadev.openplayer.resources.stringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun EditTransitionScreen(
    navController: AppNavigator,
    playlistId: String? = null,
    isMiniPlayerVisible: Boolean = false,
    viewModel: TransitionViewModel = koinViewModel { parametersOf(playlistId) }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val isPlaylistScope = uiState.playlistId != null

    LaunchedEffect(uiState.isSaved, isPlaylistScope, uiState.useGlobalDefaults) {
        if (uiState.isSaved) {
            val messageRes = if (isPlaylistScope && uiState.useGlobalDefaults) {
                Res.string.presentation_batch_d_transition_snackbar_using_global
            } else {
                Res.string.presentation_batch_d_transition_snackbar_saved
            }
            snackbarHostState.showSnackbar(message = getString(messageRes))
        }
    }

    EditTransitionScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        isMiniPlayerVisible = isMiniPlayerVisible,
        onBackClick = { navController.navigateUp() },
        onSaveClick = { viewModel.saveSettings() },
        onResetToGlobal = { viewModel.useGlobalDefaults() },
        onEnableOverride = { viewModel.enablePlaylistOverride() },
        onModeSelected = viewModel::updateMode,
        onDurationChange = viewModel::updateDuration,
        onCurveInSelected = viewModel::updateCurveIn,
        onCurveOutSelected = viewModel::updateCurveOut,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun EditTransitionScreenContent(
    uiState: io.github.raghavsatyadev.openplayer.presentation.viewmodel.TransitionUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    isMiniPlayerVisible: Boolean = false,
    onBackClick: () -> Unit,
    onSaveClick: () -> Unit,
    onResetToGlobal: () -> Unit,
    onEnableOverride: () -> Unit,
    onModeSelected: (TransitionMode) -> Unit,
    onDurationChange: (Int) -> Unit,
    onCurveInSelected: (Curve) -> Unit,
    onCurveOutSelected: (Curve) -> Unit,
) {
    val displayedSettings = if (uiState.useGlobalDefaults) {
        uiState.globalSettings
    } else {
        uiState.rule?.settings ?: uiState.globalSettings
    }
    val isPlaylistScope = uiState.playlistId != null
    val hasCustomRule = uiState.rule != null && !uiState.useGlobalDefaults
    val isCrossfadeEnabled = displayedSettings.mode != TransitionMode.NONE
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        snackbarHost = {
            // Stay above the floating mini player.
            val miniPlayerClearance =
                if (isMiniPlayerVisible) MiniPlayerHeight + MiniPlayerBottomSpacer else 0.dp
            SnackbarHost(snackbarHostState, Modifier.padding(bottom = miniPlayerClearance))
        },
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        modifier = Modifier.padding(start = 4.dp),
                        text = if (isPlaylistScope) {
                            stringResource(Res.string.presentation_batch_d_transition_title_playlist_rules)
                        } else {
                            stringResource(Res.string.presentation_batch_d_transition_title_global)
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    val backLabel = stringResource(Res.string.auth_cd_back)
                    IconTooltip(backLabel) {
                        FilledIconButton(
                            modifier = Modifier
                                .padding(start = 10.dp),
                            onClick = onBackClick,
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                        ) {
                            Icon(painterResource(Res.drawable.rounded_arrow_back_24), contentDescription = backLabel, tint = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                },
                actions = {
                    val saveLabel = stringResource(Res.string.presentation_batch_d_transition_save_cd)
                    IconTooltip(saveLabel) {
                        FilledTonalIconButton(
                            modifier = Modifier.padding(end = 10.dp),
                            onClick = onSaveClick,
                            enabled = !uiState.isLoading,
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer, contentColor = MaterialTheme.colorScheme.onTertiaryContainer)
                        ){
                            Icon(vectorResource(Res.drawable.rounded_save_filled_24), contentDescription = saveLabel)
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                ContainedLoadingIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = paddingValues.calculateTopPadding())
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(
                    bottom = MiniPlayerHeight + MiniPlayerBottomSpacer +
                        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item {
                    Text(
                        text = if (isPlaylistScope) {
                            stringResource(Res.string.presentation_batch_d_transition_intro_playlist)
                        } else {
                            stringResource(Res.string.presentation_batch_d_transition_intro_global)
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                item {
                    TransitionSummaryCard(
                        isPlaylistScope = isPlaylistScope,
                        hasCustomRule = hasCustomRule,
                        followingGlobal = uiState.useGlobalDefaults,
                        onResetToGlobal = onResetToGlobal,
                        onEnableOverride = onEnableOverride,
                        enabled = isPlaylistScope
                    )
                }

                item {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }

                item {
                    TransitionModeSection(
                        selected = displayedSettings.mode,
                        onModeSelected = onModeSelected
                    )
                }

                item {
                    AnimatedVisibility(
                        visible = isCrossfadeEnabled,
                        enter = expandVertically(tween(300)) + fadeIn(tween(300)),
                        exit = shrinkVertically(tween(300)) + fadeOut(tween(300))
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                            TransitionDurationSection(
                                settings = displayedSettings,
                                onDurationChange = onDurationChange
                            )

                            TransitionCurvesSection(
                                settings = displayedSettings,
                                onCurveInSelected = onCurveInSelected,
                                onCurveOutSelected = onCurveOutSelected
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun EditTransitionScreenPlaylistLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        EditTransitionScreenContent(
            uiState = PreviewFixtures.sampleTransitionUiState,
            onBackClick = {},
            onSaveClick = {},
            onResetToGlobal = {},
            onEnableOverride = {},
            onModeSelected = {},
            onDurationChange = {},
            onCurveInSelected = {},
            onCurveOutSelected = {},
        )
    }
}

@Preview
@Composable
private fun EditTransitionScreenGlobalDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        EditTransitionScreenContent(
            uiState = TransitionUiState(isLoading = false, playlistId = null),
            onBackClick = {},
            onSaveClick = {},
            onResetToGlobal = {},
            onEnableOverride = {},
            onModeSelected = {},
            onDurationChange = {},
            onCurveInSelected = {},
            onCurveOutSelected = {},
        )
    }
}

@Composable
private fun TransitionSummaryCard(
    isPlaylistScope: Boolean,
    hasCustomRule: Boolean,
    followingGlobal: Boolean,
    onResetToGlobal: () -> Unit,
    onEnableOverride: () -> Unit,
    enabled: Boolean
) {
    ElevatedCard(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        vectorResource(Res.drawable.rounded_auto_awesome_motion_filled_24),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.presentation_batch_d_transition_active_status),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = when {
                            !isPlaylistScope -> stringResource(Res.string.presentation_batch_d_transition_status_global_default)
                            followingGlobal -> stringResource(Res.string.presentation_batch_d_transition_status_following_global)
                            hasCustomRule -> stringResource(Res.string.presentation_batch_d_transition_status_custom_override)
                            else -> stringResource(Res.string.presentation_batch_d_transition_status_playlist_default)
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            AnimatedVisibility(visible = isPlaylistScope) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Column(modifier = Modifier
                            .weight(1f)
                            .padding(end = 16.dp)) {
                            Text(stringResource(Res.string.presentation_batch_d_transition_custom_override_title), style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = stringResource(Res.string.presentation_batch_d_transition_custom_override_body),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = !followingGlobal,
                            onCheckedChange = { isEnabled -> if (isEnabled) onEnableOverride() else onResetToGlobal() },
                            enabled = enabled,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary,
                                uncheckedBorderColor = MaterialTheme.colorScheme.outline,
                                uncheckedThumbColor = MaterialTheme.colorScheme.outline
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TransitionModeSection(
    selected: TransitionMode,
    onModeSelected: (TransitionMode) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(vectorResource(Res.drawable.rounded_graphic_eq_24), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column {
                Text(stringResource(Res.string.presentation_batch_d_transition_style_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(Res.string.presentation_batch_d_transition_style_subtitle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        ExpressiveMorphingToggle(
            options = remember { persistentListOf(TransitionMode.NONE, TransitionMode.OVERLAP) },
            selectedOption = selected,
            onOptionSelected = onModeSelected
        )
    }
}

@Composable
private fun ExpressiveMorphingToggle(
    options: ImmutableList<TransitionMode>,
    selectedOption: TransitionMode,
    onOptionSelected: (TransitionMode) -> Unit
) {
    val selectedIndex = if (selectedOption == TransitionMode.OVERLAP) 1 else 0
    val shape = CircleShape
    val crossfadeLabel = stringResource(Res.string.presentation_batch_d_transition_mode_crossfade)
    val noneLabel = stringResource(Res.string.presentation_batch_d_transition_mode_none)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(4.dp)
    ) {
        val maxWidth = maxWidth
        val indicatorWidth = maxWidth / 2

        val indicatorOffset by animateDpAsState(
            targetValue = if (selectedIndex == 1) indicatorWidth else 0.dp,
            animationSpec = tween(durationMillis = 300),
            label = "offset"
        )

        Box(
            modifier = Modifier
                .width(indicatorWidth)
                .fillMaxSize()
                .offset(x = indicatorOffset)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer)
        )

        Row(modifier = Modifier.fillMaxSize()) {
            options.forEach { mode ->
                val isSelected = selectedOption == mode
                val title = if (mode == TransitionMode.OVERLAP) crossfadeLabel else noneLabel

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(CircleShape)
                        .clickable { onOptionSelected(mode) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected)
                            MaterialTheme.colorScheme.onSecondaryContainer
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransitionDurationSection(
    settings: TransitionSettings,
    onDurationChange: (Int) -> Unit
) {
    val durationInSeconds = TimeUnit.MILLISECONDS.toSeconds(settings.durationMs.toLong()).toInt()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(24.dp))
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(stringResource(Res.string.presentation_batch_d_transition_duration_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(Res.string.presentation_batch_d_transition_duration_subtitle_format, durationInSeconds),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            val resetLabel = stringResource(Res.string.presentation_batch_d_transition_reset_cd)
            IconTooltip(resetLabel) {
                FilledIconButton(
                    onClick = { onDurationChange(TransitionSettings().durationMs) },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Icon(vectorResource(Res.drawable.rounded_tune_24), contentDescription = resetLabel)
                }
            }
        }

        CrossfadeVisualizer(durationMs = settings.durationMs)

        Slider(
            state = rememberSyncedSliderState(
                value = settings.durationMs.toFloat(),
                steps = 11,
                valueRange = 0f..12000f
            ),
            onValueChange = { onDurationChange(it.toInt()) },
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            ),
            thumb = {
                Box(
                    modifier = Modifier
                        .size(height = 36.dp, width = 8.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                )
            }
        )
    }
}

@Composable
private fun CrossfadeVisualizer(durationMs: Int) {
    val maxDuration = 12000f
    val normalized = durationMs.coerceIn(0, 12000)
    val overlapFactor by animateFloatAsState(targetValue = normalized / maxDuration, label = "width")

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                stringResource(Res.string.presentation_batch_d_transition_visualizer_current),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary
            )
            Text(
                stringResource(Res.string.presentation_batch_d_transition_visualizer_next),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .height(8.dp)
                        .background(
                            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp)
                        )
                ) {
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .height(8.dp)
                        .background(
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp)
                        )
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.1f + (overlapFactor * 0.4f))
                    .background(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                    .height(32.dp)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .background(
                                color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f),
                                shape = AbsoluteSmoothCornerShape(
                                    cornerRadiusTR = 0.dp,
                                    smoothnessAsPercentTL = 60,
                                    cornerRadiusTL = 50.dp,
                                    smoothnessAsPercentTR = 60,
                                    cornerRadiusBR = 0.dp,
                                    smoothnessAsPercentBL = 60,
                                    cornerRadiusBL = 50.dp,
                                    smoothnessAsPercentBR = 60
                                )
                            )
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .background(
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f),
                                shape = AbsoluteSmoothCornerShape(
                                    cornerRadiusTR = 50.dp,
                                    smoothnessAsPercentTL = 60,
                                    cornerRadiusTL = 0.dp,
                                    smoothnessAsPercentTR = 60,
                                    cornerRadiusBR = 50.dp,
                                    smoothnessAsPercentBL = 60,
                                    cornerRadiusBL = 0.dp,
                                    smoothnessAsPercentBR = 60
                                )
                            )
                    )
                }
                Icon(
                    vectorResource(Res.drawable.rounded_auto_awesome_motion_filled_24),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Text(
            text = stringResource(Res.string.presentation_batch_d_transition_overlap_explanation_format,
                TimeUnit.MILLISECONDS.toSeconds(durationMs.toLong()).toInt()
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun TransitionCurvesSection(
    settings: TransitionSettings,
    onCurveInSelected: (Curve) -> Unit,
    onCurveOutSelected: (Curve) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(vectorResource(Res.drawable.rounded_tune_24), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column {
                Text(stringResource(Res.string.presentation_batch_d_transition_curves_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(Res.string.presentation_batch_d_transition_curves_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            CurveSelectionColumn(
                modifier = Modifier.weight(1f),
                title = stringResource(Res.string.presentation_batch_d_transition_fade_out),
                selected = settings.curveOut,
                onCurveSelected = onCurveOutSelected,
                activeColor = MaterialTheme.colorScheme.tertiaryContainer,
                onActiveColor = MaterialTheme.colorScheme.onTertiaryContainer
            )
            CurveSelectionColumn(
                modifier = Modifier.weight(1f),
                title = stringResource(Res.string.presentation_batch_d_transition_fade_in),
                selected = settings.curveIn,
                onCurveSelected = onCurveInSelected,
                activeColor = MaterialTheme.colorScheme.secondaryContainer,
                onActiveColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun CurveSelectionColumn(
    modifier: Modifier,
    title: String,
    selected: Curve,
    onCurveSelected: (Curve) -> Unit,
    activeColor: Color,
    onActiveColor: Color
) {
    ElevatedCard(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 8.dp, bottom = 12.dp, top = 4.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Curve.entries.forEach { curve ->
                    val isSelected = selected == curve

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) activeColor else Color.Transparent)
                            .clickable { onCurveSelected(curve) }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = curve.name.lowercase().replaceFirstChar { it.titlecase() },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) onActiveColor else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (isSelected) {
                                Icon(
                                    vectorResource(Res.drawable.rounded_check_24),
                                    contentDescription = null,
                                    tint = onActiveColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}