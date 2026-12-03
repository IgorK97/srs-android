package com.example.srs.domain

import kotlinx.coroutines.flow.Flow

/*
 * Все «точки расширения» приложения — интерфейсы. UI знает только о них.
 * Чтобы заменить хранилище (сейчас Room/SQLite) на сервер или другую БД — напишите новую реализацию
 * и поменяйте одну строку в di/AppContainer.kt.
 */

interface DeckRepository {
    fun observeDecks(): Flow<List<DeckWithCounts>>

    fun observeDeck(id: ByteArray): Flow<Deck?>

    suspend fun getDeck(id: ByteArray): Deck?

    suspend fun createDeck(
        name: String,
        type: DeckType,
        language: Lang?,
    ): ByteArray

    suspend fun updateDeck(deck: Deck)

    suspend fun deleteDeck(id: ByteArray)

    suspend fun resetProgress(id: ByteArray)
}

interface NoteRepository {
    fun observeNotes(deckId: ByteArray): Flow<List<Note>>

    suspend fun getNote(id: ByteArray): Note?

    /** id пустой (NO_ID) → создать, иначе обновить. Возвращает id. */
    suspend fun save(note: Note): ByteArray

    suspend fun delete(ids: Set<ByteArray>)

    suspend fun move(
        ids: Set<ByteArray>,
        deckId: ByteArray,
    )

    suspend fun rescheduleToNow(ids: Set<ByteArray>)

    suspend fun getStudyQueue(
        deckId: ByteArray,
        now: Long,
    ): List<Note>

    suspend fun applyReview(
        noteId: ByteArray,
        rating: Rating,
        timeTakenMs: Long,
        result: ScheduleResult,
    )
}

interface StatsRepository {
    fun observe(deckId: ByteArray): Flow<DeckStats>
}

interface SettingsRepository {
    val themeMode: Flow<ThemeMode>

    suspend fun setThemeMode(mode: ThemeMode)
}

/** Алгоритм интервального повторения. Сейчас — заглушка, потом — FSRS. */
interface Scheduler {
    /** Интервалы, которые покажут кнопки «Снова/Трудно/Хорошо/Легко». */
    fun previewIntervals(
        note: Note,
        deck: Deck,
    ): Map<Rating, Long>

    fun schedule(
        note: Note,
        rating: Rating,
        deck: Deck,
        now: Long,
    ): ScheduleResult
}

interface LanguageProvider {
    val languages: List<Lang>
}

/** Генерация транскрипции. Сейчас — заглушка. */
interface IpaGenerator {
    suspend fun generate(
        text: String,
        lang: Lang,
    ): String
}

interface SpeechPlayer {
    fun speak(
        text: String,
        lang: Lang?,
    )
}

/** Анализ произношения (MDD). Сейчас — заглушка. */
interface PronunciationAnalyzer {
    suspend fun analyze(
        note: Note,
        lang: Lang?,
    ): PronunciationResult
}
