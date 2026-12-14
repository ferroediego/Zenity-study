package com.example.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.FocusSoundType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural Ambient Sound Synthesizer (Web-Audio style via Android AudioTrack).
 * Generates real-time White Noise, Soft Rain, Lo-Fi Zen Harmonics, and Cafe Ambience
 * 100% offline with zero external audio asset dependencies.
 */
class AmbientSoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playJob: Job? = null
    @Volatile
    private var currentSound: FocusSoundType = FocusSoundType.NONE
    @Volatile
    private var volume: Float = 0.5f

    fun setSound(type: FocusSoundType) {
        if (currentSound == type && (type == FocusSoundType.NONE || playJob?.isActive == true)) {
            return
        }
        currentSound = type
        stopPlayback()
        if (type != FocusSoundType.NONE) {
            startPlayback(type)
        }
    }

    fun setVolumeLevel(level: Float) {
        volume = level.coerceIn(0f, 1f)
    }

    private fun startPlayback(type: FocusSoundType) {
        playJob = scope.launch {
            val sampleRate = 22050
            val minBuffer = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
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
                    .setBufferSizeInBytes(minBuffer)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Throwable) {
                null
            } ?: return@launch

            try {
                track.play()
                val buffer = ShortArray(1024)
                var phase1 = 0.0
                var phase2 = 0.0
                var phase3 = 0.0
                var lfoPhase = 0.0
                var brownLast = 0.0

                while (isActive && currentSound == type) {
                    val vol = volume
                    for (i in buffer.indices) {
                        val rawSample: Double = when (type) {
                            FocusSoundType.WHITE_NOISE -> {
                                (Random.nextDouble(-1.0, 1.0)) * 0.28
                            }
                            FocusSoundType.RAIN -> {
                                // Filtered pink/brown noise + gentle droplet modulation
                                val white = Random.nextDouble(-1.0, 1.0)
                                brownLast = (brownLast + (0.04 * white)) / 1.04
                                lfoPhase += (2.0 * PI * 0.35) / sampleRate
                                val swell = 0.75 + 0.25 * sin(lfoPhase)
                                (brownLast * 1.9 + white * 0.06) * swell * 0.45
                            }
                            FocusSoundType.LOFI -> {
                                // Warm ambient chord (220Hz A3 + 277.18Hz C#4 + 329.63Hz E4) + subtle vinyl warmth
                                phase1 += (2.0 * PI * 220.0) / sampleRate
                                phase2 += (2.0 * PI * 277.18) / sampleRate
                                phase3 += (2.0 * PI * 329.63) / sampleRate
                                lfoPhase += (2.0 * PI * 0.2) / sampleRate
                                val chord = (sin(phase1) * 0.45 + sin(phase2) * 0.3 + sin(phase3) * 0.25)
                                val vinyl = Random.nextDouble(-1.0, 1.0) * 0.025
                                (chord * (0.7 + 0.3 * sin(lfoPhase)) * 0.25) + vinyl
                            }
                            FocusSoundType.CAFE -> {
                                // Warm acoustic murmur (low-pass brown noise + gentle low hum)
                                val white = Random.nextDouble(-1.0, 1.0)
                                brownLast = (brownLast + (0.02 * white)) / 1.02
                                phase1 += (2.0 * PI * 146.83) / sampleRate
                                lfoPhase += (2.0 * PI * 0.8) / sampleRate
                                val murmur = brownLast * (2.2 + 0.6 * sin(lfoPhase))
                                (murmur + sin(phase1) * 0.04) * 0.5
                            }
                            FocusSoundType.NONE -> 0.0
                        }
                        val scaled = (rawSample * vol * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        buffer[i] = scaled.toShort()
                    }
                    track.write(buffer, 0, buffer.size)
                }
            } catch (_: Throwable) {
                // Ignore audio hardware interruptions in headless/test environments
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    fun stopPlayback() {
        playJob?.cancel()
        playJob = null
    }
}
