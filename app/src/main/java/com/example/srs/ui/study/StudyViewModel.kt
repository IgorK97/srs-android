@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.example.srs.ui.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.srs.di.AppContainer
import com.example.srs.domain.*
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.DeckCounts
import com.example.srs.domain.models.Note
import com.example.srs.domain.models.PronunciationResult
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
    val mode: StudyMode = StudyMode.NORMAL,
    val loading: Boolean = true,
    val current: Note? = null,
    val counts: DeckCounts = DeckCounts(0, 0, 0),
    val answerShown: Boolean = false,
    val intervals: Map<Rating, Long> = emptyMap(),
    val recording: Boolean = false,
    val pronunciation: PronunciationResult? = null,
    val canUndo: Boolean = false,
) {
    val finished: Boolean get() = !loading && current == null
}

class StudyViewModel(
    private val c: AppContainer,
    private val deckId: String,
    mode: StudyMode,
) : ViewModel() {
    private val _state = MutableStateFlow(StudyUiState(mode = mode))
    val state: StateFlow<StudyUiState> = _state.asStateFlow()

    private val queue = ArrayDeque<Note>()
    private val history = ArrayDeque<Note>()

    init {
        viewModelScope.launch {
            val deck = c.deckRepository.getDeck(deckId)
            if (deck == null) {
                _state.update { it.copy(loading = false) }
                return@launch
            }
            queue.addAll(c.noteRepository.getStudyQueue(deckId, System.currentTimeMillis()))
            _state.update {
                it.copy(deck = deck, mode = if (deck.isLanguage) it.mode else StudyMode.NORMAL)
            }
            publish()
        }
    }

    private fun publish() {
        _state.update {
            it.copy(
                loading = false,
                current = queue.firstOrNull(),
                counts = StudyQueue.counts(queue.toList()),
                answerShown = false,
                intervals = emptyMap(),
                recording = false,
                pronunciation = null,
                canUndo = history.isNotEmpty(),
            )
        }
    }

    fun showAnswer() {
        val st = _state.value
        val note = st.current ?: return
        val deck = st.deck ?: return
        val now = System.currentTimeMillis()

        _state.update { it.copy(answerShown = true, intervals = c.scheduler.previewIntervals(note, deck, now)) }
        if (deck.isLanguage && deck.configuration.ttsEnabled && deck.configuration.autoSpeak) speak()
    }

    fun speak() {
        val st = _state.value
        val note = st.current ?: return
        c.speechPlayer.speak(note.front, st.deck?.language)
    }

    /** Нажатие на микрофон. Сейчас запись имитируется заглушкой анализатора. */
    fun onMic() {
        val st = _state.value
        val note = st.current ?: return
        val deck = st.deck ?: return
        if (st.recording || st.answerShown) return
        _state.update { it.copy(recording = true) }
        viewModelScope.launch {
            val result = c.pronunciationAnalyzer.analyze(note, deck.language)
            val now = System.currentTimeMillis()

            _state.update {
                it.copy(
                    recording = false,
                    pronunciation = result,
                    answerShown = true,
                    intervals = c.scheduler.previewIntervals(note, deck, now),
                )
            }
        }
    }

    fun retry() {
        _state.update { it.copy(answerShown = false, pronunciation = null, intervals = emptyMap()) }
    }

    fun rate(rating: Rating) {
        val st = _state.value
        val note = st.current ?: return
        val deck = st.deck ?: return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val result = c.scheduler.schedule(note, rating, deck, now)
            c.noteRepository.applyReview(note.id, rating, now, result)
            history.addLast(note)
            queue.removeFirst()
            val due = result.dueAt
            if (due != null && due - now <= LEARN_AHEAD) {
                queue.addLast(note.copy(state = result.state, dueAt = due, schedulerData = result.schedulerData))
            }
            publish()
        }
    }

    fun undo() {
        val prev = history.removeLastOrNull() ?: return
        viewModelScope.launch {
            c.noteRepository.save(prev)
            queue.removeAll { it.id.contentEquals(prev.id) }
            queue.addFirst(prev)
            publish()
        }
    }

    private companion object {
        /** Карточки, которые вернутся в течение 20 минут, остаются в текущей сессии. */
        const val LEARN_AHEAD = 20 * StudyQueue.MINUTE
    }
}
