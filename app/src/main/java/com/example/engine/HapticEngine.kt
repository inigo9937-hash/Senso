package com.example.engine

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.model.HapticPattern

class HapticEngine(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun triggerClickPulse(intensityPercent: Int = 45, reducedMotion: Boolean = false) {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        val amp = if (reducedMotion) 40 else ((intensityPercent.coerceIn(10, 100) / 100f) * 200).toInt().coerceIn(20, 255)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vib.vibrate(VibrationEffect.createOneShot(45L, amp))
        } else {
            @Suppress("DEPRECATION")
            vib.vibrate(45L)
        }
    }

    fun triggerPauseConfirmation() {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val timings = longArrayOf(0L, 90L, 80L, 140L)
            val amps = intArrayOf(0, 110, 0, 160)
            vib.vibrate(VibrationEffect.createWaveform(timings, amps, -1))
        } else {
            @Suppress("DEPRECATION")
            vib.vibrate(longArrayOf(0L, 90L, 80L, 140L), -1)
        }
    }

    fun triggerPatternPreview(pattern: HapticPattern, intensityPercent: Int) {
        val vib = vibrator ?: return
        if (!vib.hasVibrator() || pattern == HapticPattern.OFF || intensityPercent <= 0) {
            cancel()
            return
        }
        val maxAmp = ((intensityPercent.coerceIn(10, 100) / 100f) * 230).toInt().coerceIn(25, 255)
        val softAmp = (maxAmp * 0.55f).toInt().coerceIn(20, 255)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            when (pattern) {
                HapticPattern.OFF -> cancel()
                HapticPattern.SOFT -> vib.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 140, 260, 140), intArrayOf(0, softAmp, 0, softAmp), -1)
                )
                HapticPattern.DYNAMIC -> vib.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 70, 90, 90, 90, 120), intArrayOf(0, maxAmp, 0, softAmp, 0, maxAmp), -1)
                )
                HapticPattern.HEARTBEAT -> vib.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 80, 110, 110, 500, 80, 110, 110), intArrayOf(0, softAmp, 0, maxAmp, 0, softAmp, 0, maxAmp), -1)
                )
                HapticPattern.BREATHE -> vib.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 250, 200, 250), intArrayOf(0, softAmp, 0, softAmp), -1)
                )
            }
        } else {
            @Suppress("DEPRECATION")
            vib.vibrate(140L)
        }
    }

    fun cancel() {
        runCatching { vibrator?.cancel() }
    }
}
