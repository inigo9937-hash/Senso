package com.example.engine

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class SpeechEngine(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isReady = false

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val esLocale = Locale.Builder().setLanguage("es").setRegion("ES").build()
            val result = tts?.setLanguage(esLocale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.language = Locale.getDefault()
            }
            tts?.setSpeechRate(0.92f)
            isReady = true
        }
    }

    fun speak(text: String): Boolean {
        if (!isReady || text.isBlank()) return false
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "nexo_tts_${System.currentTimeMillis()}")
        return true
    }

    fun stop() {
        runCatching { tts?.stop() }
    }

    fun release() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        isReady = false
    }
}
