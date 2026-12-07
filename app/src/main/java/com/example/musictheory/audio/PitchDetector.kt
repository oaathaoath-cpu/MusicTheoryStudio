package com.example.musictheory.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import com.example.musictheory.theory.MusicTheoryEngine
import com.example.musictheory.theory.PitchMatch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sqrt

class PitchDetector {
    private val sampleRate = 44100
    private val bufferSize = 4096
    private var recordJob: Job? = null

    @SuppressLint("MissingPermission")
    fun start(
        scope: CoroutineScope,
        onPitchDetected: (PitchMatch?) -> Unit
    ) {
        stop()
        recordJob = scope.launch(Dispatchers.IO) {
            val minBuf = AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(bufferSize * 2)

            val recorder = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBuf
            )

            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                recorder.release()
                return@launch
            }

            val audioBuffer = ShortArray(bufferSize)
            try {
                recorder.startRecording()
                while (isActive) {
                    val read = recorder.read(audioBuffer, 0, audioBuffer.size)
                    if (read > 0) {
                        val freq = detectPitchYin(audioBuffer, read, sampleRate)
                        val match = if (freq > 0f) MusicTheoryEngine.frequencyToPitchMatch(freq) else null
                        onPitchDetected(match)
                    }
                }
            } finally {
                try {
                    recorder.stop()
                } catch (_: Throwable) {
                }
                recorder.release()
            }
        }
    }

    fun stop() {
        recordJob?.cancel()
        recordJob = null
    }

    private fun detectPitchYin(samples: ShortArray, length: Int, sampleRate: Int): Float {
        var rms = 0.0
        for (i in 0 until length) {
            val v = samples[i] / 32768.0
            rms += v * v
        }
        rms = sqrt(rms / length)
        if (rms < 0.012) return -1f

        val halfLen = length / 2
        val yinBuffer = FloatArray(halfLen)

        for (tau in 1 until halfLen) {
            var sum = 0f
            for (i in 0 until halfLen) {
                val delta = (samples[i] - samples[i + tau]) / 32768f
                sum += delta * delta
            }
            yinBuffer[tau] = sum
        }

        yinBuffer[0] = 1f
        var runningSum = 0f
        for (tau in 1 until halfLen) {
            runningSum += yinBuffer[tau]
            yinBuffer[tau] = if (runningSum == 0f) 1f else yinBuffer[tau] * tau / runningSum
        }

        val threshold = 0.15f
        var tauEstimate = -1
        var tau = 2
        while (tau < halfLen) {
            if (yinBuffer[tau] < threshold) {
                while (tau + 1 < halfLen && yinBuffer[tau + 1] < yinBuffer[tau]) {
                    tau++
                }
                tauEstimate = tau
                break
            }
            tau++
        }

        if (tauEstimate <= 0) return -1f

        val betterTau = if (tauEstimate > 0 && tauEstimate < halfLen - 1) {
            val s0 = yinBuffer[tauEstimate - 1]
            val s1 = yinBuffer[tauEstimate]
            val s2 = yinBuffer[tauEstimate + 1]
            val denom = 2f * (2f * s1 - s2 - s0)
            if (denom != 0f) tauEstimate + (s2 - s0) / denom else tauEstimate.toFloat()
        } else {
            tauEstimate.toFloat()
        }

        return sampleRate / betterTau
    }
}
