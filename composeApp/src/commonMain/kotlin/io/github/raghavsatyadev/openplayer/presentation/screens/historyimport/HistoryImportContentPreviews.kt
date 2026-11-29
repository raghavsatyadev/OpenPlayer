package io.github.raghavsatyadev.openplayer.presentation.screens.historyimport

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.data.history.importer.HistoryImportState
import io.github.raghavsatyadev.openplayer.data.history.importer.HistorySource
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures

@Preview
@Composable
private fun HistoryImportIdleLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        HistoryImportContent(
            state = HistoryImportState.Idle,
            onPick = {},
            onFinish = {},
        )
    }
}

@Preview
@Composable
private fun HistoryImportWorkingPreview() {
    OpenPlayerPreview(darkTheme = true) {
        HistoryImportContent(
            state = HistoryImportState.Working(
                source = HistorySource.SPOTIFY,
                phase = HistoryImportState.Phase.MATCHING,
                parsed = 1_248,
            ),
            onPick = {},
            onFinish = {},
        )
    }
}

@Preview
@Composable
private fun HistoryImportDonePreview() {
    OpenPlayerPreview(darkTheme = false) {
        HistoryImportContent(
            state = PreviewFixtures.sampleHistoryImportDone,
            onPick = {},
            onFinish = {},
        )
    }
}
