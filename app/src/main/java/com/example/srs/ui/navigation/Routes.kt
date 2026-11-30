package com.example.srs.ui.navigation

import com.example.srs.domain.StudyMode

object Routes {
    const val DECKS = "decks"
    const val STUDY = "study/{deckId}/{mode}"
    const val CARDS = "cards?deckId={deckId}"
    const val EDITOR = "editor?noteId={noteId}&deckId={deckId}"
    const val DECK_SETTINGS = "deckSettings/{deckId}"
    const val STATS = "stats?deckId={deckId}"
    const val SETTINGS = "settings"
    const val HELP = "help"

    fun study(deckId: Long, mode: StudyMode) = "study/$deckId/${mode.name}"
    fun cards(deckId: Long = -1) = "cards?deckId=$deckId"
    fun editor(noteId: Long = -1, deckId: Long = -1) = "editor?noteId=$noteId&deckId=$deckId"
    fun deckSettings(deckId: Long) = "deckSettings/$deckId"
    fun stats(deckId: Long = -1) = "stats?deckId=$deckId"
}
