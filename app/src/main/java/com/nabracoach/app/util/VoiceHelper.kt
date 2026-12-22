package com.nabracoach.app.util

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class VoiceHelper(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            isReady = status == TextToSpeech.SUCCESS
        }
    }

    fun speak(
        text: String,
        accent: String = "US",
        rate: Float = 0.95f
    ) {
        if (!isReady || text.isBlank()) return
        val locale = if (accent == "UK") Locale.UK else Locale.US
        tts?.language = locale
        tts?.setSpeechRate(rate.coerceIn(0.6f, 1.3f))
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "nabra_${System.currentTimeMillis()}")
    }

    fun stop() {
        tts?.stop()
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
