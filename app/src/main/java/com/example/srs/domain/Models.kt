package com.example.srs.domain

enum class DeckType { REGULAR, LANGUAGE }
enum class StudyMode { NORMAL, LANGUAGE }
enum class NoteState { NEW, LEARNING, REVIEW }
enum class Rating { AGAIN, HARD, GOOD, EASY }
enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Язык колоды. [spokenPrompt] — для подсказки «Скажите по-английски». */
data class Lang(val tag: String, val displayName: String, val spokenPrompt: String)

data class Deck(
    val id: Long = 0,
    val name: String,
    val type: DeckType = DeckType.REGULAR,
    val language: Lang? = null,
    val studyMode: StudyMode = StudyMode.NORMAL,
    val ipaEnabled: Boolean = true,
    val ttsEnabled: Boolean = true,
    val autoSpeak: Boolean = false,
    val newPerDay: Int = 20,
    val reviewsPerDay: Int = 200,
    val desiredRetention: Int = 90,
) {
    val isLanguage: Boolean get() = type == DeckType.LANGUAGE && language != null
}

/**
 * Запись (заметка). В языковой колоде [front] — изучаемое слово, [back] — перевод.
 * [schedulerData] — сюда алгоритм (FSRS) сможет класть свои параметры (stability, difficulty…).
 */
data class Note(
    val id: Long = 0,
    val deckId: Long,
    val front: String,
    val back: String,
    val ipa: String = "",
    val state: NoteState = NoteState.NEW,
    val dueAt: Long? = null,
    val schedulerData: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

data class DeckCounts(val learning: Int, val new: Int, val review: Int) {
    val total: Int get() = learning + new + review
}

data class DeckWithCounts(val deck: Deck, val counts: DeckCounts)

data class ScheduleResult(
    val state: NoteState,
    val dueAt: Long?,
    val intervalMillis: Long,
    val schedulerData: String? = null,
)

data class PhonemeResult(val symbol: String, val correct: Boolean)

data class PronunciationResult(
    val word: String,
    val phonemes: List<PhonemeResult>,
    val message: String,
    val hasErrors: Boolean,
    val suggested: Rating,
)

data class DayReviews(val relearn: Int, val young: Int, val mature: Int) {
    val total: Int get() = relearn + young + mature
}

data class DeckStats(
    val newCount: Int,
    val young: Int,
    val mature: Int,
    val relearning: Int,
    val reviews: List<DayReviews>,
    val added: List<Int>,
) {
    val totalCards: Int get() = newCount + young + mature + relearning
}
