package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEngine(context: Context) {
    @Volatile
    var soundEnabled: Boolean = true
    @Volatile
    var vibrationEnabled: Boolean = true

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun tap() {
        playTone(freqStart = 520.0, freqEnd = 680.0, durationMs = 45, volume = 0.22)
    }

    fun pop() {
        playTone(freqStart = 420.0, freqEnd = 900.0, durationMs = 65, volume = 0.28)
        vibrate(18)
    }

    fun merge() {
        playTone(freqStart = 440.0, freqEnd = 880.0, durationMs = 95, volume = 0.30)
        vibrate(25)
    }

    fun bounce() {
        playTone(freqStart = 660.0, freqEnd = 440.0, durationMs = 55, volume = 0.24)
    }

    fun coin() {
        playSequence(listOf(987.77 to 70, 1318.51 to 140), volume = 0.28)
        vibrate(30)
    }

    fun win() {
        playSequence(
            listOf(523.25 to 90, 659.25 to 90, 783.99 to 90, 1046.50 to 210),
            volume = 0.32
        )
        vibrate(60)
    }

    fun lose() {
        playSequence(
            listOf(392.00 to 120, 311.13 to 120, 246.94 to 220),
            volume = 0.28
        )
        vibrate(80)
    }

    fun vibrate(ms: Long = 22) {
        if (!vibrationEnabled) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(ms)
            }
        } catch (_: Exception) {
        }
    }

    private fun playTone(freqStart: Double, freqEnd: Double, durationMs: Int, volume: Double) {
        if (!soundEnabled) return
        thread(isDaemon = true) {
            try {
                val sampleRate = 22050
                val count = (sampleRate * durationMs / 1000).coerceAtLeast(1)
                val pcm = ShortArray(count)
                var phase = 0.0
                for (i in 0 until count) {
                    val t = i.toDouble() / count
                    val freq = freqStart + (freqEnd - freqStart) * t
                    val env = exp(-t * 3.5) * (1.0 - t * 0.2)
                    phase += 2.0 * PI * freq / sampleRate
                    pcm[i] = (sin(phase) * env * volume * Short.MAX_VALUE).toInt().toShort()
                }
                writeAudio(sampleRate, pcm)
            } catch (_: Exception) {
            }
        }
    }

    private fun playSequence(notes: List<Pair<Double, Int>>, volume: Double) {
        if (!soundEnabled) return
        thread(isDaemon = true) {
            try {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.second / 1000).coerceAtLeast(1) }
                val pcm = ShortArray(totalSamples)
                var offset = 0
                for ((freq, durMs) in notes) {
                    val count = (sampleRate * durMs / 1000).coerceAtLeast(1)
                    var phase = 0.0
                    for (i in 0 until count) {
                        val t = i.toDouble() / count
                        val env = exp(-t * 3.0) * (1.0 - t * 0.15)
                        phase += 2.0 * PI * freq / sampleRate
                        pcm[offset + i] = (sin(phase) * env * volume * Short.MAX_VALUE).toInt().toShort()
                    }
                    offset += count
                }
                writeAudio(sampleRate, pcm)
            } catch (_: Exception) {
            }
        }
    }

    private fun writeAudio(sampleRate: Int, pcm: ShortArray) {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(pcm.size * 2)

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
    }
}
