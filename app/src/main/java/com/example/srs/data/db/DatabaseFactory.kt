package com.example.srs.data.db

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase.Callback
import androidx.sqlite.db.SupportSQLiteDatabase

/** Единственное место, где собирается объект БД */
object DatabaseFactory {
    fun create(context: Context): SrsDatabase {
        val appContext = context.applicationContext
        return Room
            .databaseBuilder(appContext, SrsDatabase::class.java, SrsDatabase.FILE_NAME)
            .addCallback(SeedCallback(appContext))
            .addMigrations(*SrsMigrations.ALL)
            .build()
    }

    fun inMemory(context: Context): SrsDatabase {
        val appContext = context.applicationContext
        return Room
            .inMemoryDatabaseBuilder(appContext, SrsDatabase::class.java)
            .addCallback(SeedCallback(appContext))
            .allowMainThreadQueries()
            .build()
    }
}

private class SeedCallback(
    private val context: Context,
) : Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        val text =
            context.assets
                .open("db/seed_v1.sql")
                .bufferedReader()
                .use { bufReader -> bufReader.readText() }

        val textList =
            text
                .split(';')
                .map { stringElem -> stringElem.trim() }
                .filter { stringElem -> stringElem.isNotEmpty() }

        textList.forEach { stString -> db.execSQL(stString) }
    }
}
