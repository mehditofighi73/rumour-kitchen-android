package com.example.lib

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
 * Pure PCM synthesized sound effects (WebAudio-equivalent) with zero external audio files.
 */
class SfxPlayer(initialEnabled: Boolean = true) {
    @Volatile
    var enabled: Boolean = initialEnabled

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050

    fun playCardFlip() {
        if (!enabled) return
        playNotes(
            listOf(
                Tone(freq = 320.0, durationMs = 55, volume = 0.22f, decay = 8.0),
                Tone(freq = 510.0, durationMs = 65, volume = 0.16f, decay = 9.0),
            ),
        )
    }

    fun playTimerTick(urgent: Boolean = false) {
        if (!enabled) return
        val freq = if (urgent) 960.0 else 660.0
        playNotes(listOf(Tone(freq = freq, durationMs = 38, volume = 0.14f, decay = 12.0)))
    }

    fun playServeChime() {
        if (!enabled) return
        playNotes(
            listOf(
                Tone(freq = 523.25, durationMs = 95, volume = 0.24f, decay = 5.0),
                Tone(freq = 659.25, durationMs = 95, volume = 0.22f, decay = 5.0),
                Tone(freq = 783.99, durationMs = 170, volume = 0.25f, decay = 4.0),
            ),
        )
    }

    fun playVoteTap() {
        if (!enabled) return
        playNotes(listOf(Tone(freq = 440.0, durationMs = 60, volume = 0.20f, decay = 9.0)))
    }

    fun playRevealBell() {
        if (!enabled) return
        playNotes(
            listOf(
                Tone(freq = 587.33, durationMs = 130, volume = 0.25f, decay = 4.0),
                Tone(freq = 880.0, durationMs = 260, volume = 0.28f, decay = 3.2),
            ),
        )
    }

    fun playSaboteurSting() {
        if (!enabled) return
        playNotes(
            listOf(
                Tone(freq = 277.18, durationMs = 160, volume = 0.24f, decay = 3.8),
                Tone(freq = 261.63, durationMs = 220, volume = 0.26f, decay = 3.0),
            ),
        )
    }

    fun playWinFanfare() {
        if (!enabled) return
        playNotes(
            listOf(
                Tone(freq = 392.0, durationMs = 110, volume = 0.24f, decay = 4.0),
                Tone(freq = 523.25, durationMs = 110, volume = 0.24f, decay = 4.0),
                Tone(freq = 659.25, durationMs = 110, volume = 0.25f, decay = 4.0),
                Tone(freq = 783.99, durationMs = 280, volume = 0.28f, decay = 3.0),
            ),
        )
    }

    private data class Tone(
        val freq: Double,
        val durationMs: Int,
        val volume: Float,
        val decay: Double,
    )

    private fun playNotes(notes: List<Tone>) {
        scope.launch {
            runCatching {
                val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
                val pcm = ShortArray(totalSamples)
                var cursor = 0
                for (note in notes) {
                    val count = (sampleRate * note.durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val env = exp(-note.decay * (i.toDouble() / count.coerceAtLeast(1)))
                        val sample = sin(2.0 * PI * note.freq * t) * env * note.volume
                        pcm[cursor + i] = (sample * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                    }
                    cursor += count
                }
                val bufferBytes = pcm.size * 2
                val audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(bufferBytes)
                    .build()

                audioTrack.write(pcm, 0, pcm.size)
                audioTrack.play()
                val sleepMs = notes.sumOf { it.durationMs }.toLong() + 120L
                Thread.sleep(sleepMs)
                audioTrack.release()
            }
        }
    }
}
