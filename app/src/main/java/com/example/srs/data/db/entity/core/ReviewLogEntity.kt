package com.example.srs.data.db.entity.core

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.srs.data.db.entity.lookups.AnswerTypeEntity
import com.example.srs.data.db.entity.lookups.ReviewTypeEntity

@Entity(
    tableName = "review_log",
    foreignKeys = [
        ForeignKey(
            entity = CardEntity::class,
            parentColumns = ["card_id"],
            childColumns = ["card_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
        ForeignKey(
            entity = ReviewTypeEntity::class,
            parentColumns = ["review_type_id"],
            childColumns = ["review_type_id"],
        ),
        ForeignKey(
            entity = AnswerTypeEntity::class,
            parentColumns = ["answer_type_id"],
            childColumns = ["answer_type_id"],
        ),
    ],
    indices = [Index("card_id"), Index("review_date"), Index("review_type_id"), Index("answer_type_id")],
)
data class ReviewLogEntity(
    @PrimaryKey @ColumnInfo(name = "revlog_id") val id: ByteArray,
    /** NULL, если карточку удалили: история повторений остаётся. */
    @ColumnInfo(name = "card_id") val cardId: ByteArray?,
    val usn: Long,
    /** Сколько миллисекунд пользователь отвечал. */
    @ColumnInfo(name = "time_delay") val timeDelay: Long,
    @ColumnInfo(name = "review_date") val reviewDate: Long,
    @ColumnInfo(name = "review_type_id") val reviewTypeId: Int,
    @ColumnInfo(name = "answer_type_id") val answerTypeId: Int,
    @ColumnInfo(name = "review_data") val reviewData: String?,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as ReviewLogEntity

        if (usn != other.usn) return false
        if (timeDelay != other.timeDelay) return false
        if (reviewDate != other.reviewDate) return false
        if (reviewTypeId != other.reviewTypeId) return false
        if (answerTypeId != other.answerTypeId) return false
        if (!id.contentEquals(other.id)) return false
        if (!cardId.contentEquals(other.cardId)) return false
        if (reviewData != other.reviewData) return false

        return true
    }

    override fun hashCode(): Int {
        var result = usn.hashCode()
        result = 31 * result + timeDelay.hashCode()
        result = 31 * result + reviewDate.hashCode()
        result = 31 * result + reviewTypeId
        result = 31 * result + answerTypeId
        result = 31 * result + id.contentHashCode()
        result = 31 * result + (cardId?.contentHashCode() ?: 0)
        result = 31 * result + reviewData.hashCode()
        return result
    }
}
