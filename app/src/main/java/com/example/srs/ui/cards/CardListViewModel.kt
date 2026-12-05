@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.example.srs.ui.cards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.srs.di.AppContainer
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.NoteWithCards
import com.example.srs.domain.services.StudyQueue
import com.example.srs.domain.utils.CardState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class NoteFilter(
    val label: String,
) {
    ALL("Все"),
    NEW("Новые"),
    DUE("Повторить"),
    NO_IPA("Нет IPA"),
}

enum class NoteSort { ALPHA, DUE }

data class CardListUiState(
    val decks: List<Deck> = emptyList(),
    val deck: Deck? = null,
    val notes: List<NoteWithCards> = emptyList(),
    val total: Int = 0,
    val filter: NoteFilter = NoteFilter.ALL,
    val sort: NoteSort = NoteSort.ALPHA,
    val query: String = "",
    val searching: Boolean = false,
    val selected: Set<String> = emptySet(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class CardListViewModel(
    private val c: AppContainer,
    initialDeckId: String,
) : ViewModel() {
    private data class Params(
        val deckId: String,
        val filter: NoteFilter = NoteFilter.ALL,
        val sort: NoteSort = NoteSort.ALPHA,
        val query: String = "",
        val searching: Boolean = false,
        val selected: Set<String> = emptySet(),
    )

    private val params = MutableStateFlow(Params(initialDeckId))

    val state: StateFlow<CardListUiState> =
        combine(
            c.deckRepository.observeDecks().map { list -> list.map { it.deck } },
            params,
        ) { decks, p -> decks to p }
            .flatMapLatest { (decks, p) ->
                val deck = decks.firstOrNull { it.id.contentEquals(p.deckId) } ?: decks.firstOrNull()
                if (deck == null) {
                    flowOf(CardListUiState(decks = decks))
                } else {
                    c.noteRepository.observeNotes(deck.id).map { all -> build(decks, deck, all, p) }
                }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CardListUiState())

    private fun build(
        decks: List<Deck>,
        deck: Deck,
        all: List<NoteWithCards>,
        p: Params,
    ): CardListUiState {
        var cutoff = StudyQueue.endOfDay(System.currentTimeMillis())
        val filtered =
            all
                .filter {
                    when (p.filter) {
                        NoteFilter.ALL -> true
                        NoteFilter.NEW -> it.hasNew
                        NoteFilter.DUE -> it.hasDue(cutoff)
                        NoteFilter.NO_IPA -> deck.isLanguage && it.note.ipa.isBlank()
                    }
                }.filter {
                    p.query.isBlank() ||
                        it.note.front.contains(p.query, ignoreCase = true) ||
                        it.note.back.contains(p.query, ignoreCase = true)
                }
        val sorted =
            when (p.sort) {
                NoteSort.ALPHA -> filtered.sortedBy { it.note.front.lowercase() }
                NoteSort.DUE -> filtered.sortedBy { it.summary?.takeIf { card -> card.state != CardState.NEW }?.dueAt ?: Long.MIN_VALUE }
            }
        return CardListUiState(
            decks = decks,
            deck = deck,
            notes = sorted,
            total = all.size,
            filter = p.filter,
            sort = p.sort,
            query = p.query,
            searching = p.searching,
            selected = p.selected,
        )
    }

    fun setDeck(id: String) = params.update { it.copy(deckId = id, selected = emptySet(), query = "") }

    fun setFilter(f: NoteFilter) = params.update { it.copy(filter = f) }

    fun toggleSort() =
        params.update {
            it.copy(sort = if (it.sort == NoteSort.ALPHA) NoteSort.DUE else NoteSort.ALPHA)
        }

    fun setQuery(q: String) = params.update { it.copy(query = q) }

    fun setSearching(on: Boolean) = params.update { it.copy(searching = on, query = if (on) it.query else "") }

    fun clearSelection() = params.update { it.copy(selected = emptySet()) }

    fun toggleSelect(id: String) =
        params.update {
            it.copy(selected = if (id in it.selected) it.selected - id else it.selected + id)
        }

    fun deleteSelected() {
        val ids = params.value.selected
        viewModelScope.launch {
//            val byteArrayIds = ids.map { it.toByteArray() }.toSet()
            c.noteRepository.delete(ids)
            clearSelection()
        }
    }

    fun moveSelected(deckId: String) {
        val ids = params.value.selected
        viewModelScope.launch {
//            val byteArrayIds = ids.map { it.toByteArray() }.toSet()
            c.noteRepository.move(ids, deckId)
            clearSelection()
        }
    }

    fun rescheduleSelected() {
        val ids = params.value.selected
        viewModelScope.launch {
//            val byteArrayIds = ids.map { it.toByteArray() }.toSet()
            c.cardRepository.rescheduleNotesToNow(ids)
            clearSelection()
        }
    }

    fun generateIpaForSelected() {
        val ids = params.value.selected
        val lang = state.value.deck?.language ?: return
        viewModelScope.launch {
            ids.forEach { id ->
//                val byteId = id.toByteArray()
                val note = c.noteRepository.getNote(id) ?: return@forEach
                c.noteRepository.update(note.copy(ipa = c.ipaGenerator.generate(note.front, lang)))
            }
            clearSelection()
        }
    }
}
