package com.example.srs.domain

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/** Идентификаторы сущностей — UUID в виде строки (пригодятся для синхронизации). NO_ID = «ещё не сохранено / не выбрано». */
const val NO_ID = ""

@OptIn(ExperimentalUuidApi::class)
fun newId(): String = Uuid.generateV7().toString()

enum class DeckType { REGULAR, LANGUAGE }

enum class StudyMode { NORMAL, LANGUAGE }

enum class NoteState { NEW, LEARNING, REPETITION, RELEARNING }

enum class Rating { AGAIN, HARD, GOOD, EASY }

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Язык колоды. [spokenPrompt] — для подсказки «Скажите по-английски». */
data class Lang(
    val tag: String,
    val displayName: String,
    val spokenPrompt: String,
)

data class DeckConfiguration(
    val initialEase: Double = 2.5,
    val minEase: Double = 1.3,
    val maxEase: Double = 2.5,
    val againDelta: Double = -0.2,
    val hardDelta: Double = -0.15,
    val easyDelta: Double = 0.15,
    val minInterval: Long = 1,
    val maxInterval: Long = 180,
    val graduatingInterval: Long = 1,
    val easyInterval: Long = 1,
    val learningSteps: List<Long> =
        listOf(
            15_000L,
            30_000L,
            60_000L,
            120_000L,
            300_000L,
            600_000L,
        ),
    val maxCountSteps: Long = 6,
    val newPerDay: Int = 20,
    val reviewsPerDay: Int = 200,
    val autoSpeak: Boolean = false,
    val ttsEnabled: Boolean = false,
    val ipaEnabled: Boolean = false,
)

data class Deck(
    val id: String = NO_ID,
    val name: String,
    val type: DeckType = DeckType.REGULAR,
    val language: Lang? = null, // потом внешний ключ сделать
    val studyMode: StudyMode = StudyMode.NORMAL,
    val configuration: DeckConfiguration = DeckConfiguration(),
//    val ipaEnabled: Boolean = true,
//    val ttsEnabled: Boolean = true,
//    val autoSpeak: Boolean = false,
//    val newPerDay: Int = 20,
//    val reviewsPerDay: Int = 200,
//    val desiredRetention: Int = 90,
) {
    val isLanguage: Boolean get() = type == DeckType.LANGUAGE && language != null
}

/**
 * Запись (заметка). В языковой колоде [front] — изучаемое слово, [back] — перевод.
 * [schedulerData] — сюда алгоритм (FSRS) сможет класть свои параметры (stability, difficulty…).
 */
data class Note(
    val id: String = NO_ID,
    val deckId: String,
    val front: String,
    val back: String,
    val ipa: String = "",
    val state: NoteState = NoteState.NEW,
    val dueAt: Long? = null,
    val schedulerData: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val lastReviewedAt: Long = 0,
    val factor: Double = 2.5,
    val learningStep: Long = 0,
    val intervalMillis: Long = 0,
    val totalReps: Long,
)

data class DeckCounts(
    val learning: Int,
    val new: Int,
    val review: Int,
) {
    val total: Int get() = learning + new + review
}

data class DeckWithCounts(
    val deck: Deck,
    val counts: DeckCounts,
)

data class ScheduleResult(
    val state: NoteState,
    val dueAt: Long?,
    val intervalMillis: Long,
    val factor: Double,
    val learningStep: Long,
    val schedulerData: String? = null,
    val totalReps: Long,
)

data class PhonemeResult(
    val symbol: String,
    val correct: Boolean,
)

data class PronunciationResult(
    val word: String,
    val phonemes: List<PhonemeResult>,
    val message: String,
    val hasErrors: Boolean,
    val suggested: Rating,
)

data class DayReviews(
    val relearn: Int,
    val young: Int,
    val mature: Int,
) {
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
