@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.example.srs.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.srs.di.AppContainer
import com.example.srs.domain.*
import com.example.srs.domain.ipa.IpaSymbols
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.Lang
import com.example.srs.domain.models.Note
import com.example.srs.domain.utils.DeckType
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SaveOutcome { INVALID, ADDED, UPDATED }

data class EditorUiState(
    val loading: Boolean = true,
    val isNew: Boolean = true,
    val deck: Deck? = null,
    val decks: List<Deck> = emptyList(),
    val front: String = "",
    val ipa: String = "",
    val back: String = "",
    val ipaEditable: Boolean = false,
    val ipaCursor: Int = 0,
) {
    val showIpa: Boolean get() = deck?.isLanguage == true && deck.configuration.ipaEnabled
}

class NoteEditorViewModel(
    private val c: AppContainer,
    private val noteId: String,
    private val deckId: String,
) : ViewModel() {
    private val _state = MutableStateFlow(EditorUiState())
    val state: StateFlow<EditorUiState> = _state.asStateFlow()

    val languages: List<Lang> get() = c.languageProvider.languages

    private var existing: Note? = null
    private var ipaJob: Job? = null

    init {
        viewModelScope.launch {
            val decks =
                c.deckRepository
                    .observeDecks()
                    .first()
                    .map { it.deck }
            val note = if (noteId.isNotEmpty()) c.noteRepository.getNote(noteId) else null
            existing = note
            val deck = decks.firstOrNull { it.id.contentEquals((note?.deckId ?: deckId)) } ?: decks.firstOrNull()
            _state.value =
                EditorUiState(
                    loading = false,
                    isNew = note == null,
                    deck = deck,
                    decks = decks,
                    front = note?.front.orEmpty(),
                    ipa = note?.ipa.orEmpty(),
                    back = note?.back.orEmpty(),
                )
        }
    }

    fun onFront(text: String) {
        _state.update { it.copy(front = text) }
        scheduleIpa()
    }

    fun onBack(text: String) = _state.update { it.copy(back = text) }

    fun onIpa(text: String) = _state.update { it.copy(ipa = text) }

    fun startIpaEdit() {
        ipaJob?.cancel()
        _state.update { it.copy(ipaEditable = true, ipaCursor = IpaSymbols.strip(it.ipa).length) }
    }

    fun stopIpaEdit(): Unit = _state.update { if (it.ipaEditable) it.copy(ipaEditable = false) else it }

    fun ipaSetCursor(position: Int): Unit = _state.update { it.copy(ipaCursor = position.coerceIn(0, IpaSymbols.strip(it.ipa).length)) }

    fun ipaInsert(symbol: String): Unit =
        _state.update { st ->
            val inner = IpaSymbols.strip(st.ipa)
            val pos = st.ipaCursor.coerceIn(0, inner.length)
            val updated = inner.substring(0, pos) + symbol + inner.substring(pos)
            st.copy(ipa = IpaSymbols.wrap(updated), ipaCursor = pos + symbol.length)
        }

    fun ipaBackspace() =
        _state.update { st ->
            val inner = IpaSymbols.strip(st.ipa)
            val pos = st.ipaCursor.coerceIn(0, inner.length)
            if (pos == 0) {
                st
            } else {
                st.copy(ipa = IpaSymbols.wrap(inner.removeRange(pos - 1, pos)), ipaCursor = pos - 1)
            }
        }

    fun selectDeck(deck: Deck) {
        _state.update { it.copy(deck = deck) }
        scheduleIpa()
    }

    fun createDeck(
        name: String,
        type: DeckType,
        lang: Lang?,
    ) {
        viewModelScope.launch {
            val id = c.deckRepository.createDeck(name, type, lang)
            val deck = c.deckRepository.getDeck(id) ?: return@launch
            _state.update { it.copy(deck = deck, decks = it.decks + deck) }
        }
    }

    private fun scheduleIpa() {
        ipaJob?.cancel()
        val st = _state.value
        val deck = st.deck ?: return
        val lang = deck.language ?: return
        if (!deck.isLanguage || !deck.configuration.ipaEnabled || st.ipaEditable) return
        if (st.front.isBlank()) {
            _state.update { it.copy(ipa = "") }
            return
        }
        val text = st.front
        ipaJob =
            viewModelScope.launch {
                delay(400)
                val ipa = c.ipaGenerator.generate(text, lang)
                _state.update { it.copy(ipa = ipa) }
            }
    }

    fun regenerateIpa() {
        val st = _state.value
        val lang = st.deck?.language ?: return
        if (st.front.isBlank()) return
        viewModelScope.launch {
            val ipa = c.ipaGenerator.generate(st.front, lang)
            _state.update { it.copy(ipa = ipa, ipaEditable = false) }
        }
    }

    fun speak() {
        val st = _state.value
        c.speechPlayer.speak(st.front, st.deck?.language)
    }

    fun clear() = _state.update { it.copy(front = "", back = "", ipa = "", ipaEditable = false) }

    private var saving = false

    fun save(onDone: (SaveOutcome) -> Unit) {
        if (saving) return
        val st = _state.value
        val deck = st.deck ?: return onDone(SaveOutcome.INVALID)
        if (st.front.isBlank() || st.back.isBlank()) return onDone(SaveOutcome.INVALID)
        saving = true
        viewModelScope.launch {
            try {
                val base = existing
                val note =
                    (base ?: Note(deckId = deck.id, front = "", back = "")).copy(
                        deckId = deck.id,
                        front = st.front.trim(),
                        back = st.back.trim(),
                        ipa = if (deck.isLanguage) IpaSymbols.wrap(IpaSymbols.sanitize(IpaSymbols.strip(st.ipa))) else "",
                    )
                if (base == null) {
                    c.noteRepository.create(note)
                    clear()
                    onDone(SaveOutcome.ADDED)
                } else {
                    c.noteRepository.update(note)
                    onDone(SaveOutcome.UPDATED)
                }
            } finally {
                saving = false
            }
        }
    }
}
