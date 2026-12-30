package io.github.raghavsatyadev.openplayer.presentation.components.subcomps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.appkit.tinyasr.TinyAsrCatalog
import io.github.raghavsatyadev.appkit.tinyasr.TinyAsrLanguage
import io.github.raghavsatyadev.appkit.tinyasr.TinyAsrLanguagePack
import io.github.raghavsatyadev.openplayer.data.lyrics.OfflineLyricsTranscriber
import io.github.raghavsatyadev.openplayer.data.lyrics.OfflineTranscriptionUiState
import io.github.raghavsatyadev.openplayer.data.lyrics.TranscriptionPhase
import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.LyricsStateHolder
import io.github.raghavsatyadev.openplayer.resources.*
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.koinInject
import kotlin.math.roundToInt

@Composable
fun OfflineTranscribeDialog(
    song: Song,
    onDismiss: () -> Unit,
    transcriber: OfflineLyricsTranscriber = koinInject(),
    lyricsStateHolder: LyricsStateHolder = koinInject(),
) {
    val state by transcriber.state.collectAsStateWithLifecycle()
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    LaunchedEffect(song.id) {
        transcriber.clearFinished()
        transcriber.state.collect { current ->
            val phase = current.phase
            if (phase is TranscriptionPhase.Completed && phase.songId == song.id) {
                transcriber.clearFinished()
                currentOnDismiss()
            }
        }
    }

    // A running job is left only through Cancel, so a stray tap or back swipe can't hide it.
    Dialog(
        onDismissRequest = { if (!state.isBusy) onDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = !state.isBusy,
            dismissOnClickOutside = !state.isBusy,
        )
    ) {
        OfflineTranscribeContent(
            songTitle = song.title,
            songArtist = song.displayArtist,
            state = state,
            onSelectLanguage = transcriber::selectLanguage,
            onTranscribe = {
                transcriber.transcribeSong(song, lyricsStateHolder::saveTranscribedLyrics)
            },
            onCancel = transcriber::cancel,
            onDeletePack = transcriber::deletePack,
            onClose = onDismiss,
        )
    }
}

