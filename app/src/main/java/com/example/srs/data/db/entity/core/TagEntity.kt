package com.example.srs.data.db.entity.core

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "tags", indices = [Index(value = ["name"], unique = true)])
data class TagEntity(
    @PrimaryKey @ColumnInfo(name = "tag_id") val id: ByteArray,
    @ColumnInfo val name: String,
    val usn: Long,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as TagEntity

        if (usn != other.usn) return false
        if (!id.contentEquals(other.id)) return false
        if (name != other.name) return false

        return true
    }

    override fun hashCode(): Int {
        var result = usn.hashCode()
        result = 31 * result + id.contentHashCode()
        result = 31 * result + name.hashCode()
        return result
    }
}
