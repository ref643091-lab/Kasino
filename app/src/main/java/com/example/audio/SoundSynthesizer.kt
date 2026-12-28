package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Pure programmatic PCM sound synthesizer (native Android equivalent of Web Audio API).
 * Generates crisp button clicks, Mahjong tile shuffles, match pops, and coin win chimes
 * without any external audio files.
 */
object SoundSynthesizer {
    private const val SAMPLE_RATE = 22_050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var enabled: Boolean = true

    fun playClick() {
        if (!enabled) return
        playSequence(
            listOf(ToneSpec(freqStart = 760.0, freqEnd = 520.0, durationMs = 45, volume = 0.22))
        )
    }

    fun playSpin() {
        if (!enabled) return
        playSequence(
            listOf(
                ToneSpec(freqStart = 280.0, freqEnd = 420.0, durationMs = 45, volume = 0.18),
                ToneSpec(freqStart = 360.0, freqEnd = 520.0, durationMs = 45, volume = 0.18),
                ToneSpec(freqStart = 440.0, freqEnd = 620.0, durationMs = 55, volume = 0.20),
            )
        )
    }

    fun playMatch(multiplier: Int = 1) {
        if (!enabled) return
        val base = 520.0 + (multiplier.coerceAtMost(5) * 65.0)
        playSequence(
            listOf(
                ToneSpec(freqStart = base, freqEnd = base * 1.18, durationMs = 70, volume = 0.26),
                ToneSpec(freqStart = base * 1.25, freqEnd = base * 1.5, durationMs = 95, volume = 0.28),
            )
        )
    }

    fun playWin() {
        if (!enabled) return
        playSequence(
            listOf(
                ToneSpec(freqStart = 523.25, freqEnd = 523.25, durationMs = 80, volume = 0.28), // C5
                ToneSpec(freqStart = 659.25, freqEnd = 659.25, durationMs = 80, volume = 0.28), // E5
                ToneSpec(freqStart = 783.99, freqEnd = 783.99, durationMs = 85, volume = 0.30), // G5
                ToneSpec(freqStart = 1046.50, freqEnd = 1046.50, durationMs = 190, volume = 0.32), // C6
            )
        )
    }

    fun playSuccess() {
        if (!enabled) return
        playSequence(
            listOf(
                ToneSpec(freqStart = 587.33, freqEnd = 587.33, durationMs = 70, volume = 0.25), // D5
                ToneSpec(freqStart = 880.00, freqEnd = 880.00, durationMs = 140, volume = 0.28), // A5
            )
        )
    }

    private data class ToneSpec(
        val freqStart: Double,
        val freqEnd: Double,
        val durationMs: Int,
        val volume: Double,
    )

    private fun playSequence(tones: List<ToneSpec>) {
        scope.launch {
            runCatching {
                val totalSamples = tones.sumOf { (SAMPLE_RATE * it.durationMs) / 1000 }
                if (totalSamples <= 0) return@runCatching
                val buffer = ShortArray(totalSamples)
                var offset = 0
                var phase = 0.0

                for (tone in tones) {
                    val count = (SAMPLE_RATE * tone.durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / count.toDouble()
                        val freq = tone.freqStart + (tone.freqEnd - tone.freqStart) * t
                        phase += (2.0 * PI * freq) / SAMPLE_RATE
                        // Smooth attack and exponential decay envelope to prevent audio clicks
                        val attack = (i.toDouble() / (SAMPLE_RATE * 0.004)).coerceAtMost(1.0)
                        val decay = exp(-3.8 * t)
                        val sample = sin(phase) * tone.volume * attack * decay
                        buffer[offset + i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    offset += count
                }

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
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
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(buffer.size * 2)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.play()
                val sleepMs = tones.sumOf { it.durationMs }.toLong() + 60L
                Thread.sleep(sleepMs)
                track.stop()
                track.release()
            }
        }
    }
}
