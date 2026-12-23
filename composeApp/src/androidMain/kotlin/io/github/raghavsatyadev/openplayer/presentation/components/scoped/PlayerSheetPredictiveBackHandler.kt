package io.github.raghavsatyadev.openplayer.presentation.components.scoped

import io.github.raghavsatyadev.openplayer.presentation.utils.AppBackHandler
import io.github.raghavsatyadev.openplayer.presentation.utils.AppPredictiveBackHandler
import io.github.raghavsatyadev.openplayer.presentation.utils.isPredictiveBackProgressSupported
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.util.lerp
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.PlayerSheetState
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.PlayerViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

@Composable
internal fun PlayerSheetPredictiveBackHandler(
    enabled: Boolean,
    playerViewModel: PlayerViewModel,
    sheetCollapsedTargetY: Float,
    sheetExpandedTargetY: Float,
    sheetMotionController: SheetMotionController,
    animationDurationMs: Int,
    onSwipeEdgeChanged: (Int?) -> Unit,
    registrationKey: Any?
) {
    val scope = rememberCoroutineScope()
    val resetJobHolder = remember { arrayOfNulls<Job>(1) }
    key(registrationKey) {
        if (isPredictiveBackProgressSupported) {
            AppPredictiveBackHandler(enabled = enabled) { progressFlow ->
                resetJobHolder[0]?.cancel()
                resetJobHolder[0] = null
                try {
                    progressFlow.collect { backEvent ->
                        onSwipeEdgeChanged(backEvent.swipeEdge)
                        playerViewModel.updatePredictiveBackCollapseFraction(backEvent.progress)
                    }
                    resetJobHolder[0]?.cancel()
                    resetJobHolder[0] = null
                    scope.launch {
                        val progressAtRelease = playerViewModel.predictiveBackCollapseFraction.value
                        val currentVisualY = lerp(sheetExpandedTargetY, sheetCollapsedTargetY, progressAtRelease)
                        val currentVisualExpansionFraction = (1f - progressAtRelease).coerceIn(0f, 1f)
                        sheetMotionController.snapTo(
                            translationYValue = currentVisualY,
                            expansionFractionValue = currentVisualExpansionFraction
                        )
                        playerViewModel.updatePredictiveBackCollapseFraction(1f)
                        playerViewModel.collapsePlayerSheet()
                        playerViewModel.updatePredictiveBackCollapseFraction(0f)
                        onSwipeEdgeChanged(null)
                    }
                } catch (_: CancellationException) {
                    resetJobHolder[0]?.cancel()
                    resetJobHolder[0] = scope.launch {
                        Animatable(playerViewModel.predictiveBackCollapseFraction.value).animateTo(
                            targetValue = 0f,
                            animationSpec = tween(animationDurationMs)
                        ) {
                            playerViewModel.updatePredictiveBackCollapseFraction(this.value)
                        }

                        if (playerViewModel.sheetState.value == PlayerSheetState.EXPANDED) {
                            playerViewModel.expandPlayerSheet()
                        } else {
                            playerViewModel.collapsePlayerSheet()
                        }

                        onSwipeEdgeChanged(null)
                    }
                }
            }
        } else {
            AppBackHandler(enabled = enabled) {
                playerViewModel.collapsePlayerSheet()
            }
        }
    }
}
