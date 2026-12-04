package com.example.srs.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.srs.data.db.dao.rows.StatusCountsRow
import com.example.srs.data.db.entity.core.CardEntity
import com.example.srs.data.db.entity.core.ReviewLogEntity
import com.example.srs.data.db.entity.lookups.AnswerTypeIds
import com.example.srs.data.db.entity.lookups.QueueIds
import com.example.srs.data.db.entity.lookups.ReviewTypeIds
import com.example.srs.data.db.entity.lookups.StatusIds
import com.example.srs.data.db.entity.lookups.Usn
import kotlinx.coroutines.flow.Flow

@Dao
abstract class CardDao {
    @Query("SELECT * FROM cards WHERE note_id = :noteId AND ordinal = 0")
    abstract suspend fun getMainCard(noteId: ByteArray): CardEntity?

    @Query(
        "UPDATE cards SET status_id = :statusId, queue_id = :queueId, due = :due, " +
            "scheduler_data = :schedulerData, reps = :reps, lapses = :lapses, " +
            "last_review_at = :now, modified = :now, factor = :factor, usn = ${Usn.PENDING}," +
            "learning_step = :learningStep WHERE card_id = :cardId",
    )
    abstract suspend fun updateAfterReview(
        cardId: ByteArray,
        statusId: Int,
        queueId: Int,
        due: Long?,
        schedulerData: String?,
        reps: Int,
        lapses: Int,
        now: Long,
        factor: Double = 2.5,
        learningStep: Long = 0,
    )

    @Insert
    abstract suspend fun insertLog(log: ReviewLogEntity)

    /**
     * Ответ на карточку: обновляет карточку И пишет строку в review_log — одной транзакцией.
     * Тип повторения определяется по статусу карточки ДО ответа.
     */
    @Transaction
    open suspend fun applyReview(
        noteId: ByteArray,
        answerTypeId: Int,
        timeTakenMs: Long,
        newStatusId: Int,
        newQueueId: Int,
        due: Long?,
        schedulerData: String?,
        now: Long,
        logId: ByteArray,
        learningStep: Long,
        factor: Double,
    ) {
        val card = getMainCard(noteId) ?: return
        val reviewType =
            when (card.statusId) {
                StatusIds.REVIEW -> ReviewTypeIds.REVIEW
                StatusIds.RELEARNING -> ReviewTypeIds.RELEARN
                else -> ReviewTypeIds.LEARN
            }
        val lapsed = answerTypeId == AnswerTypeIds.AGAIN && card.statusId == StatusIds.REVIEW
        updateAfterReview(
            cardId = card.id,
            statusId = newStatusId,
            queueId = newQueueId,
            due = due,
            schedulerData = schedulerData,
            reps = card.reps + 1,
            lapses = card.lapses + if (lapsed) 1 else 0,
            now = now,
            factor = factor,
            learningStep = learningStep,
        )
        insertLog(
            ReviewLogEntity(
                id = logId,
                cardId = card.id,
                usn = Usn.PENDING,
                timeDelay = timeTakenMs,
                reviewDate = now,
                reviewTypeId = reviewType,
                answerTypeId = answerTypeId,
                reviewData = schedulerData,
            ),
        )
    }

    /** «Сбросить прогресс колоды»: все карточки снова новые. Журнал повторений сохраняется. */
    @Query(
        "UPDATE cards SET status_id = ${StatusIds.NEW}, queue_id = ${QueueIds.NEW}, due = NULL, reps = 0, lapses = 0, " +
            "last_review_at = NULL, scheduler_data = NULL, modified = :now, usn = ${Usn.PENDING}," +
            "learning_step = 0 " +
            "WHERE note_id IN (SELECT note_id FROM notes WHERE deck_id = :deckId)",
    )
    abstract suspend fun resetDeck(
        deckId: ByteArray,
        now: Long,
    )

    @Query(
        "SELECT " +
            "COALESCE(SUM(CASE WHEN c.status_id = ${StatusIds.NEW} THEN 1 ELSE 0 END), 0) AS new_count, " +
            "COALESCE(SUM(CASE WHEN c.status_id = ${StatusIds.REVIEW} " +
            "AND COALESCE(c.due, :now) - :now < :matureMs THEN 1 ELSE 0 END), 0) AS young, " +
            "COALESCE(SUM(CASE WHEN c.status_id = ${StatusIds.REVIEW} " +
            "AND COALESCE(c.due, :now) - :now >= :matureMs THEN 1 ELSE 0 END), 0) AS mature, " +
            "COALESCE(SUM(CASE WHEN c.status_id IN (${StatusIds.LEARNING}, ${StatusIds.RELEARNING}) " +
            "THEN 1 ELSE 0 END), 0) AS learning " +
            "FROM cards c JOIN notes n ON n.note_id = c.note_id WHERE n.deck_id = :deckId",
    )
    abstract fun observeStatusCounts(
        deckId: ByteArray,
        now: Long,
        matureMs: Long,
    ): Flow<StatusCountsRow>
}
