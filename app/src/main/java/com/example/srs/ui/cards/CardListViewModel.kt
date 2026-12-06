@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.example.srs.ui.cards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.srs.di.AppContainer
import com.example.srs.domain.models.Card
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.Note
import com.example.srs.domain.models.NoteWithCards
import com.example.srs.domain.services.StudyQueue
import com.example.srs.domain.utils.CardState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.Collator
import java.util.Collections.list

enum class NoteFilter(
    val label: String,
) {
    ALL("Все"),
    NEW("Новые"),
    DUE("Повторить"),
    NO_IPA("Нет IPA"),
}

// enum class NoteSort { ALPHA, DUE }

enum class CardSortField(
    val label: String,
) {
    TEXT("По тексту"),
    CREATED("По дате создания"),
    DUE("По дате повторения"),
}

data class CardSort(
    val field: CardSortField = CardSortField.TEXT,
    val ascending: Boolean = true,
)

data class CardItem(
    val note: Note,
    val card: Card,
    val cardsInNote: Int,
)

data class CardListUiState(
    val decks: List<Deck> = emptyList(),
    val deck: Deck? = null,
    val items: List<CardItem> = emptyList(),
    val total: Int = 0,
    val totalCards: Int = 0,
    val filter: NoteFilter = NoteFilter.ALL,
    val sort: CardSort = CardSort(),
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
        val sort: CardSort = CardSort(),
        val query: String = "",
        val searching: Boolean = false,
        val selected: Set<String> = emptySet(),
    )

    private class Source(
        val decks: List<Deck>,
        val deck: Deck?,
        val all: List<NoteWithCards>,
    )

    private val params = MutableStateFlow(Params(initialDeckId))

    private val source: Flow<Source> =
        combine(
            c.deckRepository
                .observeDecks()
                .map { list -> list.map { it.deck } }
                .distinctUntilChanged(),
            params.map { it.deckId }.distinctUntilChanged(),
            c.settingsRepository.lastStudiedDeckId,
        )
            { decks, chosenId, lastStudiedId ->
                decks to
                    (
                        decks.firstOrNull { it.id == chosenId }
                            ?: decks.firstOrNull { it.id == lastStudiedId }
                            ?: decks.firstOrNull()
                    )
            }.distinctUntilChanged().flatMapLatest { (decks, deck) ->
                if (deck == null) {
                    flowOf(Source(decks, null, emptyList()))
                } else {
                    c.noteRepository.observeNotes(deck.id).map { Source(decks, deck, it) }
                }
            }

    val state: StateFlow<CardListUiState> =
        combine(source, params) { src, p -> build(src, p) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CardListUiState())

    private fun build(
//        decks: List<Deck>,
//        deck: Deck,
//        all: List<NoteWithCards>,
        src: Source,
        p: Params,
    ): CardListUiState {
//        var cutoff = StudyQueue.endOfDay(System.currentTimeMillis())
        val deck = src.deck ?: return CardListUiState(decks = src.decks)
        val cutoff = StudyQueue.endOfDay(System.currentTimeMillis())
        val items =
            src.all.flatMap { nwc ->
                nwc.cards.map { CardItem(nwc.note, it, nwc.cards.size) }
            }
        val filtered =
            items
                .filter {
                    when (p.filter) {
                        NoteFilter.ALL -> true

                        //                        NoteFilter.NEW -> it.hasNew
//                        NoteFilter.DUE -> it.hasDue(cutoff)
                        NoteFilter.NEW -> it.card.state == CardState.NEW

                        NoteFilter.DUE -> it.card.state != CardState.NEW && (it.card.dueAt ?: 0L) <= cutoff

                        NoteFilter.NO_IPA -> deck.isLanguage && it.note.ipa.isBlank()
                    }
                }.filter {
                    p.query.isBlank() ||
                        it.note.front.contains(p.query, ignoreCase = true) ||
                        it.note.back.contains(p.query, ignoreCase = true)
                }
//        val sorted =
//            when (p.sort) {
//                NoteSort.ALPHA -> filtered.sortedBy { it.note.front.lowercase() }
//                NoteSort.DUE -> filtered.sortedBy { it.summary?.takeIf { card -> card.state != CardState.NEW }?.dueAt ?: Long.MIN_VALUE }
//            }
        return CardListUiState(
            decks = src.decks,
            deck = deck,
//            notes = sorted,
//            total = all.size,
            items = filtered.sortedWith(comparator(p.sort)),
            total = src.all.size,
            totalCards = items.size,
            filter = p.filter,
            sort = p.sort,
            query = p.query,
            searching = p.searching,
            selected = p.selected,
        )
    }

    fun setDeck(id: String) = params.update { it.copy(deckId = id, selected = emptySet(), query = "") }

    fun setFilter(f: NoteFilter) = params.update { it.copy(filter = f) }

    fun setSort(field: CardSortField) =
        params.update {
            it.copy(
                sort =
                    if (it.sort.field == field) {
                        it.sort.copy(ascending = !it.sort.ascending)
                    } else {
                        CardSort(field, ascending = true)
                    },
            )
        }

    fun setQuery(q: String) = params.update { it.copy(query = q) }

    fun setSearching(on: Boolean) = params.update { it.copy(searching = on, query = if (on) it.query else "") }

    fun clearSelection() = params.update { it.copy(selected = emptySet()) }

    fun toggleSelect(id: String) =
        params.update {
            it.copy(selected = if (id in it.selected) it.selected - id else it.selected + id)
        }

    fun selectAllVisible() = params.update { p -> p.copy(selected = p.selected + state.value.items.map { it.note.id }) }

    fun deleteSelected() {
        val ids = params.value.selected
        viewModelScope.launch {
            c.noteRepository.delete(ids)
            clearSelection()
        }
    }

    fun moveSelected(deckId: String) {
        val ids = params.value.selected
        viewModelScope.launch {
            c.noteRepository.move(ids, deckId)
            clearSelection()
        }
    }

    fun rescheduleSelected() {
        val ids = params.value.selected
        viewModelScope.launch {
            c.cardRepository.rescheduleNotesToNow(ids)
            clearSelection()
        }
    }

    fun generateIpaForSelected() {
        val ids = params.value.selected
        val lang = state.value.deck?.language ?: return
        viewModelScope.launch {
            ids.forEach { id ->
                val note = c.noteRepository.getNote(id) ?: return@forEach
                c.noteRepository.update(note.copy(ipa = c.ipaGenerator.generate(note.front, lang)))
            }
            clearSelection()
        }
    }

    private companion object {
        val collator: Collator = Collator.getInstance().apply { strength = Collator.SECONDARY }

        fun compareDue(
            a: CardItem,
            b: CardItem,
            ascending: Boolean,
        ): Int {
            val x = a.dueOrNull()
            val y = b.dueOrNull()
            return when {
                x == null && y == null -> 0
                x == null -> 1
                y == null -> -1
                ascending -> x.compareTo(y)
                else -> y.compareTo(x)
            }
        }

        fun CardItem.dueOrNull(): Long? = if (card.state == CardState.NEW) null else card.dueAt

        fun comparator(sort: CardSort): Comparator<CardItem> {
            val byNote = compareBy<CardItem>({ "it.note.id" }, { it.card.ordinal })
            val primary: Comparator<CardItem> =
                when (sort.field) {
                    CardSortField.TEXT -> Comparator { a, b -> collator.compare(a.note.front, b.note.front) }
                    CardSortField.CREATED -> compareBy { it.note.createdAt }
                    CardSortField.DUE -> Comparator { a, b -> compareDue(a, b, sort.ascending) }
                }
            val directed = if (sort.ascending || sort.field == CardSortField.DUE) primary else primary.reversed()
            return directed.then(byNote)
        }
    }
}
