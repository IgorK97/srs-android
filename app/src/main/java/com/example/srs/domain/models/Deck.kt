package com.example.srs.domain.models

import com.example.srs.domain.utils.DeckType
import com.example.srs.domain.utils.NO_ID
import com.example.srs.domain.utils.StudyMode

data class Deck(
    val id: String = NO_ID,
    val name: String,
    val type: DeckType = DeckType.REGULAR,
    val language: Lang? = null, // потом внешний ключ сделать
    val studyMode: StudyMode = StudyMode.NORMAL,
    val configuration: DeckConfiguration = DeckConfiguration(),
) {
    val isLanguage: Boolean get() = type == DeckType.LANGUAGE && language != null
}
