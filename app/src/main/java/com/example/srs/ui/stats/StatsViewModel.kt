package com.example.srs.ui.stats

import androidx.lifecycle.ViewModel
import com.example.srs.di.AppContainer
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.DeckStats
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

data class StatsUiState(
    val decks: List<Deck> = emptyList(),
    val deck: Deck? = null,
    val stats: DeckStats? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModel(
    private val c: AppContainer,
    initialDeckId: String,
) : ViewModel() {
    private val deckId = MutableStateFlow(initialDeckId)

    val state: Flow<StatsUiState> =
        flow {
            val decks =
                c.deckRepository
                    .getDecks()
                    .first()
                    .map { it.deck }
            emitAll(
                deckId.flatMapLatest { id ->
                    val deck = decks.firstOrNull { it.id == id } ?: decks.firstOrNull()
                    if (deck == null) {
                        flowOf(StatsUiState(decks = decks))
                    } else {
                        c.statsRepository.observe(deck.id).map { stats -> StatsUiState(decks, deck, stats) }
                    }
                },
            )
        }

    fun setDeck(id: String) {
        deckId.value = id
    }
}
