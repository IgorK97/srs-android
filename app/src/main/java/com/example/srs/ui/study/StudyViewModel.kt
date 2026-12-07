@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.example.srs.ui.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.srs.di.AppContainer
import com.example.srs.domain.*
import com.example.srs.domain.models.Card
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.DeckCounts
import com.example.srs.domain.models.Note
import com.example.srs.domain.models.PronunciationResult
import com.example.srs.domain.models.StudyCard
import com.example.srs.domain.services.StudyQueue
import com.example.srs.domain.utils.Rating
import com.example.srs.domain.utils.StudyMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StudyUiState(
    val deck: Deck? = null,
    val mode: StudyMode = StudyMode.PLAIN,
    val loading: Boolean = true,
    val current: StudyCard? = null,
    val counts: DeckCounts = DeckCounts(0, 0, 0),
    val answerShown: Boolean = false,
    val intervals: Map<Rating, Long> = emptyMap(),
    val canUndo: Boolean = false,
) {
    val finished: Boolean get() = !loading && current == null
    val showIpa: Boolean
        get() = mode == StudyMode.TRANSCRIPTION && deck?.isLanguage == true && deck.configuration.ipaEnabled
    val canSpeak: Boolean get() = deck?.isLanguage == true && deck.configuration.ttsEnabled
}

class StudyViewModel(
    private val c: AppContainer,
    private val deckId: String,
    mode: StudyMode,
) : ViewModel() {
    private val _state = MutableStateFlow(StudyUiState(mode = mode))
    val state: StateFlow<StudyUiState> = _state.asStateFlow()

    private val queue = ArrayDeque<StudyCard>()

    private class Answered(
        val before: Card,
        val logId: String,
    )

    private val history = ArrayDeque<Answered>()
    private var shownAt = System.currentTimeMillis()
    private var busy = false
    private var lastDeckSaved = false

    init {
        viewModelScope.launch {
            val deck = c.deckRepository.getDeck(deckId)
            if (deck == null) {
                _state.update { it.copy(loading = false) }
                return@launch
            }
            queue.addAll(c.cardRepository.getStudyQueue(deckId, System.currentTimeMillis()))
            _state.update {
                it.copy(deck = deck, mode = if (deck.isLanguage) it.mode else StudyMode.PLAIN)
            }
            publish()
        }
    }

    private fun publish() {
        shownAt = System.currentTimeMillis()
        _state.update {
            it.copy(
                loading = false,
                current = queue.firstOrNull(),
                counts = StudyQueue.counts(queue.map { q -> q.card }),
                answerShown = false,
                intervals = emptyMap(),
                canUndo = history.isNotEmpty(),
            )
        }
    }

    private suspend fun syncQueue() {
        c.deckRepository.getDeck(deckId)?.let { deck ->
            _state.update { it.copy(deck = deck, mode = if (deck.isLanguage) it.mode else StudyMode.PLAIN) }
        }
        val fresh = c.cardRepository.getStudyQueue(deckId, System.currentTimeMillis())
        var freshById = fresh.associateBy { it.id }
        val kept = queue.mapNotNull { freshById[it.id] }
        val keptIds = kept.mapTo(HashSet()) { it.id }
        queue.clear()
        queue.addAll(kept)
        queue.addAll(fresh.filter { it.id !in keptIds })
    }

    fun refreshContent() {
        if (_state.value.loading || busy) return
        viewModelScope.launch {
            val before = queue.firstOrNull()?.id
            syncQueue()
            if (queue.firstOrNull()?.id == before) {
                _state.update { it.copy(current = queue.firstOrNull(), counts = StudyQueue.counts(queue.map { q -> q.card })) }
            } else {
                publish()
            }
        }
    }

    fun deleteCurrentNote() {
        if (busy) return
        val noteId =
            _state.value.current
                ?.note
                ?.id ?: return
        busy = true
        viewModelScope.launch {
            try {
                c.noteRepository.delete(setOf(noteId))
                queue.removeAll { it.note.id == noteId }
                history.removeAll { it.before.noteId == noteId }
                syncQueue()
                publish()
            } finally {
                busy = false
            }
        }
    }

    fun showAnswer() {
        val st = _state.value
        val current = st.current ?: return
        val deck = st.deck ?: return
        val now = System.currentTimeMillis()

        _state.update { it.copy(answerShown = true, intervals = c.scheduler.previewIntervals(current.card, deck, now)) }
        if (deck.isLanguage && deck.configuration.ttsEnabled && deck.configuration.autoSpeak) speak()
    }

    fun speak() {
        val st = _state.value
        val current = st.current ?: return
        c.speechPlayer.speak(current.note.front, st.deck?.language)
    }

    fun rate(rating: Rating) {
        if (busy) return
        val st = _state.value
        val current = st.current ?: return
        val deck = st.deck ?: return
        busy = true

        viewModelScope.launch {
            try {
                val now = System.currentTimeMillis()
                val before = current.card
                val result = c.scheduler.schedule(before, rating, deck, now)
                val logId =
                    c.cardRepository.applyReview(
                        cardId = before.id,
                        rating = rating,
                        timeTakenMs = (now - shownAt).coerceIn(0L, MAX_ANSWER_TIME),
                        reviewedAt = now,
                        result = result,
                    )
                if (!lastDeckSaved) {
                    c.settingsRepository.setLastStudiedDeckId(deckId)
                    lastDeckSaved = true
                }
                history.addLast(Answered(before, logId))
                queue.removeFirst()
                val due = result.dueAt
                if (due != null && due - now <= LEARN_AHEAD) {
                    queue.addLast(current.copy(card = before.withResult(result, now)))
                }
                publish()
            } finally {
                busy = false
            }
        }
    }

    fun undo() {
        if (busy) return
        val last = history.removeLastOrNull() ?: return
        busy = true
        viewModelScope.launch {
            try {
                c.cardRepository.undoReview(last.before, last.logId)
                val restored = c.cardRepository.getStudyCards(listOf(last.before.id)).firstOrNull()
                queue.removeAll { it.id == last.before.id }
                if (restored != null) queue.addFirst(restored)
                publish()
            } finally {
                busy = false
            }
        }
    }

    private companion object {
        /** Карточки, которые вернутся в течение 20 минут, остаются в текущей сессии. */
        const val LEARN_AHEAD = 20 * StudyQueue.MINUTE
        const val MAX_ANSWER_TIME = 60_000L
    }
}
