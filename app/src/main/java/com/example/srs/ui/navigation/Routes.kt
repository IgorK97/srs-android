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

    private fun query(vararg p: Pair<String, ByteArray>) =
        p.filter { it.second.isNotEmpty() }.joinToString("&") { "${it.first}=${it.second.toRouteId()}" }

    fun study(
        deckId: ByteArray,
        mode: StudyMode,
    ) = "study/${deckId.toRouteId()}/${mode.name}"

    fun cards(deckId: ByteArray) = "cards?" + query("deckId" to deckId)

    fun editor(
        noteId: ByteArray,
        deckId: ByteArray,
    ) = "editor?" + query("noteId" to noteId, "deckId" to deckId)

    fun deckSettings(deckId: ByteArray) = "deckSettings/${deckId.toRouteId()}"

    fun stats(deckId: ByteArray) = "stats?" + query("deckId" to deckId)
}
