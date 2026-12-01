package com.example.srs.data.db.entity.core

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.srs.data.db.entity.lookups.BlobStateEntity

@Entity(
    tableName = "media",
    foreignKeys = [
        ForeignKey(
            entity = BlobStateEntity::class,
            parentColumns = ["blob_state_id"],
            childColumns = ["blob_state_id"],
        ),
    ],
    indices = [Index(value = ["file_name"], unique = true), Index("blob_state_id")],
)
data class MediaEntity(
    @PrimaryKey @ColumnInfo(name = "media_id") val id: ByteArray,
    @ColumnInfo(name = "file_name") val fileName: String,
    val created: Long,
    val modified: Long,
    val sha1: String,
    val size: Long,
    val usn: Long,
    val deleted: Boolean,
    @ColumnInfo(name = "blob_state_id") val blobStateId: Int,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as MediaEntity

        if (created != other.created) return false
        if (modified != other.modified) return false
        if (size != other.size) return false
        if (usn != other.usn) return false
        if (deleted != other.deleted) return false
        if (blobStateId != other.blobStateId) return false
        if (!id.contentEquals(other.id)) return false
        if (fileName != other.fileName) return false
        if (sha1 != other.sha1) return false

        return true
    }

    override fun hashCode(): Int {
        var result = created.hashCode()
        result = 31 * result + modified.hashCode()
        result = 31 * result + size.hashCode()
        result = 31 * result + usn.hashCode()
        result = 31 * result + deleted.hashCode()
        result = 31 * result + blobStateId
        result = 31 * result + id.contentHashCode()
        result = 31 * result + fileName.hashCode()
        result = 31 * result + sha1.hashCode()
        return result
    }
}