@Composable
private fun OfflineTranscribeContent(
    songTitle: String,
    songArtist: String,
    state: OfflineTranscriptionUiState,
    onSelectLanguage: (TinyAsrLanguage) -> Unit,
    onTranscribe: () -> Unit,
    onCancel: () -> Unit,
    onDeletePack: (TinyAsrLanguagePack) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.padding(24.dp).fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(Res.string.transcribe_offline),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = songTitle,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = songArtist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = stringResource(Res.string.transcribe_explanation),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (state.isBusy) {
                TranscriptionProgress(state.phase)
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    shape = CircleShape
                ) {
                    Text(stringResource(Res.string.cancel))
                }
            } else {
                IdleActions(state, onSelectLanguage, onTranscribe, onDeletePack, onClose)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TranscriptionProgress(phase: TranscriptionPhase) {
    val label: String
    val detail: String
    val progress: Float?
    when (phase) {
        is TranscriptionPhase.DownloadingModel -> {
            label = stringResource(Res.string.transcribe_downloading, phase.packName)
            detail = phase.detail
            progress = phase.progress
        }
        is TranscriptionPhase.DecodingAndTranscribing -> {
            label = stringResource(Res.string.transcribe_progress, phase.songTitle)
            detail = stringResource(Res.string.transcribe_percent, (phase.progress * 100).roundToInt())
            progress = phase.progress
        }
        else -> return
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
        if (progress == null) {
            LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
        } else {
            LinearWavyProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        }
        Text(
            text = detail,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun IdleActions(
    state: OfflineTranscriptionUiState,
    onSelectLanguage: (TinyAsrLanguage) -> Unit,
    onTranscribe: () -> Unit,
    onDeletePack: (TinyAsrLanguagePack) -> Unit,
    onClose: () -> Unit,
) {
    val pack = TinyAsrCatalog.findPackForLanguage(state.selectedLanguage.code)
    val installed = pack != null && pack.id in state.installedPackIds

    LanguagePicker(state, onSelectLanguage)

    (state.phase as? TranscriptionPhase.Error)?.let { error ->
        Text(
            text = error.message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
    }

    Button(
        onClick = onTranscribe,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        shape = CircleShape
    ) {
        Icon(vectorResource(Res.drawable.rounded_lyrics_24), contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            stringResource(
                if (installed) Res.string.transcribe_start else Res.string.transcribe_download_and_start
            )
        )
    }

    ManagePacks(state.installedPackIds, onDeletePack)

    TextButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(Res.string.transcribe_close))
    }
}

@Composable
private fun LanguagePicker(
    state: OfflineTranscriptionUiState,
    onSelectLanguage: (TinyAsrLanguage) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(Res.string.transcribe_language),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Box {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(state.selectedLanguage.name, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = packStatus(state.selectedLanguage, state.installedPackIds),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(vectorResource(Res.drawable.rounded_expand_more_24), contentDescription = null)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.heightIn(max = 360.dp)
            ) {
                TinyAsrCatalog.allLanguages.forEach { language ->
                    val installed =
                        TinyAsrCatalog.findPackForLanguage(language.code)?.id in state.installedPackIds
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(language.name)
                                Text(
                                    text = packStatus(language, state.installedPackIds),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        trailingIcon = if (installed) {
                            {
                                Icon(vectorResource(Res.drawable.rounded_check_24), contentDescription = null)
                            }
                        } else {
                            null
                        },
                        onClick = {
                            expanded = false
                            onSelectLanguage(language)
                        }
                    )
                }
            }
        }
    }
}

/** "Installed", or about how much the language still has to download. */
@Composable
private fun packStatus(language: TinyAsrLanguage, installedPackIds: Set<String>): String {
    val pack = TinyAsrCatalog.findPackForLanguage(language.code) ?: return ""
    if (pack.id in installedPackIds) return stringResource(Res.string.transcribe_pack_installed)
    // The first pack also brings the small models every pack shares.
    val shared = if (installedPackIds.isEmpty()) {
        TinyAsrCatalog.voiceActivity.downloadBytes + TinyAsrCatalog.paragraphs.downloadBytes
    } else {
        0L
    }
    val megabytes = ((pack.file.downloadBytes + shared) / 1_000_000f).roundToInt()
    return stringResource(Res.string.transcribe_pack_size, megabytes)
}

@Composable
private fun ManagePacks(installedPackIds: Set<String>, onDeletePack: (TinyAsrLanguagePack) -> Unit) {
    val installed = TinyAsrCatalog.packs.filter { it.id in installedPackIds }
    if (installed.isEmpty()) return
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        TextButton(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(Res.string.transcribe_manage_packs))
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                vectorResource(
                    if (expanded) Res.drawable.rounded_expand_less_24 else Res.drawable.rounded_expand_more_24
                ),
                contentDescription = null
            )
        }
        if (expanded) {
            installed.forEach { pack ->
                val names = pack.languages.joinToString { it.name }
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = names,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { onDeletePack(pack) }) {
                        Icon(
                            vectorResource(Res.drawable.rounded_delete_24),
                            contentDescription = stringResource(Res.string.transcribe_delete_pack, names)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewTranscribeContent(darkTheme: Boolean, state: OfflineTranscriptionUiState) {
    OpenPlayerPreview(darkTheme = darkTheme) {
        OfflineTranscribeContent(
            songTitle = "Paper Lanterns",
            songArtist = "The Night Ferries",
            state = state,
            onSelectLanguage = {},
            onTranscribe = {},
            onCancel = {},
            onDeletePack = {},
            onClose = {},
        )
    }
}

@Preview
@Composable
private fun OfflineTranscribeIdleLightPreview() {
    PreviewTranscribeContent(darkTheme = false, state = OfflineTranscriptionUiState())
}

@Preview
@Composable
private fun OfflineTranscribeDownloadingDarkPreview() {
    PreviewTranscribeContent(
        darkTheme = true,
        state = OfflineTranscriptionUiState(
            phase = TranscriptionPhase.DownloadingModel("English, Spanish", 0.4f, "14 of 35 MB")
        )
    )
}

@Preview
@Composable
private fun OfflineTranscribeRunningLightPreview() {
    PreviewTranscribeContent(
        darkTheme = false,
        state = OfflineTranscriptionUiState(
            installedPackIds = setOf("en-es-it-pt"),
            phase = TranscriptionPhase.DecodingAndTranscribing("Paper Lanterns", 0.62f)
        )
    )
}

@Preview
@Composable
private fun OfflineTranscribeErrorDarkPreview() {
    PreviewTranscribeContent(
        darkTheme = true,
        state = OfflineTranscriptionUiState(
            installedPackIds = setOf("en-es-it-pt"),
            phase = TranscriptionPhase.Error("No words were recognised. Check the song language.")
        )
    )
}
