package com.repforge.app.sensor

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Provides crisp offline haptic and synthesized sound feedback with zero external audio assets.
 */
class FeedbackHelper(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vm?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private var toneGenerator: ToneGenerator? = runCatching {
        ToneGenerator(AudioManager.STREAM_MUSIC, 55)
    }.getOrNull()

    fun repTick(haptics: Boolean, sound: Boolean) {
        if (haptics) vibrate(22L, VibrationEffect.DEFAULT_AMPLITUDE)
        if (sound) playTone(ToneGenerator.TONE_PROP_BEEP, 45)
    }

    fun undoTick(haptics: Boolean) {
        if (haptics) vibrate(16L, 110)
    }

    fun setComplete(haptics: Boolean, sound: Boolean) {
        if (haptics) {
            runCatching {
                vibrator?.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 45, 50, 75), -1)
                )
            }
        }
        if (sound) playTone(ToneGenerator.TONE_PROP_ACK, 160)
    }

    fun celebration(haptics: Boolean, sound: Boolean) {
        if (haptics) {
            runCatching {
                vibrator?.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 60, 40, 60, 40, 120), -1)
                )
            }
        }
        if (sound) playTone(ToneGenerator.TONE_PROP_BEEP2, 240)
    }

    /** Heavy metallic thud for the Badge Stamp Slam unlock animation. */
    fun stampSlam(haptics: Boolean, sound: Boolean) {
        if (haptics) {
            runCatching {
                vibrator?.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 90, 30, 50), -1)
                )
            }
        }
        if (sound) playTone(ToneGenerator.TONE_DTMF_0, 110)
    }

    /** Low/high offline tone cues for Bring Sally Up (DOWN hold vs UP lockout). */
    fun sallyCue(isDown: Boolean, haptics: Boolean, sound: Boolean) {
        if (haptics) vibrate(if (isDown) 45L else 28L, VibrationEffect.DEFAULT_AMPLITUDE)
        if (sound) playTone(if (isDown) ToneGenerator.TONE_DTMF_1 else ToneGenerator.TONE_DTMF_9, 130)
    }

    /** Crisp offline metronome tick-tock pacer (40-100 BPM). */
    fun metronomeTick(accentBeat: Boolean, sound: Boolean) {
        if (sound) playTone(if (accentBeat) ToneGenerator.TONE_PROP_BEEP else ToneGenerator.TONE_DTMF_2, 28)
    }

    private fun vibrate(durationMs: Long, amplitude: Int) {
        runCatching {
            vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
        }
    }

    private fun playTone(tone: Int, durationMs: Int) {
        runCatching {
            toneGenerator?.startTone(tone, durationMs)
        }
    }

    fun release() {
        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }
}
