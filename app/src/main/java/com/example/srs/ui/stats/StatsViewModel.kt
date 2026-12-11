package com.example.srs.ui.stats

import androidx.lifecycle.ViewModel
import com.example.srs.di.AppContainer
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.DeckStats
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

data class StatsUiState(
    val decks: List<Deck> = emptyList(),
    val deck: Deck? = null,
    val stats: DeckStats? = null,
    val range: StatsRange = StatsRange.MONTH,
)

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModel(
    private val c: AppContainer,
    initialDeckId: String,
) : ViewModel() {
    private val deckId = MutableStateFlow(initialDeckId)
    private val range = MutableStateFlow(StatsRange.MONTH)

    val state: Flow<StatsUiState> =
        combine(
            c.deckRepository.getDecks().map { l -> l.map { it.deck } },
            deckId,
            range,
        ) { decks, id, r -> Triple(decks, id, r) }
            .flatMapLatest { (decks, id, r) ->
                val deck = decks.firstOrNull { it.id == id } ?: decks.firstOrNull()
                if (deck == null) {
                    flowOf(StatsUiState(decks = decks, range = r)) // только из-за того, что ожидается тип Flow
                } else {
                    c.statsRepository.observe(deck.id).map { StatsUiState(decks, deck, it, r) }
                }
            }

    fun setDeck(id: String) {
        deckId.value = id
    }

    fun setRange(r: StatsRange) {
        range.value = r
    }
}
