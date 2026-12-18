package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class SoundEffects(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    var sfxEnabled: Boolean = true
    var vibrationsEnabled: Boolean = true

    fun playShot(isSniper: Boolean = false) {
        if (sfxEnabled) {
            playNoiseBurst(durationMs = if (isSniper) 140 else 75, baseFreq = if (isSniper) 150.0 else 280.0)
        }
        vibrate(if (isSniper) 35L else 18L)
    }

    fun playHit() {
        if (sfxEnabled) {
            playTone(freqHz = 980.0, durationMs = 55)
        }
    }

    fun playLoot() {
        if (sfxEnabled) {
            playTone(freqHz = 660.0, durationMs = 70)
        }
    }

    fun playAlert() {
        if (sfxEnabled) {
            playTone(freqHz = 520.0, durationMs = 110)
        }
        vibrate(45L)
    }

    fun playVictory() {
        if (sfxEnabled) {
            scope.launch {
                playToneBlocking(523.25, 110)
                playToneBlocking(659.25, 110)
                playToneBlocking(783.99, 220)
            }
        }
    }

    private fun vibrate(ms: Long) {
        if (!vibrationsEnabled) return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                mgr?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(ms)
            }
        } catch (_: Exception) {
        }
    }

    private fun playTone(freqHz: Double, durationMs: Int) {
        scope.launch { playToneBlocking(freqHz, durationMs) }
    }

    private fun playToneBlocking(freqHz: Double, durationMs: Int) {
        val sampleRate = 22050
        val count = (sampleRate * durationMs) / 1000
        val buffer = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 14.0)
            buffer[i] = (sin(2.0 * PI * freqHz * t) * env * 12000.0).toInt().toShort()
        }
        playPcm(buffer, sampleRate)
    }

    private fun playNoiseBurst(durationMs: Int, baseFreq: Double) {
        scope.launch {
            val sampleRate = 22050
            val count = (sampleRate * durationMs) / 1000
            val buffer = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 28.0)
                val punch = sin(2.0 * PI * baseFreq * t) * 0.55
                val crack = (Random.nextDouble() * 2.0 - 1.0) * 0.45
                buffer[i] = ((punch + crack) * env * 16000.0).toInt().toShort()
            }
            playPcm(buffer, sampleRate)
        }
    }

    private fun playPcm(samples: ShortArray, sampleRate: Int) {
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
            Thread.sleep((samples.size * 1000L / sampleRate) + 30L)
            track.stop()
            track.release()
        } catch (_: Exception) {
        }
    }
}
