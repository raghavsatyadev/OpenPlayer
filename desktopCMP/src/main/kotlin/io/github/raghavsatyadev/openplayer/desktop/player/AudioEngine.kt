package io.github.raghavsatyadev.openplayer.desktop.player

import java.io.File
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioInputStream
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.FloatControl
import javax.sound.sampled.SourceDataLine
import kotlin.concurrent.thread
import kotlin.math.log10

/**
 * Streams one audio file at a time through JavaSound. MP3, Ogg Vorbis and FLAC decode through the
 * pure-Java service providers on the classpath (mp3spi, vorbisspi, jflac); WAV and AIFF need none.
 *
 * Each [play] starts a fresh decoder thread; seeking reopens the file and skips decoded audio.
 * [onFinished] and [onError] run on the decoder thread. [onFinished] gets the generation that
 * finished; pass it to [isCurrent] before acting, since the engine may have moved on since.
 */
internal class AudioEngine(
  private val onFinished: (generation: Int) -> Unit,
  private val onError: (generation: Int, message: String) -> Unit,
) {
  private val lock = Any()
  @Volatile private var generation = 0
  @Volatile private var line: SourceDataLine? = null
  @Volatile private var startOffsetMs = 0L
  @Volatile private var paused = false

  /** Linear volume from 0 to 1. */
  @Volatile
  var volume: Float = 0.8f
    set(value) {
      field = value.coerceIn(0f, 1f)
      synchronized(lock) { line?.let(::applyVolume) }
    }

  val positionMs: Long
    get() = startOffsetMs + (line?.microsecondPosition ?: 0L) / 1000L

  /** Plays [file] from [startMs]; with [startPaused] it loads and waits for [resume]. */
  fun play(file: File, startMs: Long = 0L, startPaused: Boolean = false) {
    val gen = synchronized(lock) {
      stopLocked()
      paused = startPaused
      startOffsetMs = startMs.coerceAtLeast(0L)
      generation
    }
    thread(name = "openplayer-audio", isDaemon = true) { decode(file, gen) }
  }

  fun pause() = synchronized(lock) {
    paused = true
    line?.stop()
  }

  fun resume() = synchronized(lock) {
    paused = false
    line?.start()
  }

  /** True while [gen] is still the playing generation, i.e. no newer [play] or [stop] happened. */
  fun isCurrent(gen: Int): Boolean = gen == generation

  fun stop() = synchronized(lock) { stopLocked() }

  private fun stopLocked() {
    generation++
    line?.let { runCatching { it.stop(); it.flush(); it.close() } }
    line = null
    startOffsetMs = 0L
  }

  private fun decode(file: File, gen: Int) {
    var encoded: AudioInputStream? = null
    var decoded: AudioInputStream? = null
    var output: SourceDataLine? = null
    try {
      encoded = AudioSystem.getAudioInputStream(file)
      decoded = toPcm(encoded)
      val format = decoded.format
      skipTo(decoded, format, startOffsetMs)
      if (gen != generation) return
      val opened = AudioSystem.getSourceDataLine(format).apply { open(format, bufferBytes(format)) }
      output = opened
      val shouldStart = synchronized(lock) {
        if (gen != generation) return
        applyVolume(opened)
        line = opened
        !paused
      }
      if (shouldStart) opened.start()
      val buffer = ByteArray(bufferBytes(format) / 2)
      while (gen == generation) {
        val read = decoded.read(buffer, 0, buffer.size)
        if (read < 0) break
        if (read > 0) opened.write(buffer, 0, read - read % format.frameSize.coerceAtLeast(1))
      }
      while (paused && gen == generation) Thread.sleep(25L)
      if (gen == generation) {
        opened.drain()
        if (gen == generation) onFinished(gen)
      }
    } catch (e: Exception) {
      if (gen == generation) onError(gen, "Can't play ${file.name}: ${e.message ?: e.javaClass.simpleName}")
    } finally {
      output?.let { runCatching { it.close() } }
      runCatching { decoded?.close() }
      runCatching { encoded?.close() }
      synchronized(lock) { if (line === output) line = null }
    }
  }

  /** Converts compressed or odd PCM formats to 16-bit signed PCM the sound card takes. */
  private fun toPcm(source: AudioInputStream): AudioInputStream {
    val base = source.format
    if (base.encoding == AudioFormat.Encoding.PCM_SIGNED && AudioSystem.isLineSupported(lineInfo(base))) {
      return source
    }
    val bits = listOf(16, base.sampleSizeInBits.takeIf { it > 0 } ?: 16).distinct()
    for (size in bits) {
      val target =
        AudioFormat(
          AudioFormat.Encoding.PCM_SIGNED,
          base.sampleRate,
          size,
          base.channels,
          base.channels * (size / 8),
          base.sampleRate,
          false,
        )
      if (AudioSystem.isConversionSupported(target, base)) {
        return AudioSystem.getAudioInputStream(target, source)
      }
    }
    error("unsupported audio format ${base.encoding}")
  }

  private fun skipTo(stream: AudioInputStream, format: AudioFormat, ms: Long) {
    if (ms <= 0L) return
    val frameSize = format.frameSize.coerceAtLeast(1)
    var remaining = (ms * format.frameRate / 1000f).toLong() * frameSize
    val scratch = ByteArray(64 * 1024)
    while (remaining > 0) {
      val skipped = stream.skip(remaining)
      if (skipped > 0) {
        remaining -= skipped
        continue
      }
      // Some decoders skip nothing; read through instead.
      val read = stream.read(scratch, 0, minOf(scratch.size.toLong(), remaining).toInt())
      if (read < 0) return
      remaining -= read
    }
  }

  private fun applyVolume(target: SourceDataLine) {
    if (!target.isControlSupported(FloatControl.Type.MASTER_GAIN)) return
    val gain = target.getControl(FloatControl.Type.MASTER_GAIN) as FloatControl
    val db = if (volume <= 0.001f) gain.minimum else (20f * log10(volume))
    gain.value = db.coerceIn(gain.minimum, gain.maximum)
  }

  private fun lineInfo(format: AudioFormat) =
    javax.sound.sampled.DataLine.Info(SourceDataLine::class.java, format)

  /** About a quarter of a second of audio. */
  private fun bufferBytes(format: AudioFormat): Int {
    val frameSize = format.frameSize.coerceAtLeast(1)
    val frames = (format.frameRate.takeIf { it > 0 } ?: 44_100f) / 4f
    return (frames.toInt() * frameSize).coerceAtLeast(4096)
  }
}
