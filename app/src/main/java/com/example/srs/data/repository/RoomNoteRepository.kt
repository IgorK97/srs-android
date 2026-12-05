package com.example.srs.data.repository

import com.example.srs.data.db.SrsDatabase
import com.example.srs.data.db.entity.core.CardEntity
import com.example.srs.data.db.entity.core.NoteEntity
import com.example.srs.data.db.entity.lookups.constants.DeckTypeIds
import com.example.srs.data.db.entity.lookups.constants.NoteTypeIds
import com.example.srs.data.db.entity.lookups.constants.Usn
import com.example.srs.data.mappers.DeckMapper
import com.example.srs.data.mappers.NoteMapper
import com.example.srs.data.mappers.toDbId
import com.example.srs.domain.contracts.repos.NoteRepository
import com.example.srs.domain.models.Note
import com.example.srs.domain.models.ScheduleResult
import com.example.srs.domain.services.StudyQueue
import com.example.srs.domain.utils.Rating
import com.example.srs.domain.utils.newId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Доменная Note = строка notes + её единственная карточка (cards, ordinal = 0).
 * Когда понадобятся несколько карточек на заметку (прямая + обратная), менять надо только здесь.
 */
class RoomNoteRepository(
    private val db: SrsDatabase,
    private val clock: () -> Long = { System.currentTimeMillis() },
) : NoteRepository {
    private val notes = db.noteDao()
    private val cards = db.cardDao()
    private val decks = db.deckDao()

    override fun observeNotes(deckId: String): Flow<List<Note>> =
        notes.observeRows(deckId.toDbId()).map { rows -> rows.map(NoteMapper::toDomain) }

    override suspend fun getNote(id: String): Note? = notes.getRow(id.toDbId())?.let(NoteMapper::toDomain)

    /** Создаёт заметку (id пустой) или обновляет поля И расписание (нужно для «отменить ответ»). */
    override suspend fun save(note: Note): String {
        val now = clock()
        val deck = decks.get(note.deckId.toDbId()) ?: error("Колода ${note.deckId} не найдена")
        val isLanguage = deck.deckTypeId == DeckTypeIds.LANGUAGE
        val noteTypeId = if (isLanguage) NoteTypeIds.LANGUAGE else NoteTypeIds.BASIC
        val fields = NoteMapper.encodeFields(note, withIpa = isLanguage)
        val statusId = NoteMapper.statusId(note.state)
        val queueId = NoteMapper.queueId(note.state)

        if (note.id.isEmpty()) {
            val noteId = newId()
            notes.insertWithCard(
                NoteEntity(
                    id = noteId.toDbId(),
                    noteTypeId = noteTypeId,
                    deckId = note.deckId.toDbId(),
                    fields = fields,
                    created = note.createdAt,
                    modified = now,
                    usn = Usn.PENDING,
                ),
                CardEntity(
                    id = newId().toDbId(),
                    noteId = noteId.toDbId(),
                    ordinal = 0,
                    usn = Usn.PENDING,
                    modified = now,
                    lastReviewAt = null,
                    statusId = statusId,
                    queueId = queueId,
                    due = note.dueAt,
                    reps = 0,
                    lapses = 0,
                    factor = 2.5,
                    schedulerData = note.schedulerData,
                    learningStep = note.learningStep,
                ),
            )
            return noteId
        }
        notes.updateWithCard(
            noteId = note.id.toDbId(),
            noteTypeId = noteTypeId,
            deckId = note.deckId.toDbId(),
            fields = fields,
            statusId = statusId,
            queueId = queueId,
            due = note.dueAt,
            schedulerData = note.schedulerData,
            now = now,
        )
        return note.id
    }

    override suspend fun delete(ids: Set<String>) = notes.deleteAll(ids.map { it.toDbId() })

    override suspend fun move(
        ids: Set<String>,
        deckId: String,
    ) = notes.moveAll(ids.map { it.toDbId() }, deckId.toDbId(), clock())

    override suspend fun rescheduleToNow(ids: Set<String>) = notes.rescheduleAll(ids.map { it.toDbId() }, clock())

    override suspend fun getStudyQueue(
        deckId: String,
        now: Long,
    ): List<Note> {
        val deck = decks.get(deckId.toDbId())?.let(DeckMapper::toDomain) ?: return emptyList()
        val cutoff = StudyQueue.endOfDay(now)
        val due = notes.dueRows(deckId.toDbId(), cutoff, deck.configuration.reviewsPerDay)
        val fresh = notes.newRows(deckId.toDbId(), deck.configuration.newPerDay)
        return (due + fresh).map(NoteMapper::toDomain)
    }

    override suspend fun applyReview(
        noteId: String,
        rating: Rating,
        timeTakenMs: Long,
        result: ScheduleResult,
    ) {
        cards.applyReview(
            noteId = noteId.toDbId(),
            answerTypeId = NoteMapper.answerTypeId(rating),
            timeTakenMs = timeTakenMs,
            newStatusId = NoteMapper.statusId(result.state),
            newQueueId = NoteMapper.queueId(result.state),
            due = result.dueAt,
            schedulerData = result.schedulerData,
            now = clock(),
            logId = newId().toDbId(),
            learningStep = result.learningStep,
            factor = result.factor,
        )
    }
}
