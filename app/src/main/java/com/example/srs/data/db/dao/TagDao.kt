package com.example.srs.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.srs.data.db.entity.core.NoteTagEntity
import com.example.srs.data.db.entity.core.TagEntity
import kotlinx.coroutines.flow.Flow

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
