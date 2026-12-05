package com.example.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

enum class KeySoundKind {
    CHAR, SPACE, DELETE, ENTER, MODIFIER
}

fun playKeySound(context: Context, enabled: Boolean, volumePercent: Int, kind: KeySoundKind = KeySoundKind.CHAR) {
    if (!enabled || volumePercent <= 0) return
    try {
        val sampleRate = 22050
        val durationSec = 0.035
        val numSamples = (sampleRate * durationSec).toInt()
        val buffer = ByteArray(numSamples * 2)

        val (startFreq, endFreq) = when (kind) {
            KeySoundKind.CHAR -> Pair(420.0, 140.0)
            KeySoundKind.SPACE -> Pair(280.0, 95.0)
            KeySoundKind.DELETE -> Pair(340.0, 110.0)
            KeySoundKind.ENTER -> Pair(520.0, 190.0)
            KeySoundKind.MODIFIER -> Pair(360.0, 130.0)
        }

        val baseGain = minOf(0.28, (volumePercent / 100.0) * 0.22)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val progress = i.toDouble() / numSamples
            val freq = startFreq + (endFreq - startFreq) * progress
            val envelope = 1.0 - progress
            val sampleVal = (Math.sin(2.5 * Math.PI * freq * t) * envelope * baseGain * 32767).toInt()
            
            buffer[i * 2] = (sampleVal and 0xff).toByte()
            buffer[i * 2 + 1] = ((sampleVal shr 8) and 0xff).toByte()
        }

        val audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
            .setBufferSizeInBytes(buffer.size)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        audioTrack.write(buffer, 0, buffer.size)
        audioTrack.play()
    } catch (e: Exception) {
        // Audio playback ignored if blocked
    }
}

fun triggerHaptic(context: Context, enabled: Boolean, durationMs: Long = 10) {
    if (!enabled) return
    try {
        val vibrator = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

        if (vibrator?.hasVibrator() == true) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        }
    } catch (e: Exception) {
        // Ignore haptic errors
    }
}
