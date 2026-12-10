package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.MusicGenre
import com.example.model.SfxPack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SoundEvent(val persianLabel: String) {
    CLICK("کلیک دکمه"),
    START("شروع یا ثبت هدف"),
    MILESTONE_DONE("تیک زیرمرحله"),
    GOAL_COMPLETE("تکمیل هدف"),
    LEVEL_UP("ارتقای سطح"),
    COIN("دریافت سکه یا جایزه")
}

object SoundEffectsEngine {
    private const val SAMPLE_RATE = 22050
    private var musicJob: Job? = null
    private var lastSliderPreviewMillis = 0L

    fun playEvent(
        event: SoundEvent,
        enabled: Boolean,
        volume: Float,
        pack: SfxPack
    ) {
        if (!enabled || volume <= 0.01f) return
        val freqs = when (event) {
            SoundEvent.CLICK -> floatArrayOf(pack.baseHz.toFloat())
            SoundEvent.START -> floatArrayOf(pack.baseHz * 0.85f, pack.baseHz * 1.25f)
            SoundEvent.MILESTONE_DONE -> floatArrayOf(pack.baseHz.toFloat(), pack.baseHz * 1.5f)
            SoundEvent.GOAL_COMPLETE -> floatArrayOf(pack.baseHz.toFloat(), pack.baseHz * 1.25f, pack.baseHz * 1.5f, pack.baseHz * 2.0f)
            SoundEvent.LEVEL_UP -> floatArrayOf(523f, 659f, 784f, 1046f)
            SoundEvent.COIN -> floatArrayOf(988f, 1319f)
        }
        val noteDurationMs = when (event) {
            SoundEvent.CLICK -> 42
            SoundEvent.COIN -> 65
            else -> 85
        }
        CoroutineScope(Dispatchers.Default).launch {
            playToneSequence(freqs, noteDurationMs, volume.coerceIn(0f, 1f))
        }
    }

    fun previewVolumeChange(volume: Float, pack: SfxPack) {
        val now = System.currentTimeMillis()
        if (now - lastSliderPreviewMillis < 120L) return
        lastSliderPreviewMillis = now
        playEvent(SoundEvent.COIN, enabled = true, volume = volume, pack = pack)
    }

    fun syncAmbientMusic(
        scope: CoroutineScope,
        enabled: Boolean,
        volume: Float,
        genre: MusicGenre,
        trackIndex: Int
    ) {
        musicJob?.cancel()
        if (!enabled || volume <= 0.02f) return
        val baseNotes = when (genre) {
            MusicGenre.RELAXING -> floatArrayOf(261.6f, 329.6f, 392.0f, 440.0f)
            MusicGenre.DEEP_FOCUS -> floatArrayOf(220.0f, 277.2f, 329.6f, 440.0f)
            MusicGenre.EPIC_MOTIVATION -> floatArrayOf(293.7f, 369.9f, 440.0f, 587.3f)
            MusicGenre.NATURE -> floatArrayOf(246.9f, 311.1f, 370.0f, 493.9f)
            MusicGenre.LOFI -> floatArrayOf(196.0f, 246.9f, 293.7f, 392.0f)
        }
        val shifted = baseNotes.map { it * (1f + trackIndex * 0.04f) }.toFloatArray()
        musicJob = scope.launch(Dispatchers.Default) {
            var step = 0
            while (isActive) {
                val freq = shifted[step % shifted.size]
                playToneSequence(floatArrayOf(freq), 380, (volume * 0.35f).coerceIn(0f, 0.5f))
                step++
                delay(1450L)
            }
        }
    }

    private fun playToneSequence(freqs: FloatArray, noteMs: Int, volume: Float) {
        val samplesPerNote = (SAMPLE_RATE * noteMs) / 1000
        val totalSamples = samplesPerNote * freqs.size
        if (totalSamples <= 0) return

        val pcm = ShortArray(totalSamples)
        var offset = 0
        for (freq in freqs) {
            for (i in 0 until samplesPerNote) {
                val t = i.toDouble() / SAMPLE_RATE
                val env = exp(-4.5 * (i.toDouble() / samplesPerNote))
                val raw = sin(2.0 * PI * freq * t) * env * volume * 0.45
                pcm[offset++] = (raw * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }

        val track = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
        } catch (_: Exception) {
            null
        } ?: return

        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep((noteMs * freqs.size + 40).toLong())
        } catch (_: Exception) {
            // Safe no-op on restricted audio environments (e.g. unit tests)
        } finally {
            try {
                track.stop()
                track.release()
            } catch (_: Exception) {
            }
        }
    }
}
