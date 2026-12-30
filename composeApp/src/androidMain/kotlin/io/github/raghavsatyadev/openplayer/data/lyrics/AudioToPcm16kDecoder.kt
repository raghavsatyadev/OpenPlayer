package io.github.raghavsatyadev.openplayer.data.lyrics

import android.content.ContentResolver
import android.content.Context
import android.media.AudioFormat
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import androidx.core.net.toUri
import io.github.raghavsatyadev.appkit.tinyasr.TINY_ASR_SAMPLE_RATE
import io.github.raghavsatyadev.openplayer.data.model.Song
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.floor
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/** Why a song could not be turned into PCM. */
class AudioDecodeException(val reason: Reason, cause: Throwable? = null) : Exception(reason.name, cause) {
    enum class Reason { NOT_LOCAL, NO_AUDIO_TRACK, UNSUPPORTED_FORMAT }
}

/**
 * Decodes a local song with the platform codecs into mono float PCM at [TINY_ASR_SAMPLE_RATE],
 * streamed in chunks of up to one second so memory stays flat for long recordings.
 */
class AudioToPcm16kDecoder(private val context: Context) {

    /** Throws [AudioDecodeException] early for a song that has no readable file on this device. */
    fun checkReadable(song: Song) = openExtractor(song).release()

    /**
     * Calls [onChunk] with a buffer and the number of valid samples in it. The buffer is reused, so
     * the callback must copy what it keeps.
     */
    suspend fun decode(song: Song, onChunk: suspend (FloatArray, Int) -> Unit) {
        val extractor = openExtractor(song)
        var codec: MediaCodec? = null
        try {
            val track = (0 until extractor.trackCount).firstOrNull { index ->
                extractor.getTrackFormat(index).getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true
            } ?: throw AudioDecodeException(AudioDecodeException.Reason.NO_AUDIO_TRACK)
            val inputFormat = extractor.getTrackFormat(track)
            extractor.selectTrack(track)

            val decoder = try {
                MediaCodec.createDecoderByType(inputFormat.getString(MediaFormat.KEY_MIME)!!).also {
                    codec = it
                    it.configure(inputFormat, null, null, 0)
                    it.start()
                }
            } catch (e: Exception) {
                throw AudioDecodeException(AudioDecodeException.Reason.UNSUPPORTED_FORMAT, e)
            }
            pump(extractor, decoder, onChunk)
        } catch (e: MediaCodec.CodecException) {
            throw AudioDecodeException(AudioDecodeException.Reason.UNSUPPORTED_FORMAT, e)
        } finally {
            codec?.let {
                runCatching { it.stop() }
                it.release()
            }
            extractor.release()
        }
    }

    /** The file path first, then the content URI. Server songs have neither on this device. */
    private fun openExtractor(song: Song): MediaExtractor {
        var failure: Throwable? = null

        val file = File(song.path)
        if (file.isAbsolute && file.isFile && file.canRead()) {
            val extractor = MediaExtractor()
            try {
                extractor.setDataSource(file.absolutePath)
                return extractor
            } catch (e: Exception) {
                extractor.release()
                failure = e
            }
        }

        val uri = song.contentUriString.toUri()
        if (uri.scheme == ContentResolver.SCHEME_CONTENT || uri.scheme == ContentResolver.SCHEME_FILE) {
            val extractor = MediaExtractor()
            try {
                extractor.setDataSource(context, uri, null)
                return extractor
            } catch (e: Exception) {
                extractor.release()
                failure = e
            }
        }

        // A failure means the file is here but the platform cannot read it.
        val reason = if (failure == null) {
            AudioDecodeException.Reason.NOT_LOCAL
        } else {
            AudioDecodeException.Reason.UNSUPPORTED_FORMAT
        }
        throw AudioDecodeException(reason, failure)
    }

