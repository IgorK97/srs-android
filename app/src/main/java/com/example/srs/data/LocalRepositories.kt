package com.example.srs.data

import android.content.Context
import com.example.srs.domain.*
import kotlinx.coroutines.flow.*

class LocalDeckRepository(private val store: LocalStore) : DeckRepository {

    override fun observeDecks(): Flow<List<DeckWithCounts>> =
        combine(store.decks, store.notes) { decks, notes ->
            val now = System.currentTimeMillis()
            decks.map { d ->
                val queue = StudyQueue.build(notes.filter { it.deckId == d.id }, d, now)
                DeckWithCounts(d, StudyQueue.counts(queue))
            }
        }

    override fun observeDeck(id: Long): Flow<Deck?> =
        store.decks.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun getDeck(id: Long): Deck? = store.decks.value.firstOrNull { it.id == id }

    override suspend fun createDeck(name: String, type: DeckType, language: Lang?): Long {
        val id = store.newDeckId()
        store.decks.update { it + Deck(id = id, name = name, type = type, language = language) }
        return id
    }

    override suspend fun updateDeck(deck: Deck) {
        store.decks.update { list -> list.map { if (it.id == deck.id) deck else it } }
    }

    override suspend fun deleteDeck(id: Long) {
        store.decks.update { list -> list.filterNot { it.id == id } }
        store.notes.update { list -> list.filterNot { it.deckId == id } }
    }

    override suspend fun resetProgress(id: Long) {
        store.notes.update { list ->
            list.map {
                if (it.deckId == id) it.copy(state = NoteState.NEW, dueAt = null, schedulerData = null) else it
            }
        }
    }
}

class LocalNoteRepository(private val store: LocalStore) : NoteRepository {

    override fun observeNotes(deckId: Long): Flow<List<Note>> =
        store.notes.map { list -> list.filter { it.deckId == deckId } }

    override suspend fun getNote(id: Long): Note? = store.notes.value.firstOrNull { it.id == id }

    override suspend fun save(note: Note): Long {
        if (note.id == 0L) {
            val id = store.newNoteId()
            store.notes.update { it + note.copy(id = id) }
            return id
        }
        store.notes.update { list -> list.map { if (it.id == note.id) note else it } }
        return note.id
    }

    override suspend fun delete(ids: Set<Long>) {
        store.notes.update { list -> list.filterNot { it.id in ids } }
    }

    override suspend fun move(ids: Set<Long>, deckId: Long) {
        store.notes.update { list -> list.map { if (it.id in ids) it.copy(deckId = deckId) else it } }
    }

    override suspend fun rescheduleToNow(ids: Set<Long>) {
        val now = System.currentTimeMillis()
        store.notes.update { list ->
            list.map {
                if (it.id in ids && it.state != NoteState.NEW) it.copy(dueAt = now) else it
            }
        }
    }

    override suspend fun getStudyQueue(deckId: Long, now: Long): List<Note> {
        val deck = store.decks.value.firstOrNull { it.id == deckId } ?: return emptyList()
        return StudyQueue.build(store.notes.value.filter { it.deckId == deckId }, deck, now)
    }

    override suspend fun applyReview(noteId: Long, result: ScheduleResult) {
        store.notes.update { list ->
            list.map {
                if (it.id == noteId) it.copy(
                    state = result.state,
                    dueAt = result.dueAt,
                    schedulerData = result.schedulerData,
                ) else it
            }
        }
    }
}

/** Статистика-заглушка: счётчики считаются по реальным данным, графики — случайные (детерминированные). */
class LocalStatsRepository(private val store: LocalStore) : StatsRepository {
    override fun observe(deckId: Long): Flow<DeckStats> = store.notes.map { all ->
        val mine = all.filter { it.deckId == deckId }
        val now = System.currentTimeMillis()
        val rnd = java.util.Random(deckId)
        val reviews = List(31) { DayReviews(rnd.nextInt(60), rnd.nextInt(120), rnd.nextInt(100)) }
        val added = List(31) { if (rnd.nextInt(4) == 0) 0 else rnd.nextInt(80) }
        val review = mine.filter { it.state == NoteState.REVIEW }
        val young = review.count { (it.dueAt ?: now) - now < 21 * StudyQueue.DAY }
        DeckStats(
            newCount = mine.count { it.state == NoteState.NEW },
            young = young,
            mature = review.size - young,
            relearning = mine.count { it.state == NoteState.LEARNING },
            reviews = reviews,
            added = added,
        )
    }
}

class PrefsSettingsRepository(context: Context) : SettingsRepository {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val theme = MutableStateFlow(
        runCatching { ThemeMode.valueOf(prefs.getString("theme", null) ?: "SYSTEM") }
            .getOrDefault(ThemeMode.SYSTEM)
    )
    override val themeMode: Flow<ThemeMode> = theme

    override suspend fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString("theme", mode.name).apply()
        theme.value = mode
    }
}
