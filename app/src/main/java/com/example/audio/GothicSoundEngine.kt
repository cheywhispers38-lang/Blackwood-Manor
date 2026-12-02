package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural gothic atmospheric sound synthesizer using Android AudioTrack.
 * Generates eerie organ drones, lock clicks, spectral chimes, and whisper SFX offline.
 */
class GothicSoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var ambientJob: Job? = null
    private var isEnabled: Boolean = true

    private val sampleRate = 22050

    fun setEnabled(enabled: Boolean) {
        isEnabled = enabled
        if (!enabled) {
            stopAmbientDrone()
        }
    }

    fun startAmbientDrone() {
        if (!isEnabled || ambientJob?.isActive == true) return
        ambientJob = scope.launch {
            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Exception) {
                return@launch
            }

            try {
                track.play()
                val chunk = ShortArray(2048)
                var phase = 0L
                var windFilter = 0.0
                while (isActive && isEnabled) {
                    for (i in chunk.indices) {
                        val t = (phase + i).toDouble() / sampleRate
                        // Deep gothic minor fifth organ drone (D2 ~ 73.4Hz + A2 ~ 110Hz + eerie F3 ~ 174.6Hz)
                        val lfo = 0.65 + 0.35 * sin(2.0 * PI * 0.14 * t)
                        val drone = 0.42 * sin(2.0 * PI * 73.42 * t) +
                            0.25 * sin(2.0 * PI * 110.0 * t) +
                            0.10 * sin(2.0 * PI * 174.61 * t) * sin(2.0 * PI * 0.07 * t)
                        // Soft filtered wind hiss
                        val white = (Random.nextDouble() * 2.0 - 1.0)
                        windFilter = windFilter * 0.96 + white * 0.04
                        val mixed = (drone * lfo * 0.18 + windFilter * 0.12).coerceIn(-0.9, 0.9)
                        chunk[i] = (mixed * 4500.0).toInt().toShort()
                    }
                    phase += chunk.size
                    track.write(chunk, 0, chunk.size)
                }
            } catch (_: Exception) {
                // Ignore audio hardware interruptions cleanly
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun stopAmbientDrone() {
        ambientJob?.cancel()
        ambientJob = null
    }

    fun playLockClick() {
        if (!isEnabled) return
        playShortTone(freqStart = 420.0, freqEnd = 180.0, durationMs = 55, amplitude = 0.35)
    }

    fun playWhisperHint() {
        if (!isEnabled) return
        playChord(listOf(392.0, 466.16, 587.33), durationMs = 340, amplitude = 0.24)
    }

    fun playSuccessChime() {
        if (!isEnabled) return
        playChord(listOf(293.66, 349.23, 440.0, 587.33), durationMs = 520, amplitude = 0.32)
    }

    fun playWrongGuessThud() {
        if (!isEnabled) return
        playShortTone(freqStart = 125.0, freqEnd = 52.0, durationMs = 210, amplitude = 0.45)
    }

    fun playDoorUnbolt() {
        if (!isEnabled) return
        playChord(listOf(146.83, 220.0, 293.66, 440.0), durationMs = 680, amplitude = 0.38)
    }

    private fun playShortTone(freqStart: Double, freqEnd: Double, durationMs: Int, amplitude: Double) {
        scope.launch {
            val count = (sampleRate * durationMs) / 1000
            val samples = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val progress = i.toDouble() / count
                val freq = freqStart + (freqEnd - freqStart) * progress
                val env = exp(-5.0 * progress)
                phase += 2.0 * PI * freq / sampleRate
                samples[i] = (sin(phase) * env * amplitude * Short.MAX_VALUE).toInt().toShort()
            }
            writeStaticSamples(samples)
        }
    }

    private fun playChord(frequencies: List<Double>, durationMs: Int, amplitude: Double) {
        scope.launch {
            val count = (sampleRate * durationMs) / 1000
            val samples = ShortArray(count)
            for (i in 0 until count) {
                val progress = i.toDouble() / count
                val t = i.toDouble() / sampleRate
                val attack = (progress * 12.0).coerceAtMost(1.0)
                val decay = exp(-3.2 * progress)
                var sum = 0.0
                for (f in frequencies) {
                    sum += sin(2.0 * PI * f * t)
                }
                val norm = (sum / frequencies.size) * attack * decay * amplitude
                samples[i] = (norm * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            writeStaticSamples(samples)
        }
    }

    private fun writeStaticSamples(samples: ShortArray) {
        try {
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
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep((samples.size * 1000L) / sampleRate + 60L)
            track.stop()
            track.release()
        } catch (_: Exception) {
        }
    }
}
