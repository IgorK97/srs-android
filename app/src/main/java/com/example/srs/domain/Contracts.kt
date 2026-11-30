package com.example.srs.domain

import kotlinx.coroutines.flow.Flow

/*
 * Все «точки расширения» приложения — интерфейсы. UI знает только о них.
 * Чтобы заменить локальное хранилище на Room или сервер — напишите новую реализацию
 * и поменяйте одну строку в di/AppContainer.kt.
 */

interface DeckRepository {
    fun observeDecks(): Flow<List<DeckWithCounts>>
    fun observeDeck(id: Long): Flow<Deck?>
    suspend fun getDeck(id: Long): Deck?
    suspend fun createDeck(name: String, type: DeckType, language: Lang?): Long
    suspend fun updateDeck(deck: Deck)
    suspend fun deleteDeck(id: Long)
    suspend fun resetProgress(id: Long)
}

interface NoteRepository {
    fun observeNotes(deckId: Long): Flow<List<Note>>
    suspend fun getNote(id: Long): Note?
    /** id == 0 → создать, иначе обновить. Возвращает id. */
    suspend fun save(note: Note): Long
    suspend fun delete(ids: Set<Long>)
    suspend fun move(ids: Set<Long>, deckId: Long)
    suspend fun rescheduleToNow(ids: Set<Long>)
    suspend fun getStudyQueue(deckId: Long, now: Long): List<Note>
    suspend fun applyReview(noteId: Long, result: ScheduleResult)
}

interface StatsRepository {
    fun observe(deckId: Long): Flow<DeckStats>
}

interface SettingsRepository {
    val themeMode: Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)
}

/** Алгоритм интервального повторения. Сейчас — заглушка, потом — FSRS. */
interface Scheduler {
    /** Интервалы, которые покажут кнопки «Снова/Трудно/Хорошо/Легко». */
    fun previewIntervals(note: Note, deck: Deck): Map<Rating, Long>
    fun schedule(note: Note, rating: Rating, deck: Deck, now: Long): ScheduleResult
}

interface LanguageProvider {
    val languages: List<Lang>
}

/** Генерация транскрипции. Сейчас — заглушка. */
interface IpaGenerator {
    suspend fun generate(text: String, lang: Lang): String
}

interface SpeechPlayer {
    fun speak(text: String, lang: Lang?)
}

/** Анализ произношения (MDD). Сейчас — заглушка. */
interface PronunciationAnalyzer {
    suspend fun analyze(note: Note, lang: Lang?): PronunciationResult
}
