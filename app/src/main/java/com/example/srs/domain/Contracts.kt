package com.example.srs.domain

import kotlinx.coroutines.flow.Flow

/*
 * Все «точки расширения» приложения — интерфейсы. UI знает только о них.
 * Чтобы заменить хранилище (сейчас Room/SQLite) на сервер или другую БД — напишите новую реализацию
 * и поменяйте одну строку в di/AppContainer.kt.
 */

interface DeckRepository {
    fun observeDecks(): Flow<List<DeckWithCounts>>

    fun observeDeck(id: String): Flow<Deck?>

    suspend fun getDeck(id: String): Deck?

    suspend fun createDeck(
        name: String,
        type: DeckType,
        language: Lang?,
    ): String

    suspend fun updateDeck(deck: Deck)

    suspend fun deleteDeck(id: String)

    suspend fun resetProgress(id: String)
}

interface NoteRepository {
    fun observeNotes(deckId: String): Flow<List<Note>>

    suspend fun getNote(id: String): Note?

    /** id пустой (NO_ID) → создать, иначе обновить. Возвращает id. */
    suspend fun save(note: Note): String

    suspend fun delete(ids: Set<String>)

    suspend fun move(
        ids: Set<String>,
        deckId: String,
    )

    suspend fun rescheduleToNow(ids: Set<String>)

    suspend fun getStudyQueue(
        deckId: String,
        now: Long,
    ): List<Note>

    suspend fun applyReview(
        noteId: String,
        rating: Rating,
        timeTakenMs: Long,
        result: ScheduleResult,
    )
}

interface StatsRepository {
    fun observe(deckId: String): Flow<DeckStats>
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
        now: Long,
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
