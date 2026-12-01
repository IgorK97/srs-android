@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.example.srs.ui.decks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.srs.di.AppContainer
import com.example.srs.domain.*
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
