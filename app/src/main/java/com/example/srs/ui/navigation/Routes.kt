package com.example.srs.ui.navigation

import com.example.srs.domain.utils.StudyMode

object Routes {
    const val DECKS = "decks"
    const val STUDY = "study/{deckId}/{mode}"
    const val CARDS = "cards?deckId={deckId}"
    const val EDITOR = "editor?noteId={noteId}&deckId={deckId}"
    const val DECK_SETTINGS = "deckSettings/{deckId}"
    const val STATS = "stats?deckId={deckId}"
    const val SETTINGS = "settings"
    const val HELP = "help"

    fun study(
        deckId: String,
        mode: StudyMode,
    ) = "study/$deckId/${mode.name}"

    fun cards(deckId: String) = if (deckId.isEmpty()) "cards" else "cards?deckId=$deckId"

    fun editor(
        noteId: String,
        deckId: String,
    ) = "editor?noteId=$noteId&deckId=$deckId"

    fun deckSettings(deckId: String) = "deckSettings/$deckId"

    fun stats(deckId: String) = if (deckId.isEmpty()) "stats" else "stats?deckId=$deckId"
}
