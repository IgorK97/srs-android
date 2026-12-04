package com.example.srs.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Все миграции схемы. Room сам определяет по PRAGMA user_version, какие из них нужно применить.
 * Пока версия 1, этот файл пустой, потом самостоятельно необходимо заполнить, если есть изменения.
 * Room его не заполняет.
 *
 * Пример — версия 2 добавляет в cards столбец stability (для FSRS):
 *
 *     val MIGRATION_1_2 = object : Migration(1, 2) {
 *         override fun migrate(db: SupportSQLiteDatabase) {
 *             db.execSQL("ALTER TABLE cards ADD COLUMN stability REAL")       // 1. сама правка схемы
 *             db.execSQL("UPDATE collection SET schema_version = 2, " +       // 2. наша таблица collection
 *                 "schema_changed = CAST(strftime('%s','now') AS INTEGER) * 1000 WHERE id = 1")
 *         }
 *     }
 *     val ALL: Array<Migration> = arrayOf(MIGRATION_1_2)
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

    val ALL: Array<Migration> = arrayOf(MIGRATION_1_2)
}
