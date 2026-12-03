package com.example.srs.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.srs.data.db.entity.core.CollectionEntity
import com.example.srs.data.db.entity.core.GraveEntity
import com.example.srs.data.db.entity.core.MediaEntity
import com.example.srs.data.db.entity.core.NoteMediaEntity
import com.example.srs.data.db.entity.core.NoteTagEntity
import com.example.srs.data.db.entity.core.TagEntity
import com.example.srs.data.db.entity.lookups.Usn
import kotlinx.coroutines.flow.Flow

/*
 * DAO для таблиц, которые UI пока не использует (теги, медиа, коллекция, «надгробия»).
 * Они уже готовы: когда понадобится экран тегов — остаётся написать репозиторий.
 */

@Dao
interface TagDao {
    @Query("SELECT * FROM tags ORDER BY name")
    fun observeAll(): Flow<List<TagEntity>>

    @Query("SELECT * FROM tags WHERE name = :name")
    suspend fun findByName(name: String): TagEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(tag: TagEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun attach(link: NoteTagEntity)

    @Query("DELETE FROM notes_tags WHERE note_id = :noteId AND tag_id = :tagId")
    suspend fun detach(
        noteId: ByteArray,
        tagId: ByteArray,
    )

    @Query(
        "SELECT t.* FROM tags t JOIN notes_tags nt ON nt.tag_id = t.tag_id " +
            "WHERE nt.note_id = :noteId ORDER BY t.name",
    )
    fun observeForNote(noteId: ByteArray): Flow<List<TagEntity>>
}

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

@Dao
interface CollectionDao {
    @Query("SELECT * FROM collection WHERE id = 1")
    suspend fun get(): CollectionEntity?

    @Query("SELECT * FROM collection WHERE id = 1")
    fun observe(): Flow<CollectionEntity?>

    @Query("UPDATE collection SET last_sync_at = :at, modified = :at WHERE id = 1")
    suspend fun markSynced(at: Long)
}

@Dao
interface GraveDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(grave: GraveEntity)

    @Query("SELECT * FROM graves WHERE usn = ${Usn.PENDING}")
    suspend fun pending(): List<GraveEntity>
}
