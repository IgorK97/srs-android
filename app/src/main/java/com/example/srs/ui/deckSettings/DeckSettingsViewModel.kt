@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.example.srs.ui.deckSettings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.srs.di.AppContainer
import com.example.srs.domain.*
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.Lang
import com.example.srs.domain.utils.DeckType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DeckSettingsViewModel(
    private val c: AppContainer,
    private val deckId: String,
) : ViewModel() {
    private val _deck = MutableStateFlow<Deck?>(null)
    val deck: StateFlow<Deck?> = _deck.asStateFlow()
    val languages: List<Lang> get() = c.languageProvider.languages

    init {
        viewModelScope.launch { _deck.value = c.deckRepository.getDeck(deckId) }
    }

    fun edit(transform: (Deck) -> Deck) = _deck.update { it?.let(transform) }

    fun setType(type: DeckType) =
        edit {
            it.copy(type = type, language = it.language ?: if (type == DeckType.LANGUAGE) languages.firstOrNull() else null)
        }

    fun save(onDone: () -> Unit) {
        viewModelScope.launch {
            _deck.value?.let { c.deckRepository.updateDeck(it) }
            onDone()
        }
    }

    fun resetProgress() {
        viewModelScope.launch { c.deckRepository.resetProgress(deckId) }
    }

    fun delete(onDone: () -> Unit) {
        viewModelScope.launch {
            c.deckRepository.deleteDeck(deckId)
            onDone()
        }
    }

    /** Создаёт IPA для всех карточек колоды, где он пуст. Возвращает число обновлённых. */
    fun generateIpaForAll(onDone: (Int) -> Unit) {
        val lang = _deck.value?.language ?: return
        viewModelScope.launch {
            var n = 0
            c.noteRepository.observeNotes(deckId).first().forEach { withCards ->
                val note = withCards.note
                if (note.ipa.isBlank()) {
                    c.noteRepository.update(note.copy(ipa = c.ipaGenerator.generate(note.front, lang)))
                    n++
                }
            }
            onDone(n)
        }
    }
}
