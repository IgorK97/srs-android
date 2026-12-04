package com.example.srs.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.srs.data.db.dao.CardDao
import com.example.srs.data.db.dao.CollectionDao
import com.example.srs.data.db.dao.DeckDao
import com.example.srs.data.db.dao.GraveDao
import com.example.srs.data.db.dao.MediaDao
import com.example.srs.data.db.dao.NoteDao
import com.example.srs.data.db.dao.TagDao
import com.example.srs.data.db.entity.core.CardEntity
import com.example.srs.data.db.entity.core.CollectionEntity
import com.example.srs.data.db.entity.core.DeckEntity
import com.example.srs.data.db.entity.core.GraveEntity
import com.example.srs.data.db.entity.core.MediaEntity
import com.example.srs.data.db.entity.core.NoteEntity
import com.example.srs.data.db.entity.core.NoteMediaEntity
import com.example.srs.data.db.entity.core.NoteTagEntity
import com.example.srs.data.db.entity.core.ReviewLogEntity
import com.example.srs.data.db.entity.core.TagEntity
import com.example.srs.data.db.entity.lookups.AnswerTypeEntity
import com.example.srs.data.db.entity.lookups.BlobStateEntity
import com.example.srs.data.db.entity.lookups.DeckTypeEntity
import com.example.srs.data.db.entity.lookups.EntityTypeEntity
import com.example.srs.data.db.entity.lookups.FieldEntity
import com.example.srs.data.db.entity.lookups.NoteTypeEntity
import com.example.srs.data.db.entity.lookups.QueueEntity
import com.example.srs.data.db.entity.lookups.ReviewTypeEntity
import com.example.srs.data.db.entity.lookups.StatusEntity

/**
 * Единственная точка входа в SQLite.
 *
 * Как менять схему (подробно — в SrsMigrations.kt):
 *  1. поменять @Entity;
 *  2. увеличить [version] на 1;
 *  3. написать Migration(старая, новая) и добавить в SrsMigrations.ALL;
 *  4. собрать проект — Room создаст app/schemas/.../<version>.json; закоммитить его.
 */
@Database(
    entities = [
        DeckTypeEntity::class, NoteTypeEntity::class, StatusEntity::class, QueueEntity::class,
        ReviewTypeEntity::class, AnswerTypeEntity::class, BlobStateEntity::class, EntityTypeEntity::class,
        FieldEntity::class,
        DeckEntity::class, NoteEntity::class, CardEntity::class,
        TagEntity::class, NoteTagEntity::class,
        MediaEntity::class, NoteMediaEntity::class,
        ReviewLogEntity::class, GraveEntity::class, CollectionEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class SrsDatabase : RoomDatabase() {
    abstract fun deckDao(): DeckDao

    abstract fun noteDao(): NoteDao

    abstract fun cardDao(): CardDao

    abstract fun tagDao(): TagDao

    abstract fun mediaDao(): MediaDao

    abstract fun collectionDao(): CollectionDao

    abstract fun graveDao(): GraveDao

    companion object {
        const val FILE_NAME = "srs.db"
    }
}
