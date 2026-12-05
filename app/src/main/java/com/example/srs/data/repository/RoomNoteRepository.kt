package com.example.srs.data.repository

import androidx.room.withTransaction
import com.example.srs.data.db.SrsDatabase
import com.example.srs.data.db.entity.core.CardEntity
import com.example.srs.data.db.entity.core.NoteEntity
import com.example.srs.data.db.entity.lookups.CardTemplates
import com.example.srs.data.db.entity.lookups.constants.DeckTypeIds
import com.example.srs.data.db.entity.lookups.constants.NoteTypeIds
import com.example.srs.data.db.entity.lookups.constants.QueueIds
import com.example.srs.data.db.entity.lookups.constants.SQL_CHUNK
import com.example.srs.data.db.entity.lookups.constants.StatusIds
import com.example.srs.data.db.entity.lookups.constants.Usn
import com.example.srs.data.mappers.CardMapper
import com.example.srs.data.mappers.DeckMapper
import com.example.srs.data.mappers.NoteMapper
import com.example.srs.data.mappers.toDbId
import com.example.srs.domain.contracts.repos.NoteRepository
import com.example.srs.domain.models.Note
import com.example.srs.domain.models.NoteWithCards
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
    private val graves = db.graveDao()

    override fun observeNotes(deckId: String): Flow<List<NoteWithCards>> =
        cards.observeRows(deckId.toDbId()).map { rows ->
            rows
                .groupBy { it.noteId.toList() }
                .values
                .map { group ->
                    NoteWithCards(
                        note = NoteMapper.toDomain(group.first()),
                        cards = group.map(CardMapper::toDomain),
                    )
                }
        }

    override suspend fun getNote(id: String): Note? = notes.get(id.toDbId())?.let(NoteMapper::toDomain)

    override suspend fun create(note: Note): String {
        require(note.id.isEmpty()) { "create() - только для новых заметок (id пустой)" }
        val now = clock()
        val deck = decks.get(note.deckId.toDbId()) ?: error("Колода ${note.deckId} не найдена")
        val isLanguage = deck.deckTypeId == DeckTypeIds.LANGUAGE
        val noteTypeId = NoteMapper.noteTypeId(isLanguage)
        val initialEase = DeckMapper.toDomain(deck).configuration.initialEase

        val noteIdString = newId()
        val noteId = noteIdString.toDbId()
        val noteEntity =
            NoteEntity(
                id = noteId,
                noteTypeId = noteTypeId,
                deckId = note.deckId.toDbId(),
                fields = NoteMapper.encodeFields(note, withIpa = isLanguage),
                created = note.createdAt,
                modified = now,
                usn = Usn.PENDING,
            )
        val cardEntities =
            CardTemplates.ordinals(noteTypeId).map { ordinal ->
                CardEntity(
                    id = newId().toDbId(),
                    noteId = noteId,
                    ordinal = ordinal,
                    usn = Usn.PENDING,
                    modified = now,
                    lastReviewAt = null,
                    statusId = StatusIds.NEW,
                    queueId = QueueIds.NEW,
                    due = null,
                    reps = 0,
                    lapses = 0,
                    factor = initialEase,
                    learningStep = 0,
                    schedulerData = null,
                )
            }
        notes.insertWithCards(noteEntity, cardEntities)
        return noteIdString
    }

    override suspend fun update(note: Note) {
        require(note.id.isNotEmpty()) { "update() - только для сущуствующих заметок" }
        val deck = decks.get(note.deckId.toDbId()) ?: error("Колода ${note.deckId} не найдена")
        val isLanguage = deck.deckTypeId == DeckTypeIds.LANGUAGE
        notes.updateNote(
            noteId = note.id.toDbId(),
            noteTypeId = NoteMapper.noteTypeId(isLanguage),
            deckId = note.deckId.toDbId(),
            fields = NoteMapper.encodeFields(note, withIpa = isLanguage),
            now = clock(),
        )
    }

    override suspend fun delete(ids: Set<String>) {
        val blobs = ids.map { it.toDbId() }
        db.withTransaction {
            blobs.chunked(SQL_CHUNK).forEach {
                graves.graveCardsOfNotes(it)
                graves.graveNotes(it)
                notes.deleteChunk(it)
            }
        }
    }

    override suspend fun move(
        ids: Set<String>,
        deckId: String,
    ) {
        val deck = decks.get(deckId.toDbId()) ?: error("Колода $deckId не найдена")
        val noteTypeId = NoteMapper.noteTypeId(deck.deckTypeId == DeckTypeIds.LANGUAGE)
        val now = clock()
        db.withTransaction {
            ids.map { it.toDbId() }.chunked(SQL_CHUNK).forEach {
                notes.moveChunk(it, deckId.toDbId(), noteTypeId, now)
            }
        }
    }
}
