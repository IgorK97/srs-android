@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.example.srs.ui.decks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.srs.di.AppContainer
import com.example.srs.domain.*
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.DeckWithCounts
import com.example.srs.domain.models.Lang
import com.example.srs.domain.utils.DeckType
import com.example.srs.domain.utils.StudyMode
import com.example.srs.domain.utils.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DecksViewModel(
    private val c: AppContainer,
) : ViewModel() {
    val decks: StateFlow<List<DeckWithCounts>> =
        c.deckRepository
            .observeDecks()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val themeMode: StateFlow<ThemeMode> =
        c.settingsRepository.themeMode
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.SYSTEM)

    val languages: List<Lang> get() = c.languageProvider.languages

    fun createDeck(
        name: String,
        type: DeckType,
        language: Lang?,
    ) {
        viewModelScope.launch { c.deckRepository.createDeck(name, type, language) }
    }

    fun renameDeck(
        deck: Deck,
        name: String,
    ) {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || trimmed == deck.name) return
        viewModelScope.launch { c.deckRepository.updateDeck(deck.copy(name = trimmed)) }
    }

    fun deleteDeck(id: String) {
        viewModelScope.launch { c.deckRepository.deleteDeck(id) }
    }

    fun setStudyMode(
        deck: Deck,
        mode: StudyMode,
    ) {
        viewModelScope.launch { c.deckRepository.updateDeck(deck.copy(studyMode = mode)) }
    }

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch { c.settingsRepository.setThemeMode(mode) }
    }
}
