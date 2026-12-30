package io.github.raghavsatyadev.openplayer.data.lyrics

import android.content.Context
import co.touchlab.kermit.Logger
import io.github.raghavsatyadev.appkit.tinyasr.AndroidTinyAsrModelStore
import io.github.raghavsatyadev.appkit.tinyasr.LrcFormatter
import io.github.raghavsatyadev.appkit.tinyasr.ModelDownloadState
import io.github.raghavsatyadev.appkit.tinyasr.TimedWord
import io.github.raghavsatyadev.appkit.tinyasr.TinyAsrCatalog
import io.github.raghavsatyadev.appkit.tinyasr.TinyAsrFileTranscriber
import io.github.raghavsatyadev.appkit.tinyasr.TinyAsrLanguage
import io.github.raghavsatyadev.appkit.tinyasr.TinyAsrLanguagePack
import io.github.raghavsatyadev.appkit.tinyasr.TinyAsrModel
import io.github.raghavsatyadev.appkit.tinyasr.TinyAsrModelStore
import io.github.raghavsatyadev.appkit.tinyasr.TinyAsrPlatform
import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.resources.*
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface TranscriptionPhase {
    data object Idle : TranscriptionPhase

    /** [progress] is null while the size is unknown or the model is being unpacked. */
    data class DownloadingModel(
        val packName: String,
        val progress: Float?,
        val detail: String,
    ) : TranscriptionPhase

    data class DecodingAndTranscribing(val songTitle: String, val progress: Float) : TranscriptionPhase

    data class Completed(val songId: String) : TranscriptionPhase

    data class Error(val message: String) : TranscriptionPhase
}

data class OfflineTranscriptionUiState(
    val selectedLanguage: TinyAsrLanguage = TinyAsrCatalog.allLanguages.first { it.code == "en" },
    val installedPackIds: Set<String> = emptySet(),
    val phase: TranscriptionPhase = TranscriptionPhase.Idle,
) {
    val isBusy: Boolean
        get() = phase is TranscriptionPhase.DownloadingModel ||
            phase is TranscriptionPhase.DecodingAndTranscribing
}

/**
 * Turns a local song into synced LRC lyrics on the device with TinyASR. One job runs at a time, in
 * its own scope, so it outlives the screen that started it. Call from the main thread.
 */
class OfflineLyricsTranscriber(context: Context) {
    private val store: TinyAsrModelStore = AndroidTinyAsrModelStore(context)
    private val decoder = AudioToPcm16kDecoder(context)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var job: Job? = null

    private val _state = MutableStateFlow(OfflineTranscriptionUiState())
    val state: StateFlow<OfflineTranscriptionUiState> = _state.asStateFlow()

    private val isRunning: Boolean
        get() = job?.isCompleted == false

    init {
        scope.launch(Dispatchers.IO) { refreshInstalled() }
    }

    fun selectLanguage(language: TinyAsrLanguage) {
        if (isRunning) return
        _state.update { it.copy(selectedLanguage = language, phase = TranscriptionPhase.Idle) }
    }

    /** Forgets a finished or failed run, so the next one starts clean. */
    fun clearFinished() {
        if (!isRunning) setPhase(TranscriptionPhase.Idle)
    }

