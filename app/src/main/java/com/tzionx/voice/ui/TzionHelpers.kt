package com.tzionx.voice.ui

import android.content.Context
import android.net.Uri
import android.os.Environment
import android.os.StatFs
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.jemcik.jemrec.answering.Greeting
import com.jemcik.jemrec.recordings.Recording
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.roundToInt

/** Offline helpers for size metrics, export, licenses, and on-device default greeting synthesis. */
object TzionHelpers {

    fun parseSizeBytes(sizeLabel: String): Long = TzionFormatters.parseSizeBytes(sizeLabel)

    fun totalStorageBytes(recordings: List<Recording>, trashed: List<Recording>): Long =
        recordings.sumOf { parseSizeBytes(it.sizeLabel) } +
            trashed.sumOf { parseSizeBytes(it.sizeLabel) }

    fun formatBytes(bytes: Long): String = TzionFormatters.formatBytes(bytes)

    fun formatSeconds(s: Int): String = TzionFormatters.formatSeconds(s)

    fun availableDeviceStorageBytes(context: Context): Long = runCatching {
        val dir = Environment.getExternalStorageDirectory() ?: context.filesDir
        val stat = StatFs(dir.path)
        stat.availableBlocksLong * stat.blockSizeLong
    }.getOrDefault(0L)

    fun readAssetText(context: Context, assetPath: String): String = runCatching {
        context.assets.open(assetPath).bufferedReader().use { it.readText() }
    }.getOrElse { "Could not read $assetPath" }

