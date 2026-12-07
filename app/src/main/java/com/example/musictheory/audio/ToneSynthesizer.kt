package com.example.musictheory.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.musictheory.theory.MusicTheoryEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object ToneSynthesizer {
    private const val SAMPLE_RATE = 44100
    private val scope = CoroutineScope(Dispatchers.Default)

    fun playNote(midiNote: Int, durationMs: Int = 550) {
        scope.launch {
            val freq = MusicTheoryEngine.midiToFrequency(midiNote)
            playFrequencies(listOf(freq), durationMs)
        }
    }

    fun playChord(midiNotes: List<Int>, durationMs: Int = 950) {
        scope.launch {
            val freqs = midiNotes.map { MusicTheoryEngine.midiToFrequency(it) }
            playFrequencies(freqs, durationMs)
        }
    }

    fun playSequence(midiNotes: List<Int>, noteDurationMs: Int = 340, gapMs: Long = 290L) {
        scope.launch {
            for (midi in midiNotes) {
                val freq = MusicTheoryEngine.midiToFrequency(midi)
                launch { playFrequencies(listOf(freq), noteDurationMs) }
                delay(gapMs)
            }
        }
    }

    private fun playFrequencies(frequencies: List<Double>, durationMs: Int) {
        if (frequencies.isEmpty()) return
        val numSamples = (SAMPLE_RATE * durationMs / 1000.0).toInt().coerceAtLeast(1)
        val pcm = ShortArray(numSamples)
        val norm = 1.0 / frequencies.size

        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val attack = (t / 0.015).coerceAtMost(1.0)
            val decay = exp(-3.2 * t / (durationMs / 1000.0))
            val env = attack * decay

            var sample = 0.0
            for (f in frequencies) {
                sample += (0.72 * sin(2.0 * PI * f * t) +
                    0.20 * sin(2.0 * PI * f * 2.0 * t) +
                    0.08 * sin(2.0 * PI * f * 3.0 * t)) * norm
            }
            val scaled = (sample * env * Short.MAX_VALUE * 0.55).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            pcm[i] = scaled.toShort()
        }

        val bufferBytes = pcm.size * 2
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferBytes)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 40L)
        } catch (_: Throwable) {
        } finally {
            try {
                track.stop()
                track.release()
            } catch (_: Throwable) {
            }
        }
    }
}
