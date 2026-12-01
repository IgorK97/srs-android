package com.example.srs.data.db.entity.core

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.srs.data.db.entity.lookups.DeckTypeEntity

/** Время везде — миллисекунды Unix-эпохи (UTC).
 * Идентификаторы данных — UUID-блобы. */

@Entity(
    tableName = "decks",
    foreignKeys = [
        ForeignKey(
            entity = DeckTypeEntity::class,
            parentColumns = ["deck_type_id"],
            childColumns = ["deck_type_id"],
        ),
    ],
    indices = [Index("deck_type_id"), Index("deck_name")],
)
data class DeckEntity(
    @PrimaryKey @ColumnInfo(name = "deck_id") val id: ByteArray,
    @ColumnInfo(name = "deck_name") val name: String,
    val created: Long,
    val modified: Long,
    val usn: Long,
    @ColumnInfo(name = "deck_type_id") val deckTypeId: Int,
    /** json: язык, режим обучения, лимиты в день и т.д. */
    val configuration: String,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as DeckEntity

        if (created != other.created) return false
        if (modified != other.modified) return false
        if (usn != other.usn) return false
        if (deckTypeId != other.deckTypeId) return false
        if (!id.contentEquals(other.id)) return false
        if (name != other.name) return false
        if (configuration != other.configuration) return false

        return true
    }

    override fun hashCode(): Int {
        var result = created.hashCode()
        result = 31 * result + modified.hashCode()
        result = 31 * result + usn.hashCode()
        result = 31 * result + deckTypeId
        result = 31 * result + id.contentHashCode()
        result = 31 * result + name.hashCode()
        result = 31 * result + configuration.hashCode()
        return result
    }
}
