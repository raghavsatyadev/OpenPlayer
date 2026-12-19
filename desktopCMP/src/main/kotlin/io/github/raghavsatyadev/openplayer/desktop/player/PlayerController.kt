package io.github.raghavsatyadev.openplayer.desktop.player

import androidx.compose.runtime.Immutable
import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.desktop.library.isPlayableInApp
import java.awt.Desktop
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class RepeatMode { Off, All, One }

@Immutable
data class PlayerUiState(
  val queue: List<Song> = emptyList(),
  val index: Int = -1,
  val isPlaying: Boolean = false,
  val positionMs: Long = 0L,
  val shuffle: Boolean = false,
  val repeat: RepeatMode = RepeatMode.Off,
  val volume: Float = 0.8f,
  val message: String? = null,
) {
  val current: Song? get() = queue.getOrNull(index)
  val durationMs: Long get() = current?.duration ?: 0L
}

/**
 * The desktop play queue: order, shuffle, repeat and the [AudioEngine] behind it. State changes
 * happen on [scope]'s thread (the UI thread); engine callbacks hop back onto it.
 */
internal class PlayerController(private val scope: CoroutineScope, initialVolume: Float) {
  private val _state = MutableStateFlow(PlayerUiState(volume = initialVolume))
  val state: StateFlow<PlayerUiState> = _state.asStateFlow()

  private var ticker: Job? = null

  /** True when the engine has no track to resume (never loaded, ended, stopped or failed). */
  private var engineIdle = true

  /** Unshuffled order, so turning shuffle off restores it. */
  private var originalQueue: List<Song> = emptyList()

  private val engine: AudioEngine =
    AudioEngine(
        // Ignore a finish or error from a track the user has already moved away from.
        onFinished = { gen -> scope.launch { if (engine.isCurrent(gen)) onTrackFinished() } },
        onError = { gen, msg ->
          scope.launch {
            if (engine.isCurrent(gen)) {
              engineIdle = true
              _state.update { it.copy(isPlaying = false, message = msg) }
            }
          }
        },
      )
      .apply { volume = initialVolume }

  /** Replaces the queue with [songs] and plays [startIndex]. */
  fun playList(songs: List<Song>, startIndex: Int) {
    val playable = songs.filter { it.isPlayableInApp }
    val start = songs.getOrNull(startIndex) ?: return
    if (!start.isPlayableInApp) {
      openExternally(start)
      return
    }
    originalQueue = playable
    val queue = if (_state.value.shuffle) listOf(start) + (playable - start).shuffled() else playable
    _state.update { it.copy(queue = queue, index = queue.indexOf(start), message = null) }
    startCurrent()
  }

  fun playQueueIndex(index: Int) {
    if (index !in _state.value.queue.indices) return
    _state.update { it.copy(index = index) }
    startCurrent()
  }

  fun togglePlay() {
    val s = _state.value
    when {
      s.current == null -> return
      s.isPlaying -> {
        engine.pause()
        _state.update { it.copy(isPlaying = false, positionMs = engine.positionMs) }
        ticker?.cancel()
      }
      // Nothing loaded (queue ended or decode error): reload the track instead of resuming silence.
      engineIdle -> startCurrent()
      else -> {
        engine.resume()
        _state.update { it.copy(isPlaying = true) }
        startTicker()
      }
    }
  }

  fun next() = advance(+1, userInitiated = true)

  fun previous() {
    if (engine.positionMs > RESTART_THRESHOLD_MS) seekTo(0L) else advance(-1, userInitiated = true)
  }

  fun seekTo(positionMs: Long) {
    val song = _state.value.current ?: return
    val target = positionMs.coerceIn(0L, song.duration.takeIf { it > 0 } ?: Long.MAX_VALUE)
    engine.play(File(song.path), target, startPaused = !_state.value.isPlaying)
    engineIdle = false
    _state.update { it.copy(positionMs = target) }
  }

