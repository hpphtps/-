package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Zero-dependency procedural PCM audio synthesizer for snappy, zero-latency
 * claps, rising combo chimes, rubbery Spirogyra boings, and quiz fanfares.
 */
class SoundEngine {

    private val sampleRate = 22050
    private val executor = Executors.newFixedThreadPool(3)

    @Volatile
    var enabled: Boolean = true

    fun playClap(isDouble: Boolean, isPerfect: Boolean, combo: Int) {
        if (!enabled) return
        val semitoneShift = (combo.coerceAtMost(12)) * 0.5
        val chimeFreq = 523.25 * Math.pow(2.0, semitoneShift / 12.0) // C5 upwards
        playAsync {
            val durationSec = if (isDouble) 0.22 else 0.16
            val numSamples = (sampleRate * durationSec).toInt()
            val pcm = ShortArray(numSamples)
            val rng = Random(System.nanoTime())

            var lpState = 0.0
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                // Layered hand-clap noise bursts (classic double-slap micro-echo)
                val env1 = exp(-t * 48.0)
                val env2 = if (t > 0.014) exp(-(t - 0.014) * 42.0) * 0.78 else 0.0
                val env3 = if (isDouble && t > 0.032) exp(-(t - 0.032) * 35.0) * 0.85 else 0.0

                val white = rng.nextDouble(-1.0, 1.0)
                // Simple bandpass-ish shaping for fleshy palm snap
                lpState = lpState * 0.55 + white * 0.45
                val snap = (white - lpState * 0.45) * (env1 + env2 + env3)

                // Warm low-mid palm thump
                val thump = sin(2.0 * PI * 195.0 * t) * exp(-t * 36.0) * 0.45

                // Bright combo harmonic shimmer on perfect or combo >= 2
                val chime = if (isPerfect || combo >= 2) {
                    val cEnv = exp(-t * 16.0) * (if (isPerfect) 0.34 else 0.18)
                    (sin(2.0 * PI * chimeFreq * t) + 0.4 * sin(2.0 * PI * chimeFreq * 1.5 * t)) * cEnv
                } else {
                    0.0
                }

                val sample = ((snap * 0.75 + thump + chime).coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.85).toInt()
                pcm[i] = sample.toShort()
            }
            pcm
        }
    }

    fun playSpirogyraBoing() {
        if (!enabled) return
        playAsync {
            val durationSec = 0.16
            val numSamples = (sampleRate * durationSec).toInt()
            val pcm = ShortArray(numSamples)
            var phase = 0.0
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val freq = 240.0 + 480.0 * (t / durationSec)
                phase += 2.0 * PI * freq / sampleRate
                val env = sin(PI * (t / durationSec)) * exp(-t * 6.0)
                val v = sin(phase) * env * 0.42
                pcm[i] = (v.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
            }
            pcm
        }
    }

    fun playMiss() {
        if (!enabled) return
        playAsync {
            val durationSec = 0.28
            val numSamples = (sampleRate * durationSec).toInt()
            val pcm = ShortArray(numSamples)
            var phase = 0.0
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val freq = 230.0 - 110.0 * (t / durationSec)
                phase += 2.0 * PI * freq / sampleRate
                val env = exp(-t * 7.5)
                // Buzzy saw-ish comedy miss tone
                val wave = (sin(phase) + 0.5 * sin(2.0 * phase) + 0.25 * sin(3.0 * phase)) * 0.35 * env
                pcm[i] = (wave.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
            }
            pcm
        }
    }

    fun playShieldBlock() {
        if (!enabled) return
        playAsync {
            val durationSec = 0.22
            val numSamples = (sampleRate * durationSec).toInt()
            val pcm = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 14.0)
                val wave = (sin(2.0 * PI * 440.0 * t) + 0.6 * sin(2.0 * PI * 880.0 * t) + 0.3 * sin(2.0 * PI * 1320.0 * t)) * 0.3 * env
                pcm[i] = (wave.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
            }
            pcm
        }
    }

    fun playBoostFanfare() {
        if (!enabled) return
        playAsync {
            val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.5) // C5 E5 G5 C6
            val noteLen = (sampleRate * 0.085).toInt()
            val total = noteLen * notes.size + (sampleRate * 0.12).toInt()
            val pcm = ShortArray(total)
            for (n in notes.indices) {
                val start = n * noteLen
                val freq = notes[n]
                val len = if (n == notes.lastIndex) noteLen + (sampleRate * 0.12).toInt() else noteLen
                for (i in 0 until len) {
                    val idx = start + i
                    if (idx >= total) break
                    val t = i.toDouble() / sampleRate
                    val env = exp(-t * 10.0)
                    val s = (sin(2.0 * PI * freq * t) + 0.35 * sin(2.0 * PI * freq * 2.0 * t)) * 0.35 * env
                    val mixed = (pcm[idx] / Short.MAX_VALUE.toDouble() + s).coerceIn(-1.0, 1.0)
                    pcm[idx] = (mixed * Short.MAX_VALUE).toInt().toShort()
                }
            }
            pcm
        }
    }

    fun playStickerPop() {
        if (!enabled) return
        playAsync {
            val durationSec = 0.09
            val numSamples = (sampleRate * durationSec).toInt()
            val pcm = ShortArray(numSamples)
            var phase = 0.0
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val freq = 380.0 + 520.0 * (t / durationSec)
                phase += 2.0 * PI * freq / sampleRate
                val env = exp(-t * 28.0)
                val s = sin(phase) * env * 0.45
                pcm[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
            }
            pcm
        }
    }

    private fun playAsync(generator: () -> ShortArray) {
        executor.execute {
            try {
                val pcm = generator()
                val byteSize = pcm.size * 2
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(byteSize)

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
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val sleepMs = (pcm.size * 1000L / sampleRate) + 40L
                Thread.sleep(sleepMs)
                track.stop()
                track.release()
            } catch (_: Throwable) {
                // Gracefully ignore audio errors on headless/muted environments
            }
        }
    }

    fun release() {
        executor.shutdownNow()
    }
}
