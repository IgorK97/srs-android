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
 * Все миграции схемы. Room сам определяет по PRAGMA user_version, какие из них нужно применить.
 * Пока версия 1, этот файл пустой, потом самостоятельно необходимо заполнить, если есть изменения.
 * Room его не заполняет.
 *
 * Правила:
 *  - миграцию, попавшую в релиз, больше НИКОГДА не редактируют: пишут новую;
 *  - столбец, добавленный через ALTER TABLE ADD COLUMN, обязан совпадать с @Entity
 *    (тип, NOT NULL, DEFAULT), иначе Room при открытии БД бросит IllegalStateException;
 *  - SQLite не умеет менять тип столбца и удалять ограничения: делается «пересоздание таблицы»
 *    (CREATE new → INSERT … SELECT → DROP old → ALTER TABLE new RENAME TO old → пересоздать индексы);
 *  - для простых случаев (добавить/удалить столбец, переименовать) есть @Database(autoMigrations = …);
 *  - не забудьте обновить seed для НОВЫХ установок (assets/db) и обновить справочники в миграции
 *    для существующих (INSERT OR IGNORE INTO statuses …).
 */
object SrsMigrations {
    val MIGRATION_1_2 =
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
     * Версия 3: у каждой заметки 2 карточки (прямая и обратная) - по крайней мере, на данный момент. Схема таблиы та же,
     * но у уже существующих заметок есть только ordinal = 0 - нужно добавить недостающую
     */
    val MIGRATION_2_3 =
        object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val now = System.currentTimeMillis()
                val missing = mutableListOf<Pair<ByteArray, Double>>()
                db
                    .query(
                        "SELECT n.note_id, d.configuration FROM notes n JOIN decks d ON d.deck_id = n.deck_id " +
                            "WHERE NOT EXISTS (SELECT 1 FROM cards c WHERE c.note_id = n.note_id " +
                            "AND c.ordinal = ${CardTemplates.REVERSE})",
                    ).use { c ->
                        while (c.moveToNext()) {
                            val ease =
                                runCatching { JSONObject(c.getString(1)).getDouble("initialEase") }
                                    .getOrDefault(DeckConfiguration().initialEase)
                            missing += c.getBlob(0) to ease
                        }
                    }
                missing.forEach { (noteId, ease) ->
                    db.execSQL(
                        "INSERT INTO cards(card_id, note_id, ordinal, usn, modified, last_review_at, status_id, queue_id, " +
                            "due, reps, lapses, factor, learning_step, scheduler_data) " +
                            "VALUES (?, ?, ${CardTemplates.REVERSE}, ${Usn.PENDING}, ?, NULL, ${StatusIds.NEW}, " +
                            "${QueueIds.NEW}, NULL, 0, 0, ?, 0, NULL)",
                        arrayOf<Any?>(newId().toDbId(), noteId, now, ease),
                    )
                }
                db.execSQL("UPDATE collection SET schema_version = 3 WHERE id = 1")
            }
        }

    val ALL: Array<Migration> = arrayOf(MIGRATION_1_2, MIGRATION_2_3)
}
