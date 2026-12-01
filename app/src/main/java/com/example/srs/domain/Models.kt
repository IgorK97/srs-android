package com.example.srs.domain

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/** Идентификаторы сущностей — UUID в виде строки (пригодятся для синхронизации). NO_ID = «ещё не сохранено / не выбрано». */
val NO_ID: ByteArray = ByteArray(0)

@OptIn(ExperimentalUuidApi::class)
fun newId(): ByteArray = Uuid.generateV7().toByteArray()

enum class DeckType { REGULAR, LANGUAGE }

enum class StudyMode { NORMAL, LANGUAGE }

enum class NoteState { NEW, LEARNING, REVIEW }

enum class Rating { AGAIN, HARD, GOOD, EASY }

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Язык колоды. [spokenPrompt] — для подсказки «Скажите по-английски». */
data class Lang(
    val tag: String,
    val displayName: String,
    val spokenPrompt: String,
)

data class Deck(
    val id: ByteArray = NO_ID,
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

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Deck

        if (ipaEnabled != other.ipaEnabled) return false
        if (ttsEnabled != other.ttsEnabled) return false
        if (autoSpeak != other.autoSpeak) return false
        if (newPerDay != other.newPerDay) return false
        if (reviewsPerDay != other.reviewsPerDay) return false
        if (desiredRetention != other.desiredRetention) return false
        if (!id.contentEquals(other.id)) return false
        if (name != other.name) return false
        if (type != other.type) return false
        if (language != other.language) return false
        if (studyMode != other.studyMode) return false
        if (isLanguage != other.isLanguage) return false

        return true
    }

    override fun hashCode(): Int {
        var result = ipaEnabled.hashCode()
        result = 31 * result + ttsEnabled.hashCode()
        result = 31 * result + autoSpeak.hashCode()
        result = 31 * result + newPerDay
        result = 31 * result + reviewsPerDay
        result = 31 * result + desiredRetention
        result = 31 * result + id.contentHashCode()
        result = 31 * result + name.hashCode()
        result = 31 * result + type.hashCode()
        result = 31 * result + language.hashCode()
        result = 31 * result + studyMode.hashCode()
        result = 31 * result + isLanguage.hashCode()
        return result
    }
}

/**
 * Запись (заметка). В языковой колоде [front] — изучаемое слово, [back] — перевод.
 * [schedulerData] — сюда алгоритм (FSRS) сможет класть свои параметры (stability, difficulty…).
 */
data class Note(
    val id: ByteArray = NO_ID,
    val deckId: ByteArray,
    val front: String,
    val back: String,
    val ipa: String = "",
    val state: NoteState = NoteState.NEW,
    val dueAt: Long? = null,
    val schedulerData: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Note

        if (dueAt != other.dueAt) return false
        if (createdAt != other.createdAt) return false
        if (!id.contentEquals(other.id)) return false
        if (!deckId.contentEquals(other.deckId)) return false
        if (front != other.front) return false
        if (back != other.back) return false
        if (ipa != other.ipa) return false
        if (state != other.state) return false
        if (schedulerData != other.schedulerData) return false

        return true
    }

    override fun hashCode(): Int {
        var result = dueAt.hashCode()
        result = 31 * result + createdAt.hashCode()
        result = 31 * result + id.contentHashCode()
        result = 31 * result + deckId.contentHashCode()
        result = 31 * result + front.hashCode()
        result = 31 * result + back.hashCode()
        result = 31 * result + ipa.hashCode()
        result = 31 * result + state.hashCode()
        result = 31 * result + schedulerData.hashCode()
        return result
    }
}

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
    val schedulerData: String? = null,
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
