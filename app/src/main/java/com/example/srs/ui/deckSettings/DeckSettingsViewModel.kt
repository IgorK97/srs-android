package com.example.srs.ui.deckSettings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.srs.di.AppContainer
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.Lang
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DeckSettingsViewModel(
    private val c: AppContainer,
    private val deckId: String,
) : ViewModel() {
    val deck = MutableStateFlow<Deck?>(null)
    val languages: List<Lang> get() = c.languageProvider.languages

    init {
        viewModelScope.launch { deck.value = c.deckRepository.getDeck(deckId) }
    }

    // редактирование в памяти, сохранение ниже
    fun edit(transformDeck: (Deck) -> Deck) = deck.update { deck -> if (deck != null) transformDeck(deck) else null }

    fun save(onDone: () -> Unit) {
        val currentDeck = deck.value ?: return
        viewModelScope.launch {
            c.deckRepository.updateDeck(currentDeck)
        }
        onDone()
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

    fun generateIpaForAll(onDone: (Int) -> Unit) {
        val lang = deck.value?.language ?: return
        viewModelScope.launch {
            var n = 0
            c.noteRepository.getNotes(deckId).forEach { withCards ->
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
