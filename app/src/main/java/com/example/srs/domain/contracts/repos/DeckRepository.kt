package com.example.srs.domain.contracts.repos

import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.DeckWithCounts
import com.example.srs.domain.models.Lang
import com.example.srs.domain.utils.DeckType
import kotlinx.coroutines.flow.Flow

interface DeckRepository {
    fun observeDecks(): Flow<List<DeckWithCounts>>

    fun observeDeck(id: String): Flow<Deck?>

    suspend fun getDeck(id: String): Deck?

    suspend fun createDeck(
        name: String,
        type: DeckType,
        language: Lang?,
    ): String

    suspend fun updateDeck(deck: Deck)

    suspend fun deleteDeck(id: String)

    suspend fun resetProgress(id: String)
}
