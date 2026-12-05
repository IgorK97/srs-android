package com.example.srs.data.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import com.example.srs.domain.contracts.speech.SpeechPlayer
import com.example.srs.domain.models.Lang
import java.util.Locale

/** Озвучка системным TextToSpeech (работает по-настоящему). */
class AndroidSpeechPlayer(
    context: Context,
) : SpeechPlayer {
    private var ready = false
    private val tts =
        TextToSpeech(context.applicationContext) { status ->
            ready = status == TextToSpeech.SUCCESS
        }

    override fun speak(
        text: String,
        lang: Lang?,
    ) {
        if (!ready || text.isBlank()) return
        if (lang != null) tts.language = Locale.forLanguageTag(lang.tag)
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "srs-utterance")
    }
}
