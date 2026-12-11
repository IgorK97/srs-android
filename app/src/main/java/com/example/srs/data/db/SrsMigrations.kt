package com.example.srs.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.srs.data.db.entity.lookups.CardTemplates
import com.example.srs.data.db.entity.lookups.constants.QueueIds
import com.example.srs.data.db.entity.lookups.constants.StatusIds
import com.example.srs.data.db.entity.lookups.constants.Usn
import com.example.srs.data.mappers.toDbId
import com.example.srs.domain.models.DeckConfiguration
import com.example.srs.domain.utils.newId
import org.json.JSONObject

/**
 * Все миграции схемы
 */
object SrsMigrations {
    /** Добавление шага изучения для карточки */
    val MIGRATION_1_2: Migration =
        object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE cards ADD COLUMN learning_step INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    "UPDATE collection SET schema_version = 2 " +
                        "WHERE id = 1",
                )
            }
        }

    /**
     * У каждой заметки при создании стандартной карточки теперь создается две карточки при создании заметки,
     * Заметок пока не было, поэтому только изменил версию схемы
     * Object expression
     */
    val MIGRATION_2_3: Migration =
        object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE collection SET schema_version = 3 WHERE id = 1")
            }
        }

    val ALL: Array<Migration> = arrayOf(MIGRATION_1_2, MIGRATION_2_3)
}
