package com.example.srs.data.repository

import androidx.room.withTransaction
import com.example.srs.data.common.Languages
import com.example.srs.data.db.SrsDatabase
import com.example.srs.data.db.dao.rows.DeckWithCountsRow
import com.example.srs.data.db.entity.core.DeckEntity
import com.example.srs.data.db.entity.lookups.constants.Usn
import com.example.srs.data.mappers.DeckMapper
import com.example.srs.data.mappers.NoteMapper
import com.example.srs.data.mappers.toDbId
import com.example.srs.domain.contracts.repos.DeckRepository
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.DeckConfiguration
import com.example.srs.domain.models.DeckCounts
import com.example.srs.domain.models.DeckWithCounts
import com.example.srs.domain.models.Lang
import com.example.srs.domain.services.StudyQueue
import com.example.srs.domain.utils.DeckType
import com.example.srs.domain.utils.StudyMode
import com.example.srs.domain.utils.newId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class RoomDeckRepository(
    private val db: SrsDatabase,
    private val clock: () -> Long = { System.currentTimeMillis() },
) : DeckRepository {
    private val decks = db.deckDao()
    private val cards = db.cardDao()
    private val graves = db.graveDao()
    private val notes = db.noteDao()

    // flow { } вычисляет «конец сегодняшнего дня» при каждом новом подписчике.
    // (Если приложение открыто через полночь, счётчики обновятся при следующей подписке.)
    override fun observeDecks(): Flow<List<DeckWithCounts>> =
        flow {
//            emitAll(decks.observeWithCounts(StudyQueue.endOfDay(clock())))
            val now = clock()
            emitAll(decks.observeWithCounts(StudyQueue.endOfDay(now), StudyQueue.startOfDay(now)))
        }.map { rows -> rows.map { it.toDomain() } }

    override fun observeDeck(id: String): Flow<Deck?> = decks.observe(id.toDbId()).map { it?.let(DeckMapper::toDomain) }

    override suspend fun getDeck(id: String): Deck? = decks.get(id.toDbId())?.let(DeckMapper::toDomain)

    override suspend fun createDeck(
        name: String,
        type: DeckType,
        language: Lang?,
    ): String {
        val id = newId()
        val now = clock()
        val deck =
            if (type == DeckType.LANGUAGE) {
                Deck(
                    id = id,
                    name = name,
                    type = type,
                    language = language ?: Languages.DEFAULT,
                    studyMode = StudyMode.TRANSCRIPTION,
                    configuration = DeckConfiguration(ipaEnabled = true, ttsEnabled = true),
                )
            } else {
                Deck(id = id, name = name, type = type, language = null)
            }
        decks.insert(
            DeckEntity(
                id = id.toDbId(),
                name = name,
                created = now,
                modified = now,
                usn = Usn.PENDING,
                deckTypeId = DeckMapper.typeId(type),
                configuration = DeckMapper.configJson(deck),
            ),
        )
        return id
    }

    override suspend fun updateDeck(deck: Deck) {
        val now = clock()
        val deckId = deck.id.toDbId()
        db.withTransaction {
            decks.update(
                id = deckId,
                name = deck.name,
                typeId = DeckMapper.typeId(deck.type),
                config = DeckMapper.configJson(deck),
                now = now,
                usn = Usn.PENDING,
            )
            // проверить, что будет, если поменять
            // с языкового на обычный и обратно
            notes.setTypeForDeck(deckId, NoteMapper.noteTypeId(deck.type == DeckType.LANGUAGE), now)
        }
    }

    override suspend fun deleteDeck(id: String) {
        val deckId = id.toDbId()
        db.withTransaction {
            graves.graveCardsOfDeck(deckId)
            graves.graveNotesOfDeck(deckId)
            graves.graveDeck(deckId)
            decks.delete(deckId)
        }
    }

    override suspend fun resetProgress(id: String) {
        val initialEase = getDeck(id)?.configuration?.initialEase ?: DeckConfiguration().initialEase
        cards.resetDeck(id.toDbId(), initialEase, clock())
    }

    /** Лимиты «в день» применяются здесь, на уровне счётчиков. */
    private fun DeckWithCountsRow.toDomain(): DeckWithCounts {
        val d = DeckMapper.toDomain(deck)
//        val learning = minOf(learningDue, d.configuration.reviewsPerDay)
//        val review = minOf(reviewDue, d.configuration.reviewsPerDay - learning).coerceAtLeast(0)
//        val new = minOf(newTotal, d.configuration.newPerDay)
        val review = minOf(reviewDue, StudyQueue.remainingReviews(d.configuration, reviewsDone))
        val new = minOf(newTotal, StudyQueue.remainingNew(d.configuration, newDone))
        return DeckWithCounts(d, DeckCounts(learning = learningDue, new = new, review = review))
    }
}
