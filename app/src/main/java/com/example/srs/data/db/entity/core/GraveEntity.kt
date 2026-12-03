package com.example.srs.data.db.entity.core

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.example.srs.data.db.entity.lookups.EntityTypeEntity

/** «Надгробия» удалённых сущностей — понадобятся для синхронизации. */
@Entity(
    tableName = "graves",
    primaryKeys = ["entity_id", "entity_type_id"],
    foreignKeys = [
        ForeignKey(
            entity = EntityTypeEntity::class,
            parentColumns = ["entity_type_id"],
            childColumns = ["entity_type_id"],
        ),
    ],
    indices = [Index("entity_type_id")],
)
data class GraveEntity(
    @ColumnInfo(name = "entity_id") val entityId: ByteArray,
    @ColumnInfo(name = "entity_type_id") val entityTypeId: Int,
    val usn: Long,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as GraveEntity

        if (entityTypeId != other.entityTypeId) return false
        if (usn != other.usn) return false
        if (!entityId.contentEquals(other.entityId)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = entityTypeId
        result = 31 * result + usn.hashCode()
        result = 31 * result + entityId.contentHashCode()
        return result
    }
}
