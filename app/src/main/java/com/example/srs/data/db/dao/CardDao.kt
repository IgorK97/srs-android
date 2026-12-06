package com.example.srs.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.srs.data.db.dao.rows.CARD_ROW_SELECT
import com.example.srs.data.db.dao.rows.CardRow
import com.example.srs.data.db.dao.rows.ReviewDayRow
import com.example.srs.data.db.dao.rows.StatusCountsRow
import com.example.srs.data.db.entity.core.CardEntity
import com.example.srs.data.db.entity.core.ReviewLogEntity
import com.example.srs.data.db.entity.lookups.constants.QueueIds
import com.example.srs.data.db.entity.lookups.constants.ReviewTypeIds
import com.example.srs.data.db.entity.lookups.constants.StatusIds
import com.example.srs.data.db.entity.lookups.constants.Usn
import kotlinx.coroutines.flow.Flow

@Dao
abstract class CardDao {
    // Карточка в изучении (learning.relearning), срок наступил. Дневным лимитом повторений НЕ ограничиваются:
    // иначе карточка, которую только начали учить, пропала бы из очереди посреди изучения
    @Query(
        "$CARD_ROW_SELECT WHERE n.deck_id = :deckId " +
            "AND c.status_id IN (${StatusIds.LEARNING}, ${StatusIds.RELEARNING}) " +
            "AND COALESCE(c.due, 0) <= :cutoff ORDER BY c.due",
    )
    abstract suspend fun learningRows(
        deckId: ByteArray,
        cutoff: Long,
    ): List<CardRow>

    // Карточки на повторение, срок наступил, самые просроченные первыми
    @Query(
        "$CARD_ROW_SELECT WHERE n.deck_id = :deckId AND c.status_id = ${StatusIds.REVIEW} " +
            "AND COALESCE(c.due, 0) <= :cutoff ORDER BY c.due LIMIT :limit",
    )
    abstract suspend fun reviewRows(
        deckId: ByteArray,
        cutoff: Long,
        limit: Int,
    ): List<CardRow>

    // Сколько карточек колоды впервые получили ответ сегодня (= потрачено из дневного лимита новых)
    @Query(
        "SELECT COUNT(*) FROM cards c JOIN notes n ON n.note_id = c.note_id WHERE n.deck_id = :deckId " +
            "AND EXISTS (SELECT 1 FROM review_log l WHERE l.card_id = c.card_id AND l.review_date>=:dayStart) " +
            "AND NOT EXISTS (SELECT 1 FROM review_log l2 WHERE l2.card_id = c.card_id AND l2.review_date < :dayStart)",
    )
    abstract suspend fun newIntroducedToday(
        deckId: ByteArray,
        dayStart: Long,
    ): Int

    @Query(
        "SELECT COUNT(DISTINCT l.card_id) FROM review_log l " +
            "JOIN cards c ON c.card_id = l.card_id JOIN notes n ON n.note_id = c.note_id " +
            "WHERE n.deck_id = :deckId AND l.review_type_id = ${ReviewTypeIds.REVIEW} AND l.review_date >= :dayStart",
    )
    abstract suspend fun reviewedToday(
        deckId: ByteArray,
        dayStart: Long,
    ): Int

    // Все карточки колоды, сгруппированные по заметке
    @Query("$CARD_ROW_SELECT WHERE n.deck_id = :deckId ORDER BY n.created, n.note_id, c.ordinal")
    abstract fun observeRows(deckId: ByteArray): Flow<List<CardRow>>

    @Query("$CARD_ROW_SELECT WHERE c.card_id IN (:ids)")
    abstract suspend fun getRows(ids: List<ByteArray>): List<CardRow>

    @Query("SELECT * FROM cards WHERE card_id = :cardId")
    abstract suspend fun getById(cardId: ByteArray): CardEntity?

    // карточки, которые пора показать (не новые, срок наступил), самые просроченные первыми
    @Query(
        "$CARD_ROW_SELECT WHERE n.deck_id = :deckId AND c.status_id != ${StatusIds.NEW} " +
            "AND COALESCE(c.due, 0) <= :cutoff ORDER BY c.due LIMIT :limit",
    )
    abstract suspend fun dueRows(
        deckId: ByteArray,
        cutoff: Long,
        limit: Int,
    ): List<CardRow>

    @Query(
        "$CARD_ROW_SELECT WHERE n.deck_id = :deckId AND c.status_id = ${StatusIds.NEW} " +
            "ORDER BY n.created, n.note_id, c.ordinal LIMIT :limit",
    )
    abstract suspend fun newRows(
        deckId: ByteArray,
        limit: Int,
    ): List<CardRow>

    @Query(
        "UPDATE cards SET status_id = :statusId, queue_id = :queueId, due = :due, " +
            "last_review_at = :lastReviewAt, reps = :reps, lapses = :lapses, factor = :factor, " +
            "learning_step = :learningStep, scheduler_data = :schedulerData, " +
            "modified = :now, usn = ${Usn.PENDING} WHERE card_id = :cardId",
    )
    abstract suspend fun updateScheduling(
        cardId: ByteArray,
        statusId: Int,
        queueId: Int,
        due: Long?,
        lastReviewAt: Long?,
        reps: Long,
        lapses: Int,
        factor: Double,
        learningStep: Long,
        schedulerData: String?,
        now: Long,
    )

    @Insert
    abstract suspend fun insertLog(log: ReviewLogEntity)

    @Query("DELETE FROM review_log WHERE revlog_id = :logId")
    abstract suspend fun deleteLog(logId: ByteArray)

