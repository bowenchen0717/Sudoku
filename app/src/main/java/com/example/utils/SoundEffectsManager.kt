package com.example.utils

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.AudioManager
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.sin

object SoundEffectsManager {
    private const val TAG = "SoundEffectsManager"
    private const val SAMPLE_RATE = 22050

    private var isSoundEnabled = true

    // Audio tracks for each sound effect
    private var trackTap: AudioTrack? = null
    private var trackError: AudioTrack? = null
    private var trackPencil: AudioTrack? = null
    private var trackHint: AudioTrack? = null
    private var trackUndo: AudioTrack? = null
    private var trackRedo: AudioTrack? = null
    private var trackErase: AudioTrack? = null
    private var trackVictory: AudioTrack? = null

    private var isInitialized = false

    fun init() {
        if (isInitialized) return
        isInitialized = true

        CoroutineScope(Dispatchers.Default).launch {
            try {
                trackTap = createStaticTrack(generateTap())
                trackError = createStaticTrack(generateError())
                trackPencil = createStaticTrack(generatePencil())
                trackHint = createStaticTrack(generateHint())
                trackUndo = createStaticTrack(generateUndo())
                trackRedo = createStaticTrack(generateRedo())
                trackErase = createStaticTrack(generateErase())
                trackVictory = createStaticTrack(generateVictory())
                Log.d(TAG, "Sound effects successfully synthesized and initialized in memory.")
            } catch (e: Exception) {
                Log.e(TAG, "Error initializing sound effects", e)
            }
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        isSoundEnabled = enabled
    }

    fun playTap() = play(trackTap)
    fun playError() = play(trackError)
    fun playPencil() = play(trackPencil)
    fun playHint() = play(trackHint)
    fun playUndo() = play(trackUndo)
    fun playRedo() = play(trackRedo)
    fun playErase() = play(trackErase)
    fun playVictory() = play(trackVictory)

    private fun play(track: AudioTrack?) {
        if (!isSoundEnabled || track == null) return
        CoroutineScope(Dispatchers.Default).launch {
            try {
                synchronized(track) {
                    track.stop()
                    track.reloadStaticData()
                    track.playbackHeadPosition = 0
                    track.play()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed playing sound track", e)
            }
        }
    }

    fun release() {
        try {
            val tracks = listOf(trackTap, trackError, trackPencil, trackHint, trackUndo, trackRedo, trackErase, trackVictory)
            for (track in tracks) {
                track?.release()
            }
            trackTap = null
            trackError = null
            trackPencil = null
            trackHint = null
            trackUndo = null
            trackRedo = null
            trackErase = null
            trackVictory = null
            isInitialized = false
        } catch (e: Exception) {
            Log.e(TAG, "Error releasing audio tracks", e)
        }
    }

    private fun createStaticTrack(pcmData: ShortArray): AudioTrack {
        val audioTrack = AudioTrack(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
            AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build(),
            pcmData.size * 2, // 2 bytes per short
            AudioTrack.MODE_STATIC,
            AudioManager.AUDIO_SESSION_ID_GENERATE
        )
        audioTrack.write(pcmData, 0, pcmData.size)
        return audioTrack
    }

    // --- SYNTHESIS WAVEFORM GENERATORS ---

    private fun generateTap(): ShortArray {
        val duration = 0.08
        val numSamples = (SAMPLE_RATE * duration).toInt()
        val samples = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / numSamples
            // Slide frequency down from 750Hz to 320Hz for a nice click/pop
            val freq = 750.0 - 430.0 * progress
            val phase = 2.0 * Math.PI * t * (750.0 - 215.0 * progress)
            val env = 1.0 - progress // Linear fade
            samples[i] = (sin(phase) * env * 14000.0).toInt().toShort()
        }
        return samples
    }

    private fun generateError(): ShortArray {
        val duration = 0.28
        val numSamples = (SAMPLE_RATE * duration).toInt()
        val samples = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / numSamples
            
            // Low retro detuned oscillators for warning
            val f1 = 145.0
            val f2 = 149.0
            val osc1 = if (sin(2.0 * Math.PI * f1 * t) >= 0) 1.0 else -1.0
            val osc2 = if (sin(2.0 * Math.PI * f2 * t) >= 0) 1.0 else -1.0
            
            // Envelope: gate attack and decay
            val env = when {
                progress < 0.05 -> progress / 0.05
                progress > 0.8 -> (1.0 - progress) / 0.2
                else -> 1.0
            }
            val combined = (osc1 * 0.5 + osc2 * 0.5) * env * 11000.0
            samples[i] = combined.toInt().toShort()
        }
        return samples
    }

    private fun generatePencil(): ShortArray {
        val duration = 0.12
        val numSamples = (SAMPLE_RATE * duration).toInt()
        val samples = ShortArray(numSamples)
        val secondStart = (SAMPLE_RATE * 0.045).toInt()
        
        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            var value = 0.0
            
            // First tick (low pitch)
            if (i < secondStart + 400) {
                val progress = i.toDouble() / (SAMPLE_RATE * 0.035)
                if (progress in 0.0..1.0) {
                    val env = 1.0 - progress
                    value += sin(2.0 * Math.PI * 950.0 * t) * env * 10000.0
                }
            }
            // Second tick (higher pitch)
            if (i >= secondStart) {
                val progress = (i - secondStart).toDouble() / (SAMPLE_RATE * 0.035)
                if (progress in 0.0..1.0) {
                    val env = 1.0 - progress
                    val t2 = (i - secondStart).toDouble() / SAMPLE_RATE
                    value += sin(2.0 * Math.PI * 1250.0 * t2) * env * 11000.0
                }
            }
            samples[i] = value.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return samples
    }

