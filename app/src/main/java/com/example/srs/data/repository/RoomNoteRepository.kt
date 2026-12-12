package com.example.srs.data.repository

import androidx.room.withTransaction
import com.example.srs.data.db.SrsDatabase
import com.example.srs.data.db.dao.CardListSql
import com.example.srs.data.db.entity.core.CardEntity
import com.example.srs.data.db.entity.core.NoteEntity
import com.example.srs.data.db.entity.lookups.CardTemplates
import com.example.srs.data.db.entity.lookups.constants.DeckTypeIds
import com.example.srs.data.db.entity.lookups.constants.QueueIds
import com.example.srs.data.db.entity.lookups.constants.SQL_CHUNK
import com.example.srs.data.db.entity.lookups.constants.StatusIds
import com.example.srs.data.db.entity.lookups.constants.Usn
import com.example.srs.data.mappers.CardMapper
import com.example.srs.data.mappers.DeckMapper
import com.example.srs.data.mappers.NoteMapper
import com.example.srs.data.mappers.toDbId
import com.example.srs.data.mappers.toDomainId
import com.example.srs.domain.contracts.repos.NoteRepository
import com.example.srs.domain.models.CardItem
import com.example.srs.domain.models.CardList
import com.example.srs.domain.models.CardSort
import com.example.srs.domain.models.Note
import com.example.srs.domain.models.NoteFilter
import com.example.srs.domain.models.NoteWithCards
import com.example.srs.domain.services.StudyQueue
import com.example.srs.domain.utils.newId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class RoomNoteRepository(
    private val db: SrsDatabase,
    private val clock: () -> Long = { System.currentTimeMillis() },
) : NoteRepository {
    private val notes = db.noteDao()
    private val cards = db.cardDao()
    private val decks = db.deckDao()
    private val graves = db.graveDao()

    override fun getNotes(deckId: String): List<NoteWithCards> =
        cards
            .getRows(deckId.toDbId())
            .groupBy { cardRow -> cardRow.noteId.toDomainId() }
            .values
            .map { group ->
                NoteWithCards(
                    note = NoteMapper.toDomain(group.first()),
                    cards = group.map { card -> CardMapper.toDomain(card) },
                )
            }

    override suspend fun getNote(id: String): Note? {
        val note = notes.get(id.toDbId()) ?: return null
        return NoteMapper.toDomain(note)
    }

    override suspend fun create(note: Note): String {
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
        if (note.id.isNotEmpty()) {
            throw IllegalArgumentException("Не передан идентификатор заметки")
        }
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
            graves.graveCardsOfNotes(blobs)
            graves.graveNotes(blobs)
            notes.deleteChunk(blobs)
        }
    }

    override fun observeNotes(deckId: String): Flow<List<NoteWithCards>> =
        cards.observeRows(deckId.toDbId()).map { cardRows ->
            cardRows
                .groupBy { cardRow -> cardRow.noteId.toDomainId() }
                .values
                .map { group ->
                    NoteWithCards(
                        note = NoteMapper.toDomain(group.first()),
                        cards = group.map { card -> CardMapper.toDomain(card) },
                    )
                }
        }

    // пока не смог, как решить проблему с ILIKE в SQLite (не учитывает регистр)
    override fun observeCardList(
        deckId: String,
        filter: NoteFilter,
        sort: CardSort,
        query: String,
    ): Flow<CardList> {
        val id = deckId.toDbId()
        val sql = CardListSql.build(id, filter, sort, until = StudyQueue.endOfDay(clock()))
        return combine(cards.observeList(sql), cards.observeTotals(id)) { rows, totals ->
            CardList(
                items =
                    rows
                        .map {
                            CardItem(
                                NoteMapper.toDomain(it.card),
                                CardMapper.toDomain(it.card),
                                it.cardsInNote,
                            )
                        }.filter { cardItem ->
                            query.isBlank() ||
                                cardItem.note.front.contains(query, ignoreCase = true) ||
                                cardItem.note.back.contains(query, ignoreCase = true)
                        },
                notes = totals.notes,
                cards = totals.cards,
            )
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
            val dbIds = ids.map { it.toDbId() }
            notes.moveChunk(dbIds, deckId.toDbId(), noteTypeId, now)
        }
    }
}
