package com.example.srs.data.db

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/** Единственное место, где собирается объект БД. */
object DatabaseFactory {
    /** Файл БД: /data/data/<package>/databases/srs.db
     * (+ srs.db-wal write-ahead logging, srs.db-shm shared memory). */
    fun create(context: Context): SrsDatabase {
        val app = context.applicationContext
        return Room
            .databaseBuilder(app, SrsDatabase::class.java, SrsDatabase.FILE_NAME)
            .addCallback(SeedCallback(app))
            .addMigrations(*SrsMigrations.ALL)
            // НЕ добавляйте fallbackToDestructiveMigration(): при ошибке в миграции он молча
            // удалит все данные пользователя. Лучше пусть приложение упадёт в разработке.
            .build()
    }

    /** БД в памяти — для тестов (исчезает при закрытии). */
    fun inMemory(context: Context): SrsDatabase =
        Room
            .inMemoryDatabaseBuilder(context.applicationContext, SrsDatabase::class.java)
            .addCallback(SeedCallback(context.applicationContext))
            .allowMainThreadQueries()
            .build()
}

/** При ПЕРВОМ создании файла БД заполняет справочники из assets/db/seed_v1.sql.
 * it - неявное имя единственного параметра в лямбда-выражении в котлине */
private class SeedCallback(
    private val context: Context,
) : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        SqlScript.statements(context, "db/seed_v1.sql").forEach { db.execSQL(it) }
    }
}

/** Читает .sql из assets и делит на отдельные операторы. */
object SqlScript {
    fun statements(
        context: Context,
        assetPath: String,
    ): List<String> {
        val text =
            context.assets
                .open(assetPath)
                .bufferedReader()
                .use { it.readText() }
        return split(text)
    }

    /** Правила: строки «-- комментарий» отбрасываются; операторы разделены «;»; «;» внутри строк нельзя. */
    fun split(text: String): List<String> =
        text
            .lineSequence()
            .filterNot { it.trim().startsWith("--") }
            .joinToString("\n")
            .split(';')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
}
