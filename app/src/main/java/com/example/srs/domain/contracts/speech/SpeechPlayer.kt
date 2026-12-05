package com.example.srs.domain.contracts.speech

import com.example.srs.domain.models.Lang

interface SpeechPlayer {
    fun speak(
        text: String,
        lang: Lang?,
    )
}