    fun transcribeSong(song: Song, onSyncedLrcReady: suspend (Song, String) -> Unit) {
        if (isRunning) return
        val language = _state.value.selectedLanguage
        setPhase(TranscriptionPhase.DecodingAndTranscribing(song.title, 0f))
        start {
            try {
                val lrc = transcribe(song, language)
                currentCoroutineContext().ensureActive()
                if (lrc.isBlank()) {
                    setPhase(TranscriptionPhase.Error(getString(Res.string.transcribe_error_no_speech)))
                } else {
                    withContext(NonCancellable) { onSyncedLrcReady(song, lrc) }
                    setPhase(TranscriptionPhase.Completed(song.id))
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (e: Exception) {
                Logger.withTag(TAG).w(e) { "Offline transcription failed" }
                currentCoroutineContext().ensureActive()
                setPhase(TranscriptionPhase.Error(errorMessage(e)))
            }
        }
    }

    /** Stops the running download or transcription; the state turns idle once it has stopped. */
    fun cancel() {
        job?.cancel()
    }

    fun deletePack(pack: TinyAsrLanguagePack) {
        if (isRunning) return
        start {
            runCatching { store.deletePack(pack) }
                .onFailure { Logger.withTag(TAG).w(it) { "Could not delete ${pack.id}" } }
            refreshInstalled()
        }
    }

    private fun start(block: suspend () -> Unit) {
        val next = scope.launch(start = CoroutineStart.LAZY) { block() }
        next.invokeOnCompletion { cause ->
            if (cause is CancellationException) {
                setPhase(TranscriptionPhase.Idle)
                scope.launch(Dispatchers.IO) { refreshInstalled() }
            }
        }
        job = next
        next.start()
    }

    private suspend fun transcribe(song: Song, language: TinyAsrLanguage): String {
        if (!TinyAsrPlatform.isSupported) fail(getString(Res.string.transcribe_error_unsupported_device))
        // Fail before any download: lyrics need a numeric song id, and server songs have no file.
        if (song.id.toLongOrNull() == null) throw AudioDecodeException(AudioDecodeException.Reason.NOT_LOCAL)
        withContext(Dispatchers.IO) { decoder.checkReadable(song) }
        val pack = TinyAsrCatalog.findPackForLanguage(language.code)
            ?: fail(getString(Res.string.transcribe_error_failed, language.name))

        if (!store.isInstalled(pack)) download(pack)
        setPhase(TranscriptionPhase.DecodingAndTranscribing(song.title, 0f))

        var model: TinyAsrModel? = null
        var transcriber: TinyAsrFileTranscriber? = null
        try {
            // Not cancellable, or a model loaded during a cancel would never be closed.
            withContext(NonCancellable) { model = store.loadModel(pack, paragraphs = false) }
            currentCoroutineContext().ensureActive()
            val active = model!!.openFileTranscriber(lang = language.code).also { transcriber = it }

            val words = mutableListOf<TimedWord>()
            val durationSec = song.duration / 1000f
            suspend fun drain() {
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val next = active.nextWords()
                    if (durationSec > 0f) {
                        val progress = (active.positionSec / durationSec).coerceIn(0f, 1f)
                        setPhase(TranscriptionPhase.DecodingAndTranscribing(song.title, progress))
                    }
                    words += next ?: break
                }
            }

            decoder.decode(song) { pcm, count ->
                active.push(pcm, count)
                drain()
            }
            active.finish()
            drain()
            return LrcFormatter.formatWordsToLrc(words)
        } finally {
            transcriber?.close()
            model?.close()
        }
    }

    private suspend fun download(pack: TinyAsrLanguagePack) {
        val name = pack.languages.joinToString { it.name }
        setPhase(TranscriptionPhase.DownloadingModel(name, null, getString(Res.string.transcribe_preparing)))
        store.downloadPack(pack).collect { update ->
            currentCoroutineContext().ensureActive()
            when (update) {
                is ModelDownloadState.Downloading -> {
                    val total = update.totalBytes.takeIf { it > 0 }
                    setPhase(
                        TranscriptionPhase.DownloadingModel(
                            packName = name,
                            progress = total?.let { (update.bytesRead.toFloat() / it).coerceIn(0f, 1f) },
                            detail = getString(
                                Res.string.transcribe_download_detail,
                                megabytes(update.bytesRead),
                                megabytes(update.totalBytes),
                            ),
                        )
                    )
                }
                is ModelDownloadState.Extracting -> setPhase(
                    TranscriptionPhase.DownloadingModel(name, null, getString(Res.string.transcribe_unpacking))
                )
                is ModelDownloadState.Error ->
                    fail(getString(Res.string.transcribe_error_download, update.message))
                ModelDownloadState.Idle, ModelDownloadState.Ready -> Unit
            }
        }
        refreshInstalled()
    }

    private suspend fun errorMessage(error: Exception): String = when (error) {
        is TranscriptionFailure -> error.message.orEmpty()
        is AudioDecodeException -> getString(
            when (error.reason) {
                AudioDecodeException.Reason.NOT_LOCAL -> Res.string.transcribe_error_not_local
                AudioDecodeException.Reason.NO_AUDIO_TRACK -> Res.string.transcribe_error_no_audio
                AudioDecodeException.Reason.UNSUPPORTED_FORMAT -> Res.string.transcribe_error_unsupported_format
            }
        )
        else -> getString(Res.string.transcribe_error_failed, error.message ?: error.javaClass.simpleName)
    }

    private fun refreshInstalled() {
        val ids = store.installedPacks().map { it.id }.toSet()
        _state.update { it.copy(installedPackIds = ids) }
    }

    private fun setPhase(phase: TranscriptionPhase) {
        _state.update { it.copy(phase = phase) }
    }

    private fun megabytes(bytes: Long): Int = (bytes / 1_000_000L).toInt()

    /** A failure whose message is already fit to show. */
    private class TranscriptionFailure(message: String) : Exception(message)

    private fun fail(message: String): Nothing = throw TranscriptionFailure(message)

    private companion object {
        const val TAG = "OfflineTranscriber"
    }
}
