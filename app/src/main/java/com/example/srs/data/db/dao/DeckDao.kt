package com.example.srs.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.srs.data.db.dao.rows.DeckWithCountsRow
import com.example.srs.data.db.entity.core.DeckEntity
import com.example.srs.data.db.entity.lookups.constants.ReviewTypeIds
import com.example.srs.data.db.entity.lookups.constants.StatusIds
import kotlinx.coroutines.flow.Flow

@Dao
interface DeckDao {
    @Insert
    suspend fun insert(deck: DeckEntity)

    @Query("SELECT * FROM decks WHERE deck_id = :id")
    suspend fun get(id: ByteArray): DeckEntity?

    @Query(
        "UPDATE decks SET deck_name = :name, " +
//                "deck_type_id = :typeId, " +
            "configuration = :config, " +
            "modified = :now, usn = :usn WHERE deck_id = :id",
    )
    suspend fun update(
        id: ByteArray,
        name: String,
//        typeId: Int,
        config: String,
        now: Long,
        usn: Long,
    )

    @Query("DELETE FROM decks WHERE deck_id = :id")
    suspend fun delete(id: ByteArray)

    /**
     * Колоды со счётчиками карточек к показу
     */
    @Query(
        // выбрать все столбцы таблицы колод
        "SELECT d.*, " +
            // посчитать все карточки данной колоды в статусе новые
            // с использованием case выражения внутри функции агрегации sum
            // со значением по умолчанию 0 на случай null значения
            "COALESCE(SUM(CASE WHEN c.status_id = ${StatusIds.NEW} THEN 1 ELSE 0 END), 0) AS new_total, " +
            // условное суммирование - подсчет изучаемых и переучиваемых карточек, чье время повторения ранее переданного срока
            "COALESCE(SUM(CASE WHEN c.status_id IN (${StatusIds.LEARNING}, ${StatusIds.RELEARNING}) " +
            "AND COALESCE(c.due, 0) <= :until THEN 1 ELSE 0 END), 0) AS learning_due, " +
            // подсчет повторяемых карточек, чье время повторения ранее переданного срока
            "COALESCE(SUM(CASE WHEN c.status_id = ${StatusIds.REPETITION} " +
            "AND COALESCE(c.due, 0) <= :until THEN 1 ELSE 0 END), 0) AS review_due, " +
            // коррелированный подзапрос для каждой колоды - сколько уже повторено новых из дневных лимитов
            " (SELECT COUNT(*) FROM cards c2 JOIN notes n2 ON n2.note_id = c2.note_id " +
            "WHERE n2.deck_id = d.deck_id " +
            "AND EXISTS (SELECT 1 FROM review_log l WHERE l.card_id = c2.card_id AND l.review_date >= :dayStart) " +
            "AND NOT EXISTS (SELECT 1 FROM review_log l2 WHERE l2.card_id = c2.card_id AND l2.review_date < :dayStart)" +
            ") AS new_done, " +
            // коррелированный подзапрос - сколько уже повторено в прицнипе
            "(SELECT COUNT(DISTINCT l3.card_id) FROM review_log l3 " +
            "JOIN cards c3 ON c3.card_id = l3.card_id JOIN notes n3 ON n3.note_id = c3.note_id " +
            "WHERE n3.deck_id = d.deck_id AND l3.review_type_id = ${ReviewTypeIds.REPETITION} " +
            "AND l3.review_date >= :dayStart) AS reviews_done " +

            "FROM decks d " +
            "LEFT JOIN notes n ON n.deck_id = d.deck_id " +
            "LEFT JOIN cards c ON c.note_id = n.note_id " +
            "GROUP BY d.deck_id " +
            "ORDER BY d.created, d.deck_name",
    )
    fun observeWithCounts(
        until: Long,
        dayStart: Long,
    ): Flow<List<DeckWithCountsRow>>
}
