package com.example.srs.ui.cards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.srs.di.AppContainer
import com.example.srs.domain.models.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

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

data class SearchParams(
    val deckId: String,
    val filter: NoteFilter = NoteFilter.ALL,
    val sort: CardSort = CardSort(),
    val query: String = "",
)

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class CardListViewModel(
    private val c: AppContainer,
    initialDeckId: String,
) : ViewModel() {
    private val deckId = MutableStateFlow(initialDeckId)
    private val filter = MutableStateFlow(NoteFilter.ALL)
    private val sort = MutableStateFlow(CardSort())
    private val query = MutableStateFlow("")
    private val searching = MutableStateFlow(false)
    private val selected = MutableStateFlow(emptySet<String>())

    private val debouncedQuery =
        query
            .map { it.trim() }
            .debounce { 300 }
            .distinctUntilChanged()

    private val request: Flow<SearchParams> =
        combine(deckId, filter, sort, debouncedQuery)
        { dId, filter, sort, debQuery -> SearchParams(dId, filter, sort, debQuery) }

    private val decks: Flow<List<Deck>> =
        c.deckRepository.getDecks().map { list -> list.map { it.deck } }

    private val content: Flow<CardListUiState> =
        combine(decks, c.settingsRepository.lastStudiedDeckId, request) { decks, lastId, p ->
            Triple(decks, lastId, p)
        }.flatMapLatest { (decks, lastId, p) ->
            val deck =
                decks.firstOrNull { it.id == p.deckId }
                    ?: decks.firstOrNull { it.id == lastId }
                    ?: decks.firstOrNull()

            if (deck == null) {
                flowOf(CardListUiState(decks = decks))
            } else {
                c.noteRepository
                    .observeCardList(deck.id, p.filter, p.sort, p.query)
                    .map { list ->
                        CardListUiState(
                            decks = decks,
                            deck = deck,
                            items = list.items,
                            total = list.notes,
                            totalCards = list.cards,
                            filter = p.filter,
                            sort = p.sort,
                        )
                    }
            }
        }

    val state: StateFlow<CardListUiState> =
        combine(content, selected, searching, query) { data, sel, isSearching, q ->
            data.copy(selected = sel, searching = isSearching, query = q)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CardListUiState(),
        )

    fun setDeck(id: String) {
        deckId.value = id
        query.value = ""
        selected.value = emptySet()
    }

    fun setFilter(f: NoteFilter) {
        filter.value = f
    }

    fun setSort(field: CardSortField) =
        sort.update { cur ->
            if (cur.field == field) {
                cur.copy(ascending = !cur.ascending)
            } else {
                CardSort(field, ascending = true)
            }
        }

    fun setQuery(q: String) {
        query.value = q
    }

    fun setSearching(on: Boolean) {
        searching.value = on
        if (!on) query.value = ""
    }

    fun clearSelection() {
        selected.value = emptySet()
    }

    fun toggleSelect(id: String) = selected.update { if (id in it) it - id else it + id }

    fun selectAllVisible() = selected.update { it + state.value.items.map { item -> item.note.id } }

    fun deleteSelected() {
        val ids = selected.value
        viewModelScope.launch {
            c.noteRepository.delete(ids)
            clearSelection()
        }
    }

    fun moveSelected(deckId: String) {
        val ids = selected.value
        viewModelScope.launch {
            c.noteRepository.move(ids, deckId)
            clearSelection()
        }
    }

    fun generateIpaForSelected() {
        val ids = selected.value
        val lang = state.value.deck?.language ?: return
        viewModelScope.launch {
            ids.forEach { id ->
                val note = c.noteRepository.getNote(id) ?: return@forEach
                val ipa = c.ipaGenerator.generate(note.front, lang)
                c.noteRepository.update(note.copy(ipa = ipa))
            }
            clearSelection()
        }
    }
}