    private fun generateHint(): ShortArray {
        val duration = 0.42
        val numSamples = (SAMPLE_RATE * duration).toInt()
        val samples = ShortArray(numSamples)
        
        val noteFrequencies = doubleArrayOf(523.25, 659.25, 783.99, 1046.50) // C5, E5, G5, C6
        val noteStarts = doubleArrayOf(0.0, 0.07, 0.14, 0.21)
        val noteDur = 0.16
        
        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            var mixedValue = 0.0
            
            for (n in noteFrequencies.indices) {
                val startSample = (noteStarts[n] * SAMPLE_RATE).toInt()
                if (i >= startSample) {
                    val noteProgress = (i - startSample).toDouble() / (noteDur * SAMPLE_RATE)
                    if (noteProgress in 0.0..1.0) {
                        val env = 1.0 - noteProgress
                        val noteT = (i - startSample).toDouble() / SAMPLE_RATE
                        mixedValue += sin(2.0 * Math.PI * noteFrequencies[n] * noteT) * env * 7500.0
                    }
                }
            }
            samples[i] = mixedValue.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return samples
    }

    private fun generateUndo(): ShortArray {
        val duration = 0.09
        val numSamples = (SAMPLE_RATE * duration).toInt()
        val samples = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val progress = i.toDouble() / numSamples
            val t = i.toDouble() / SAMPLE_RATE
            // Frequency sliding down
            val phase = 2.0 * Math.PI * t * (460.0 - 75.0 * progress)
            val env = if (progress < 0.1) progress / 0.1 else (1.0 - progress) / 0.9
            samples[i] = (sin(phase) * env * 9000.0).toInt().toShort()
        }
        return samples
    }

    private fun generateRedo(): ShortArray {
        val duration = 0.09
        val numSamples = (SAMPLE_RATE * duration).toInt()
        val samples = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val progress = i.toDouble() / numSamples
            val t = i.toDouble() / SAMPLE_RATE
            // Frequency sliding up
            val phase = 2.0 * Math.PI * t * (310.0 + 75.0 * progress)
            val env = if (progress < 0.1) progress / 0.1 else (1.0 - progress) / 0.9
            samples[i] = (sin(phase) * env * 9000.0).toInt().toShort()
        }
        return samples
    }

    private fun generateErase(): ShortArray {
        val duration = 0.11
        val numSamples = (SAMPLE_RATE * duration).toInt()
        val samples = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val progress = i.toDouble() / numSamples
            val t = i.toDouble() / SAMPLE_RATE
            // Textured sweep using simple frequency modulation (scratch feel)
            val carrier = 380.0 - 180.0 * progress
            val modulator = 140.0
            val index = 2.5 * (1.0 - progress)
            val phase = 2.0 * Math.PI * carrier * t + index * sin(2.0 * Math.PI * modulator * t)
            val env = (1.0 - progress) * (1.0 - progress)
            samples[i] = (sin(phase) * env * 9000.0).toInt().toShort()
        }
        return samples
    }

    private fun generateVictory(): ShortArray {
        val duration = 0.72
        val numSamples = (SAMPLE_RATE * duration).toInt()
        val samples = ShortArray(numSamples)
        
        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            var mixedValue = 0.0
            
            when {
                t < 0.12 -> {
                    val progress = t / 0.12
                    val env = 1.0 - progress * 0.15
                    mixedValue += sin(2.0 * Math.PI * 523.25 * t) * env * 11000.0 // C5
                }
                t < 0.24 -> {
                    val progress = (t - 0.12) / 0.12
                    val env = 1.0 - progress * 0.15
                    mixedValue += sin(2.0 * Math.PI * 659.25 * (t - 0.12)) * env * 11000.0 // E5
                }
                t < 0.36 -> {
                    val progress = (t - 0.24) / 0.12
                    val env = 1.0 - progress * 0.15
                    mixedValue += sin(2.0 * Math.PI * 783.99 * (t - 0.24)) * env * 11000.0 // G5
                }
                else -> {
                    // Full chord: C6 + E6 + G6 + C7
                    val progress = (t - 0.36) / 0.36
                    val env = 1.0 - progress
                    val noteT = t - 0.36
                    val c6 = sin(2.0 * Math.PI * 1046.50 * noteT)
                    val e6 = sin(2.0 * Math.PI * 1318.51 * noteT)
                    val g6 = sin(2.0 * Math.PI * 1567.98 * noteT)
                    val c7 = sin(2.0 * Math.PI * 2093.00 * noteT)
                    mixedValue += (c6 * 0.4 + e6 * 0.3 + g6 * 0.2 + c7 * 0.1) * env * 15000.0
                }
            }
            samples[i] = mixedValue.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return samples
    }
}
