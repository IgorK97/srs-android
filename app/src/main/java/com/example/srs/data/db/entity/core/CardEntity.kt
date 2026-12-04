package com.example.srs.data.db.entity.core

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.srs.data.db.entity.lookups.QueueEntity
import com.example.srs.data.db.entity.lookups.StatusEntity

@Entity(
    tableName = "cards",
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["note_id"],
            childColumns = ["note_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = StatusEntity::class,
            parentColumns = ["status_id"],
            childColumns = ["status_id"],
        ),
        ForeignKey(
            entity = QueueEntity::class,
            parentColumns = ["queue_id"],
            childColumns = ["queue_id"],
        ),
    ],
    indices = [
        Index(value = ["note_id", "ordinal"], unique = true),
        Index(value = ["status_id", "due"]),
        Index("queue_id"),
    ],
)
data class CardEntity(
    @PrimaryKey @ColumnInfo(name = "card_id") val id: ByteArray,
    @ColumnInfo(name = "note_id") val noteId: ByteArray,
    val ordinal: Int,
    val usn: Long,
    val modified: Long,
    @ColumnInfo(name = "last_review_at") val lastReviewAt: Long?,
    @ColumnInfo(name = "status_id") val statusId: Int,
    @ColumnInfo(name = "queue_id") val queueId: Int,
    /** Когда карточку показать в следующий раз (мс UTC). NULL у новых. */
    val due: Long?,
    val reps: Int,
    val lapses: Int,
    val factor: Double,
    @ColumnInfo(name = "learning_step", defaultValue = "0")
    val learningStep: Long,
    /** json алгоритма интервальных повторений. */
    @ColumnInfo(name = "scheduler_data") val schedulerData: String?,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as CardEntity

        if (ordinal != other.ordinal) return false
        if (usn != other.usn) return false
        if (modified != other.modified) return false
        if (lastReviewAt != other.lastReviewAt) return false
        if (statusId != other.statusId) return false
        if (queueId != other.queueId) return false
        if (due != other.due) return false
        if (learningStep != other.learningStep) return false
        if (factor != other.factor) return false
        if (reps != other.reps) return false
        if (lapses != other.lapses) return false
        if (!id.contentEquals(other.id)) return false
        if (!noteId.contentEquals(other.noteId)) return false
        if (schedulerData != other.schedulerData) return false

        return true
    }

    override fun hashCode(): Int {
        var result = ordinal
        result = 31 * result + usn.hashCode()
        result = 31 * result + modified.hashCode()
        result = 31 * result + lastReviewAt.hashCode()
        result = 31 * result + statusId
        result = 31 * result + queueId
        result = 31 * result + due.hashCode()
        result = 31 * result + reps
        result = 31 * result + learningStep.hashCode()
        result = 31 * result + factor.hashCode()
        result = 31 * result + lapses
        result = 31 * result + id.contentHashCode()
        result = 31 * result + noteId.contentHashCode()
        result = 31 * result + schedulerData.hashCode()
        return result
    }
}
