package com.repforge.app.sensor

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * 100% offline TextToSpeech voice coach calling out reps, halfway cue, target reached,
 * and rest-timer countdown ("3, 2, 1, go!"). Gracefully no-ops if TTS engine is absent.
 */
class OfflineVoiceCoach(context: Context) {

    private var tts: TextToSpeech? = null
    private var ready: Boolean = false

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val result = tts?.setLanguage(Locale.US)
                    ready = result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED
                    tts?.setSpeechRate(1.08f)
                }
            }
        }
    }

    fun speak(text: String, flush: Boolean = true) {
        if (!ready) return
        runCatching {
            val mode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            tts?.speak(text, mode, null, "rf_${System.nanoTime()}")
        }
    }

    fun announceRep(count: Int, target: Int) {
        when {
            count == target && target > 0 -> speak("$count. Target reached!", flush = true)
            target >= 6 && count == target / 2 -> speak("$count. Halfway!", flush = true)
            else -> speak("$count", flush = true)
        }
    }

    fun announceCountdown(secondsLeft: Int) {
        when (secondsLeft) {
            3, 2, 1 -> speak("$secondsLeft", flush = true)
            0 -> speak("Go!", flush = true)
        }
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        ready = false
    }
}
