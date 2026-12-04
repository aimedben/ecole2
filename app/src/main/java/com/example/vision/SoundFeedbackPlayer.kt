package com.example.vision

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

object SoundFeedbackPlayer {

    const val SAMPLE_RATE = 44_100

    private val audioExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "horizon-sound-player").apply { isDaemon = true }
    }
    private val playGeneration = AtomicLong(0L)
    private val activeTrack = AtomicReference<AudioTrack?>(null)

    private val acceptedBuffer: ShortArray by lazy { buildAcceptedChimeSamples() }
    private val alreadyCheckedInBuffer: ShortArray by lazy { buildAlreadyCheckedInSamples() }
    private val unknownBuffer: ShortArray by lazy { buildUnknownAlertSamples() }

    fun playAccepted(enabled: Boolean) {
        if (!enabled) return
        playSamplesAsync(acceptedBuffer)
    }

    fun playAlreadyCheckedIn(enabled: Boolean) {
        if (!enabled) return
        playSamplesAsync(alreadyCheckedInBuffer)
    }

    fun playUnknown(enabled: Boolean) {
        if (!enabled) return
        playSamplesAsync(unknownBuffer)
    }

    private fun playSamplesAsync(samples: ShortArray) {
        val gen = playGeneration.incrementAndGet()
        stopActiveTrack()
        audioExecutor.execute {
            if (playGeneration.get() != gen) return@execute
            runCatching {
                val byteSize = samples.size * 2
                val track = AudioTrack.Builder()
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
                    .setBufferSizeInBytes(byteSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                if (playGeneration.get() != gen) {
                    track.release()
                    return@execute
                }

                activeTrack.set(track)
                track.write(samples, 0, samples.size)
                track.play()

                val totalMs = ((samples.size * 1000L) / SAMPLE_RATE) + 35L
                var elapsed = 0L
                while (elapsed < totalMs && playGeneration.get() == gen) {
                    val step = minOf(25L, totalMs - elapsed)
                    Thread.sleep(step)
                    elapsed += step
                }

                if (activeTrack.compareAndSet(track, null)) {
                    runCatching { track.stop() }
                    runCatching { track.release() }
                }
            }
        }
    }

    private fun stopActiveTrack() {
        val prev = activeTrack.getAndSet(null) ?: return
        runCatching { prev.pause() }
        runCatching { prev.flush() }
        runCatching { prev.stop() }
        runCatching { prev.release() }
    }

    /**
     * Positive ascending crystal chime (C5 -> E5 -> G5 -> C6) with gentle bell harmonics.
     */
    internal fun buildAcceptedChimeSamples(): ShortArray {
        val totalMs = 480
        val totalSamples = (SAMPLE_RATE * totalMs) / 1000
        val mix = DoubleArray(totalSamples)

        val notes = listOf(
            Triple(0, 240, 523.25),   // C5
            Triple(65, 240, 659.25),  // E5
            Triple(130, 250, 783.99), // G5
            Triple(195, 285, 1046.50) // C6
        )

        for ((startMs, durMs, freq) in notes) {
            val startIdx = (SAMPLE_RATE * startMs) / 1000
            val durSamples = (SAMPLE_RATE * durMs) / 1000
            val attackSamples = (SAMPLE_RATE * 6) / 1000
            for (i in 0 until durSamples) {
                val idx = startIdx + i
                if (idx >= totalSamples) break
                val t = i.toDouble() / SAMPLE_RATE
                val attack = if (i < attackSamples) 0.5 * (1.0 - cos(PI * i / attackSamples)) else 1.0
                val decay = exp(-t * 8.0)
                val tone = 0.78 * sin(2.0 * PI * freq * t) +
                    0.18 * sin(2.0 * PI * (freq * 2.0) * t) +
                    0.04 * sin(2.0 * PI * (freq * 3.0) * t)
                mix[idx] += tone * attack * decay * 0.48
            }
        }
        return finalizePcmBuffer(mix, maxGain = 0.42)
    }

    /**
     * Friendly non-aggressive double-pop (F5 soft bubble tap -> D5 tap) for already checked-in students.
     */
    internal fun buildAlreadyCheckedInSamples(): ShortArray {
        val totalMs = 280
        val totalSamples = (SAMPLE_RATE * totalMs) / 1000
        val mix = DoubleArray(totalSamples)

        // First pop: 698.46 Hz (F5) with subtle downward pop inflection
        addPopNote(mix, startMs = 0, durMs = 80, startFreq = 698.46, endFreq = 635.0, decayRate = 17.0, gain = 0.55)
        // Second pop: 587.33 Hz (D5) crisp soft marimba tap
        addPopNote(mix, startMs = 135, durMs = 125, startFreq = 587.33, endFreq = 570.0, decayRate = 13.5, gain = 0.62)

        return finalizePcmBuffer(mix, maxGain = 0.40)
    }

    /**
     * Neutral, calm low-mid two-tone alert (E4 -> B3) for unrecognized students.
     */
    internal fun buildUnknownAlertSamples(): ShortArray {
        val totalMs = 370
        val totalSamples = (SAMPLE_RATE * totalMs) / 1000
        val mix = DoubleArray(totalSamples)

        val notes = listOf(
            Triple(0, 125, 329.63),   // E4
            Triple(145, 220, 246.94)  // B3
        )

        for ((startMs, durMs, freq) in notes) {
            val startIdx = (SAMPLE_RATE * startMs) / 1000
            val durSamples = (SAMPLE_RATE * durMs) / 1000
            val attackSamples = (SAMPLE_RATE * 10) / 1000
            for (i in 0 until durSamples) {
                val idx = startIdx + i
                if (idx >= totalSamples) break
                val t = i.toDouble() / SAMPLE_RATE
                val attack = if (i < attackSamples) 0.5 * (1.0 - cos(PI * i / attackSamples)) else 1.0
                val tailFadeStart = (durSamples * 0.72).toInt()
                val tail = if (i > tailFadeStart) {
                    0.5 * (1.0 + cos(PI * (i - tailFadeStart) / (durSamples - tailFadeStart).coerceAtLeast(1)))
                } else 1.0
                val decay = exp(-t * 6.0)
                val tone = 0.86 * sin(2.0 * PI * freq * t) +
                    0.14 * sin(2.0 * PI * (freq * 2.0) * t)
                mix[idx] += tone * attack * tail * decay * 0.55
            }
        }
        return finalizePcmBuffer(mix, maxGain = 0.38)
    }

    private fun addPopNote(
        mix: DoubleArray,
        startMs: Int,
        durMs: Int,
        startFreq: Double,
        endFreq: Double,
        decayRate: Double,
        gain: Double
    ) {
        val startIdx = (SAMPLE_RATE * startMs) / 1000
        val durSamples = (SAMPLE_RATE * durMs) / 1000
        val attackSamples = (SAMPLE_RATE * 4) / 1000
        var phase = 0.0
        for (i in 0 until durSamples) {
            val idx = startIdx + i
            if (idx >= mix.size) break
            val progress = i.toDouble() / durSamples
            val freq = startFreq + (endFreq - startFreq) * progress
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val t = i.toDouble() / SAMPLE_RATE
            val attack = if (i < attackSamples) 0.5 * (1.0 - cos(PI * i / attackSamples)) else 1.0
            val decay = exp(-t * decayRate)
            val tone = 0.84 * sin(phase) + 0.16 * sin(phase * 2.0)
            mix[idx] += tone * attack * decay * gain
        }
    }

    private fun finalizePcmBuffer(mix: DoubleArray, maxGain: Double): ShortArray {
        val fadeSamples = minOf((SAMPLE_RATE * 15) / 1000, mix.size / 4)
        for (i in 0 until fadeSamples) {
            val tailIdx = mix.size - 1 - i
            mix[tailIdx] *= (i.toDouble() / fadeSamples.coerceAtLeast(1))
        }
        var peak = 1e-6
        for (v in mix) {
            val av = kotlin.math.abs(v)
            if (av > peak) peak = av
        }
        val scale = (Short.MAX_VALUE * maxGain) / peak.coerceAtLeast(1.0)
        return ShortArray(mix.size) { idx ->
            (mix[idx] * scale).roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }
}