  fun setVolume(volume: Float) {
    engine.volume = volume
    _state.update { it.copy(volume = volume.coerceIn(0f, 1f)) }
  }

  fun toggleShuffle() {
    val s = _state.value
    val current = s.current
    val shuffle = !s.shuffle
    val queue =
      when {
        current == null -> s.queue
        shuffle -> listOf(current) + (s.queue - current).shuffled()
        else -> originalQueue.ifEmpty { s.queue }
      }
    _state.update { it.copy(shuffle = shuffle, queue = queue, index = current?.let(queue::indexOf) ?: -1) }
  }

  fun cycleRepeat() =
    _state.update { it.copy(repeat = RepeatMode.entries[(it.repeat.ordinal + 1) % RepeatMode.entries.size]) }

  fun removeFromQueue(index: Int) {
    val s = _state.value
    if (index !in s.queue.indices) return
    val removed = s.queue[index]
    originalQueue = originalQueue - removed
    val queue = s.queue.toMutableList().apply { removeAt(index) }
    when {
      index < s.index -> _state.update { it.copy(queue = queue, index = s.index - 1) }
      index > s.index -> _state.update { it.copy(queue = queue) }
      else -> {
        // Removing the playing track moves on to what follows it; past the end, stop (or wrap under repeat-all).
        val pastEnd = index >= queue.size
        val wraps = pastEnd && s.repeat == RepeatMode.All
        _state.update { it.copy(queue = queue, index = if (wraps) 0 else s.index.coerceAtMost(queue.lastIndex)) }
        when {
          queue.isEmpty() || (pastEnd && !wraps) -> stop()
          s.isPlaying -> startCurrent()
          else -> seekTo(0L)
        }
      }
    }
  }

  fun clearQueue() {
    stop()
    originalQueue = emptyList()
    _state.update { it.copy(queue = emptyList(), index = -1) }
  }

  fun dismissMessage() = _state.update { it.copy(message = null) }

  /** Opens [song] in the system's default app: videos and audio formats JavaSound can't decode. */
  fun openExternally(song: Song) {
    scope.launch(Dispatchers.IO) {
      val file = File(song.path)
      if (!file.exists()) {
        _state.update { it.copy(message = "File not found: ${file.name}") }
        return@launch
      }
      val opened =
        runCatching {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
              Desktop.getDesktop().open(file)
              true
            } else {
              false
            }
          }
          .getOrDefault(false)
      if (!opened) _state.update { it.copy(message = "No app on this computer opens ${file.name}") }
    }
  }

  fun release() {
    ticker?.cancel()
    engine.stop()
  }

  private fun stop() {
    engine.stop()
    engineIdle = true
    ticker?.cancel()
    _state.update { it.copy(isPlaying = false, positionMs = 0L) }
  }

  private fun startCurrent() {
    val song = _state.value.current ?: return stop()
    engine.play(File(song.path))
    engineIdle = false
    _state.update { it.copy(isPlaying = true, positionMs = 0L, message = null) }
    startTicker()
  }

  private fun onTrackFinished() {
    if (_state.value.repeat == RepeatMode.One) startCurrent() else advance(+1, userInitiated = false)
  }

  private fun advance(step: Int, userInitiated: Boolean) {
    val s = _state.value
    if (s.queue.isEmpty()) return
    var next = s.index + step
    if (next !in s.queue.indices) {
      if (s.repeat == RepeatMode.Off && !userInitiated) {
        stop()
        _state.update { it.copy(index = 0) }
        return
      }
      next = (next + s.queue.size) % s.queue.size
    }
    _state.update { it.copy(index = next) }
    startCurrent()
  }

  private fun startTicker() {
    ticker?.cancel()
    ticker =
      scope.launch {
        while (isActive) {
          _state.update { it.copy(positionMs = engine.positionMs) }
          delay(TICK_MS)
        }
      }
  }

  private companion object {
    const val TICK_MS = 250L
    const val RESTART_THRESHOLD_MS = 3_000L
  }
}
