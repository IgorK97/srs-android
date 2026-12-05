package com.example.srs.data.db.dao.rows

import androidx.room.ColumnInfo

const val CARD_ROW_SELECT =
    "SELECT c.card_id AS card_id, c.note_id AS note_id, c.ordinal AS ordinal, " +
        "c.last_review_at AS last_review_at, c.status_id AS status_id, c.due as due, " +
        "c.reps AS reps, c.lapses AS lapses, c.factor as factor, c.learning_step as learning_step, " +
        "c.scheduler_data as scheduler_data, " +
        "n.deck_id as deck_id, n.fields as fields, n.created as created " +
        "FROM cards c JOIN notes n ON n.note_id = c.note_id"

/** Заметка вместе с её основной карточкой (ordinal = 0). */
data class CardRow(
    @ColumnInfo(name = "card_id") val cardId: ByteArray,
    @ColumnInfo(name = "note_id") val noteId: ByteArray,
    val ordinal: Int,
    @ColumnInfo(name = "last_review_at") val lastReviewAt: Long?,
    @ColumnInfo(name = "status_id") val statusId: Int,
    val due: Long?,
    val reps: Long,
    val lapses: Int,
    val factor: Double,
    @ColumnInfo(name = "learning_step") val learningStep: Long,
    @ColumnInfo(name = "scheduler_data") val schedulerData: String?,
    @ColumnInfo(name = "deck_id") val deckId: ByteArray,
    val fields: String,
    val created: Long,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as CardRow

        if (created != other.created) return false
        if (statusId != other.statusId) return false
        if (due != other.due) return false
        if (!noteId.contentEquals(other.noteId)) return false
        if (!deckId.contentEquals(other.deckId)) return false
        if (fields != other.fields) return false
        if (!cardId.contentEquals(other.cardId)) return false
        if (schedulerData != other.schedulerData) return false
        if (learningStep != other.learningStep) return false
        if (factor != other.factor) return false
        if (lapses != other.lapses) return false
        if (reps != other.reps) return false
        if (lastReviewAt != other.lastReviewAt) return false
        if (ordinal != other.ordinal) return false

        return true
    }

    override fun hashCode(): Int {
        var result = lapses
        result = 31 * result + fields.hashCode()
        result = 31 * result + created.hashCode()
        result = 31 * result + learningStep.hashCode()
        result = 31 * result + factor.hashCode()
        result = 31 * result + reps.hashCode()
        result = 31 * result + lastReviewAt.hashCode()
        result = 31 * result + ordinal
        result = 31 * result + statusId
        result = 31 * result + due.hashCode()
        result = 31 * result + noteId.contentHashCode()
        result = 31 * result + deckId.contentHashCode()
        result = 31 * result + fields.hashCode()
        result = 31 * result + cardId.contentHashCode()
        result = 31 * result + schedulerData.hashCode()
        return result
    }
}
