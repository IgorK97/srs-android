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

    private fun query(vararg p: Pair<String, String>) = p.filter { it.second.isNotEmpty() }.joinToString("&") { "${it.first}=${it.second}" }

    fun study(
        deckId: String,
        mode: StudyMode,
    ) = "study/$deckId/${mode.name}"

    fun cards(deckId: String) = "cards?" + query("deckId" to deckId) // инфиксная функция, создающая Pair

    fun editor(
        noteId: String,
        deckId: String,
    ) = "editor?" + query("noteId" to noteId, "deckId" to deckId)

    fun deckSettings(deckId: String) = "deckSettings/$deckId"

    fun stats(deckId: String) = "stats?" + query("deckId" to deckId)
}
