package com.example.srs.data.repository

import com.example.srs.data.db.SrsDatabase
import com.example.srs.data.db.dao.DeckWithCountsRow
import com.example.srs.data.db.entity.core.DeckEntity
import com.example.srs.data.db.entity.lookups.Usn
import com.example.srs.data.mapper.DeckMapper
import com.example.srs.domain.Deck
import com.example.srs.domain.DeckCounts
import com.example.srs.domain.DeckRepository
import com.example.srs.domain.DeckType
import com.example.srs.domain.DeckWithCounts
import com.example.srs.domain.Lang
import com.example.srs.domain.StudyQueue
import com.example.srs.domain.newId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class RoomDeckRepository(
    db: SrsDatabase,
    private val clock: () -> Long = { System.currentTimeMillis() },
) : DeckRepository {
    private val decks = db.deckDao()
    private val cards = db.cardDao()

    // flow { } вычисляет «конец сегодняшнего дня» при каждом новом подписчике.
    // (Если приложение открыто через полночь, счётчики обновятся при следующей подписке.)
    override fun observeDecks(): Flow<List<DeckWithCounts>> =
        flow {
            emitAll(decks.observeWithCounts(StudyQueue.endOfDay(clock())))
        }.map { rows -> rows.map { it.toDomain() } }

    override fun observeDeck(id: ByteArray): Flow<Deck?> = decks.observe(id).map { it?.let(DeckMapper::toDomain) }

    override suspend fun getDeck(id: ByteArray): Deck? = decks.get(id)?.let(DeckMapper::toDomain)

    override suspend fun createDeck(
        name: String,
        type: DeckType,
        language: Lang?,
    ): ByteArray {
        val id = newId()
        val now = clock()
        val deck = Deck(id = id, name = name, type = type, language = language)
        decks.insert(
            DeckEntity(
                id = id,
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
        decks.update(
            id = deck.id,
            name = deck.name,
            typeId = DeckMapper.typeId(deck.type),
            config = DeckMapper.configJson(deck),
            now = clock(),
            usn = Usn.PENDING,
        )
    }

    override suspend fun deleteDeck(id: ByteArray) = decks.delete(id)

    override suspend fun resetProgress(id: ByteArray) = cards.resetDeck(id, clock())

    /** Лимиты «в день» применяются здесь, на уровне счётчиков (SQL считает «сколько всего пора»). */
    private fun DeckWithCountsRow.toDomain(): DeckWithCounts {
        val d = DeckMapper.toDomain(deck)
        val learning = minOf(learningDue, d.reviewsPerDay)
        val review = minOf(reviewDue, d.reviewsPerDay - learning).coerceAtLeast(0)
        val new = minOf(newTotal, d.newPerDay)
        return DeckWithCounts(d, DeckCounts(learning = learning, new = new, review = review))
    }
}