    // разрешает переопределять - аналог override
    @Transaction
    open suspend fun applyReview(
        cardId: ByteArray,
        answerTypeId: Int,
        timeTakenMs: Long,
        newStatusId: Int,
        newQueueId: Int,
        due: Long?,
        schedulerData: String?,
        reps: Long,
        lapses: Int,
        factor: Double,
        learningStep: Long,
        now: Long,
        logId: ByteArray,
    ) {
        val card = getById(cardId) ?: return
        val reviewType =
            when (card.statusId) {
                StatusIds.REVIEW -> ReviewTypeIds.REVIEW
                StatusIds.RELEARNING -> ReviewTypeIds.RELEARN
                else -> ReviewTypeIds.LEARN
            }
        updateScheduling(
            cardId = cardId,
            statusId = newStatusId,
            queueId = newQueueId,
            due = due,
            lastReviewAt = now,
            reps = reps,
            lapses = lapses,
            factor = factor,
            learningStep = learningStep,
            schedulerData = schedulerData,
            now = now,
        )
        insertLog(
            ReviewLogEntity(
                id = logId,
                cardId = cardId,
                usn = Usn.PENDING,
                timeDelay = timeTakenMs,
                reviewDate = now,
                reviewTypeId = reviewType,
                answerTypeId = answerTypeId,
                reviewData = schedulerData,
            ),
        )
    }

    // Отмена ответа: полное прежнее состояние карточки + ударение строки журнала
    @Transaction
    open suspend fun undoReview(
        cardId: ByteArray,
        statusId: Int,
        queueId: Int,
        due: Long?,
        lastReviewAt: Long?,
        reps: Long,
        lapses: Int,
        factor: Double,
        learningStep: Long,
        schedulerData: String?,
        logId: ByteArray,
        now: Long,
    ) {
        updateScheduling(
            cardId = cardId,
            statusId = statusId,
            queueId = queueId,
            due = due,
            lastReviewAt = lastReviewAt,
            reps = reps,
            lapses = lapses,
            factor = factor,
            learningStep = learningStep,
            schedulerData = schedulerData,
            now = now,
        )
        deleteLog(logId)
    }

    @Query(
        "UPDATE cards SET status_id = :statusId, queue_id = :queueId, due = :due, last_review_at = :lastReviewAt, " +
            "modified = :now, usn = ${Usn.PENDING} WHERE card_id = :cardId",
    )
    abstract suspend fun setSchedule(
        cardId: ByteArray,
        statusId: Int,
        queueId: Int,
        due: Long?,
        lastReviewAt: Long?,
        now: Long,
    )

    @Query(
        "UPDATE cards SET due = :now, modified = :now, usn = ${Usn.PENDING} " +
            "WHERE note_id IN (:noteIds) AND status_id != ${StatusIds.NEW}",
    )
    abstract suspend fun rescheduleChunk(
        noteIds: List<ByteArray>,
        now: Long,
    )

    @Query(
        "UPDATE cards SET status_id = ${StatusIds.NEW}, queue_id = ${QueueIds.NEW}, due = NULL, reps = 0, lapses = 0, " +
            "last_review_at = NULL, scheduler_data = NULL, factor = :initialEase, learning_step = 0, " +
            "modified = :now, usn = ${Usn.PENDING} " +
            "WHERE note_id IN (SELECT note_id FROM notes WHERE deck_id = :deckId)",
    )
    abstract suspend fun resetDeck(
        deckId: ByteArray,
        initialEase: Double,
        now: Long,
    )

    @Query(
        "SELECT " +
            "COALESCE(SUM(CASE WHEN c.status_id = ${StatusIds.NEW} THEN 1 ELSE 0 END), 0) AS new_count, " +
            "COALESCE(SUM(CASE WHEN c.status_id = ${StatusIds.REVIEW} " +
            "AND COALESCE(c.due - c.last_review_at, 0) < :matureMs THEN 1 ELSE 0 END), 0) As young, " +
            "COALESCE(SUM(CASE WHEN c.status_id = ${StatusIds.REVIEW} " +
            "AND COALESCE(c.due - c.last_review_at, 0) >= :matureMs THEN 1 ELSE 0 END), 0) AS mature, " +
            "COALESCE(SUM(CASE WHEN c.status_id IN (${StatusIds.LEARNING}, ${StatusIds.RELEARNING}) " +
            "THEN 1 ELSE 0 END), 0) AS learning " +
            "FROM cards c JOIN notes n ON n.note_id = c.note_id WHERE n.deck_id = :deckId",
    )
    abstract fun observeStatusCounts(
        deckId: ByteArray,
        matureMs: Long,
    ): Flow<StatusCountsRow>

    @Query(
        "SELECT n.created FROM cards c JOIN notes n ON n.note_id = c.note_id " +
            "WHERE n.deck_id = :deckId AND n.created >= :since",
    )
    abstract fun observeCreatedSince(
        deckId: ByteArray,
        since: Long,
    ): Flow<List<Long>>

    @Query(
        "SELECT l.review_date AS review_date, l.review_type_id AS review_type_id FROM review_log l " +
            "JOIN cards c ON c.card_id = l.card_id JOIN notes n ON n.note_id = c.note_id " +
            "WHERE n.deck_id = :deckId AND l.review_date >= :since " +
            "AND l.review_type_id IN (${ReviewTypeIds.LEARN}, ${ReviewTypeIds.REVIEW}, ${ReviewTypeIds.RELEARN})",
    )
    abstract fun observeReviewsSince(
        deckId: ByteArray,
        since: Long,
    ): Flow<List<ReviewDayRow>>
}