    suspend fun exportRecordingToUri(
        context: Context,
        recording: Recording,
        destination: Uri,
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val input = context.contentResolver.openInputStream(recording.uri) ?: return@runCatching false
            val output = context.contentResolver.openOutputStream(destination, "w") ?: run {
                input.close()
                return@runCatching false
            }
            input.use { src ->
                output.use { dst ->
                    src.copyTo(dst)
                    dst.flush()
                }
            }
            true
        }.getOrDefault(false)
    }

    sealed interface DefaultGreetingResult {
        data class Saved(val seconds: Double) : DefaultGreetingResult
        data class Failed(val reason: String) : DefaultGreetingResult
    }

    /**
     * Generates the canonical default greeting using Android's offline on-device
     * TextToSpeech synthesizer (when a local voice pack is available), converts the
     * resulting WAV into 48 kHz mono 16-bit PCM, normalizes it via Greeting.process,
     * and saves it into JemRec's active greeting.pcm slot.
     */
    suspend fun generateOfflineDefaultGreeting(context: Context): DefaultGreetingResult {
        val wavFile = File(context.cacheDir, "tzion_default_greeting.wav")
        wavFile.delete()
        val synthesized = synthesizeOfflineWav(context.applicationContext, DEFAULT_GREETING_SCRIPT, wavFile)
        if (!synthesized) {
            wavFile.delete()
            return DefaultGreetingResult.Failed(
                "No offline speech voice engine is active on this device. Record your greeting manually below.",
            )
        }
        return withContext(Dispatchers.IO) {
            try {
                val wavBytes = wavFile.readBytes()
                val raw48k = decodeWavTo48kMonoPcm(wavBytes)
                    ?: return@withContext DefaultGreetingResult.Failed("Synthesized audio format is unsupported on this device.")
                when (val processed = Greeting.process(raw48k)) {
                    is Greeting.Take.Usable -> {
                        Greeting.save(context, processed.pcm)
                        DefaultGreetingResult.Saved(processed.seconds)
                    }
                    else -> DefaultGreetingResult.Failed("Default greeting synthesis produced insufficient audio.")
                }
            } catch (t: Throwable) {
                DefaultGreetingResult.Failed(t.message ?: "Failed to save default greeting.")
            } finally {
                wavFile.delete()
            }
        }
    }

    private suspend fun synthesizeOfflineWav(
        appContext: Context,
        text: String,
        target: File,
    ): Boolean = suspendCancellableCoroutine { cont ->
        var ttsRef: TextToSpeech? = null
        val finished = java.util.concurrent.atomic.AtomicBoolean(false)
        fun complete(result: Boolean) {
            if (finished.compareAndSet(false, true)) {
                runCatching { ttsRef?.shutdown() }
                if (cont.isActive) cont.resume(result)
            }
        }
        val listener = TextToSpeech.OnInitListener { status ->
            val engine = ttsRef
            if (status != TextToSpeech.SUCCESS || engine == null) {
                complete(false)
                return@OnInitListener
            }
            val langResult = engine.setLanguage(Locale.US)
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.language = Locale.getDefault()
            }
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = Unit
                override fun onDone(utteranceId: String?) = complete(target.isFile && target.length() > 44L)
                @Deprecated("Deprecated in Android API")
                override fun onError(utteranceId: String?) = complete(false)
                override fun onError(utteranceId: String?, errorCode: Int) = complete(false)
            })
            val bundle = android.os.Bundle().apply {
                putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "tzion_default_greeting")
            }
            val queued = engine.synthesizeToFile(text, bundle, target, "tzion_default_greeting")
            if (queued != TextToSpeech.SUCCESS) complete(false)
        }
        ttsRef = TextToSpeech(appContext, listener)
        cont.invokeOnCancellation {
            finished.set(true)
            runCatching { ttsRef.stop(); ttsRef.shutdown() }
        }
    }

    private fun decodeWavTo48kMonoPcm(wav: ByteArray): ByteArray? {
        if (wav.size < 44) return null
        val header = String(wav, 0, 4, Charsets.US_ASCII)
        val wave = String(wav, 8, 4, Charsets.US_ASCII)
        if (header != "RIFF" || wave != "WAVE") return null
        val buf = ByteBuffer.wrap(wav).order(ByteOrder.LITTLE_ENDIAN)
        var pos = 12
        var channels = 1
        var sampleRate = 0
        var bitsPerSample = 16
        var pcmOffset = -1
        var pcmLength = 0
        while (pos + 8 <= wav.size) {
            val id = String(wav, pos, 4, Charsets.US_ASCII)
            val chunkSize = buf.getInt(pos + 4)
            val dataStart = pos + 8
            if (chunkSize < 0 || dataStart + chunkSize > wav.size) break
            when (id) {
                "fmt " -> if (chunkSize >= 16) {
                    val audioFormat = buf.getShort(dataStart).toInt() and 0xFFFF
                    if (audioFormat != 1) return null
                    channels = buf.getShort(dataStart + 2).toInt() and 0xFFFF
                    sampleRate = buf.getInt(dataStart + 4)
                    bitsPerSample = buf.getShort(dataStart + 14).toInt() and 0xFFFF
                }
                "data" -> {
                    pcmOffset = dataStart
                    pcmLength = chunkSize
                    break
                }
            }
            pos = dataStart + chunkSize + (chunkSize and 1)
        }
        if (pcmOffset < 0 || sampleRate <= 0 || bitsPerSample != 16 || channels <= 0) return null
        val frameCount = pcmLength / (2 * channels)
        if (frameCount <= 0) return null
        val monoIn = ShortArray(frameCount)
        for (i in 0 until frameCount) {
            var sum = 0
            for (c in 0 until channels) {
                sum += buf.getShort(pcmOffset + (i * channels + c) * 2).toInt()
            }
            monoIn[i] = (sum / channels).toShort()
        }
        val outCount = ((frameCount.toLong() * Greeting.RATE) / sampleRate).toInt().coerceAtLeast(1)
        val outBytes = ByteArray(outCount * 2)
        val outBuf = ByteBuffer.wrap(outBytes).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until outCount) {
            val srcPos = i.toDouble() * sampleRate / Greeting.RATE
            val idx = srcPos.toInt().coerceIn(0, frameCount - 1)
            val nextIdx = (idx + 1).coerceAtMost(frameCount - 1)
            val frac = srcPos - idx
            val sample = (monoIn[idx] * (1.0 - frac) + monoIn[nextIdx] * frac).roundToInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            outBuf.putShort(i * 2, sample.toShort())
        }
        return outBytes
    }
}
