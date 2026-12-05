package com.example.srs.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.srs.data.db.entity.core.MediaEntity
import com.example.srs.data.db.entity.core.NoteMediaEntity
import com.example.srs.data.db.entity.lookups.constants.Usn
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaDao {
    @Insert
    suspend fun insert(media: MediaEntity)

    @Query("SELECT * FROM media WHERE file_name = :fileName")
    suspend fun findByFileName(fileName: String): MediaEntity?

    @Query("SELECT * FROM media WHERE media_id = :id")
    suspend fun get(id: ByteArray): MediaEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun attach(link: NoteMediaEntity)

    @Query(
        "SELECT m.* FROM media m JOIN notes_media nm ON nm.media_id = m.media_id " +
            "WHERE nm.note_id = :noteId AND m.deleted = 0",
    )
    fun observeForNote(noteId: ByteArray): Flow<List<MediaEntity>>

    /** Файл не удаляем из таблицы сразу: запись нужна, чтобы при синхронизации сообщить об удалении. */
    @Query("UPDATE media SET deleted = 1, modified = :now, usn = ${Usn.PENDING} WHERE media_id = :id")
    suspend fun markDeleted(
        id: ByteArray,
        now: Long,
    )
}
