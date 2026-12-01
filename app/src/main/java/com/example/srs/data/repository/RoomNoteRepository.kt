package com.example.srs.data.repository

import com.example.srs.data.db.SrsDatabase
import com.example.srs.data.db.entity.core.CardEntity
import com.example.srs.data.db.entity.core.NoteEntity
import com.example.srs.data.db.entity.lookups.DeckTypeIds
import com.example.srs.data.db.entity.lookups.NoteTypeIds
import com.example.srs.data.db.entity.lookups.Usn
import com.example.srs.data.mapper.DeckMapper
import com.example.srs.data.mapper.NoteMapper
import com.example.srs.domain.Note
import com.example.srs.domain.NoteRepository
import com.example.srs.domain.Rating
import com.example.srs.domain.ScheduleResult
import com.example.srs.domain.StudyQueue
import com.example.srs.domain.newId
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

    override fun observeNotes(deckId: ByteArray): Flow<List<Note>> =
        notes.observeRows(deckId).map { rows -> rows.map(NoteMapper::toDomain) }

    override suspend fun getNote(id: ByteArray): Note? = notes.getRow(id)?.let(NoteMapper::toDomain)

    /** Создаёт заметку (id пустой) или обновляет поля И расписание (нужно для «отменить ответ»). */
    override suspend fun save(note: Note): ByteArray {
        val now = clock()
        val deck = decks.get(note.deckId) ?: error("Колода ${note.deckId} не найдена")
        val isLanguage = deck.deckTypeId == DeckTypeIds.LANGUAGE
        val noteTypeId = if (isLanguage) NoteTypeIds.LANGUAGE else NoteTypeIds.BASIC
        val fields = NoteMapper.encodeFields(note, withIpa = isLanguage)
        val statusId = NoteMapper.statusId(note.state)
        val queueId = NoteMapper.queueId(note.state)

        if (note.id.isEmpty()) {
            val noteId = newId()
            notes.insertWithCard(
                NoteEntity(
                    id = noteId,
                    noteTypeId = noteTypeId,
                    deckId = note.deckId,
                    fields = fields,
                    created = note.createdAt,
                    modified = now,
                    usn = Usn.PENDING,
                ),
                CardEntity(
                    id = newId(),
                    noteId = noteId,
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
                ),
            )
            return noteId
        }
        notes.updateWithCard(
            noteId = note.id,
            noteTypeId = noteTypeId,
            deckId = note.deckId,
            fields = fields,
            statusId = statusId,
            queueId = queueId,
            due = note.dueAt,
            schedulerData = note.schedulerData,
            now = now,
        )
        return note.id
    }

    override suspend fun delete(ids: Set<ByteArray>) = notes.deleteAll(ids)

    override suspend fun move(
        ids: Set<ByteArray>,
        deckId: ByteArray,
    ) = notes.moveAll(ids, deckId, clock())

    override suspend fun rescheduleToNow(ids: Set<ByteArray>) = notes.rescheduleAll(ids, clock())

    override suspend fun getStudyQueue(
        deckId: ByteArray,
        now: Long,
    ): List<Note> {
        val deck = decks.get(deckId)?.let(DeckMapper::toDomain) ?: return emptyList()
        val cutoff = StudyQueue.endOfDay(now)
        val due = notes.dueRows(deckId, cutoff, deck.reviewsPerDay)
        val fresh = notes.newRows(deckId, deck.newPerDay)
        return (due + fresh).map(NoteMapper::toDomain)
    }

    override suspend fun applyReview(
        noteId: ByteArray,
        rating: Rating,
        timeTakenMs: Long,
        result: ScheduleResult,
    ) {
        cards.applyReview(
            noteId = noteId,
            answerTypeId = NoteMapper.answerTypeId(rating),
            timeTakenMs = timeTakenMs,
            newStatusId = NoteMapper.statusId(result.state),
            newQueueId = NoteMapper.queueId(result.state),
            due = result.dueAt,
            schedulerData = result.schedulerData,
            now = clock(),
            logId = newId(),
        )
    }
}