    private suspend fun pump(
        extractor: MediaExtractor,
        codec: MediaCodec,
        onChunk: suspend (FloatArray, Int) -> Unit,
    ) {
        val info = MediaCodec.BufferInfo()
        val chunker = PcmChunker(onChunk)
        var format: PcmFormat? = null
        var inputDone = false
        var outputDone = false
        var idleAfterInput = 0

        while (!outputDone) {
            currentCoroutineContext().ensureActive()

            if (!inputDone) {
                val inputIndex = codec.dequeueInputBuffer(TIMEOUT_US)
                if (inputIndex >= 0) {
                    val buffer = codec.getInputBuffer(inputIndex)!!
                    val size = extractor.readSampleData(buffer, 0)
                    if (size < 0) {
                        codec.queueInputBuffer(inputIndex, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                        inputDone = true
                    } else {
                        codec.queueInputBuffer(inputIndex, 0, size, extractor.sampleTime, 0)
                        extractor.advance()
                    }
                }
            }

            val outputIndex = codec.dequeueOutputBuffer(info, TIMEOUT_US)
            when {
                outputIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> format = PcmFormat.from(codec.outputFormat)
                outputIndex >= 0 -> {
                    idleAfterInput = 0
                    if (info.size > 0) {
                        val pcm = format ?: PcmFormat.from(codec.outputFormat).also { format = it }
                        val buffer = codec.getOutputBuffer(outputIndex)!!
                        buffer.position(info.offset)
                        buffer.limit(info.offset + info.size)
                        chunker.add(buffer.slice().order(ByteOrder.nativeOrder()), pcm)
                    }
                    codec.releaseOutputBuffer(outputIndex, false)
                    if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) outputDone = true
                }
                // Some decoders never flag the end; give up waiting after a few seconds.
                inputDone && ++idleAfterInput > MAX_IDLE_POLLS -> outputDone = true
            }
        }
        chunker.flush()
    }

    private data class PcmFormat(val sampleRate: Int, val channels: Int, val encoding: Int) {
        companion object {
            fun from(format: MediaFormat): PcmFormat {
                val encoding = if (format.containsKey(MediaFormat.KEY_PCM_ENCODING)) {
                    format.getInteger(MediaFormat.KEY_PCM_ENCODING)
                } else {
                    AudioFormat.ENCODING_PCM_16BIT
                }
                val sampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                val channels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                val supported = encoding == AudioFormat.ENCODING_PCM_16BIT ||
                    encoding == AudioFormat.ENCODING_PCM_FLOAT
                if (!supported || sampleRate <= 0 || channels <= 0) {
                    throw AudioDecodeException(AudioDecodeException.Reason.UNSUPPORTED_FORMAT)
                }
                return PcmFormat(sampleRate, channels, encoding)
            }
        }
    }

    /** Downmixes to mono, resamples linearly to 16 kHz and hands out one-second chunks. */
    private class PcmChunker(private val onChunk: suspend (FloatArray, Int) -> Unit) {
        private val chunk = FloatArray(TINY_ASR_SAMPLE_RATE)
        private var filled = 0

        // Carried across buffers so timestamps don't drift: the next output position in source
        // frames relative to the current buffer (-1 is the previous buffer's last frame).
        private var position = 0.0
        private var previous = 0f
        private var mono = FloatArray(0)

        suspend fun add(buffer: ByteBuffer, format: PcmFormat) {
            val isFloat = format.encoding == AudioFormat.ENCODING_PCM_FLOAT
            val frameBytes = format.channels * if (isFloat) Float.SIZE_BYTES else Short.SIZE_BYTES
            val frames = buffer.remaining() / frameBytes
            if (frames == 0) return
            if (mono.size < frames) mono = FloatArray(frames)
            for (frame in 0 until frames) {
                var sum = 0f
                repeat(format.channels) {
                    sum += if (isFloat) buffer.float else buffer.short / 32768f
                }
                mono[frame] = (sum / format.channels).coerceIn(-1f, 1f)
            }

            val step = format.sampleRate.toDouble() / TINY_ASR_SAMPLE_RATE
            while (position <= frames - 1) {
                val index = floor(position).toInt()
                val fraction = (position - index).toFloat()
                val from = if (index < 0) previous else mono[index]
                val value = if (fraction == 0f) from else from + (mono[index + 1] - from) * fraction
                chunk[filled++] = value
                if (filled == chunk.size) flush()
                position += step
            }
            position -= frames
            previous = mono[frames - 1]
        }

        suspend fun flush() {
            if (filled > 0) onChunk(chunk, filled)
            filled = 0
        }
    }

    private companion object {
        const val TIMEOUT_US = 10_000L
        const val MAX_IDLE_POLLS = 300
    }
}
