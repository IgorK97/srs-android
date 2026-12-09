package com.example.srs.di

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.srs.data.db.DatabaseFactory
import com.example.srs.data.ipa.EspeakIpaGenerator
import com.example.srs.data.repository.RoomCardRepository
import com.example.srs.data.repository.RoomDeckRepository
import com.example.srs.data.repository.RoomNoteRepository
import com.example.srs.data.repository.RoomStatsRepository
import com.example.srs.data.settings.PrefsSettingsRepository
import com.example.srs.data.settings.StaticLanguageProvider
import com.example.srs.domain.contracts.Scheduler
import com.example.srs.domain.contracts.repos.CardRepository
import com.example.srs.domain.contracts.repos.DeckRepository
import com.example.srs.domain.contracts.repos.NoteRepository
import com.example.srs.domain.contracts.repos.SettingsRepository
import com.example.srs.domain.contracts.repos.StatsRepository
import com.example.srs.domain.contracts.speech.IpaGenerator
import com.example.srs.domain.contracts.speech.LanguageProvider
import com.example.srs.domain.services.SimpleScheduler

class AppContainer(
    context: Context,
) {
    val database = DatabaseFactory.create(context)
    val deckRepository: DeckRepository = RoomDeckRepository(database)
    val noteRepository: NoteRepository = RoomNoteRepository(database)
    val cardRepository: CardRepository = RoomCardRepository(database)
    val statsRepository: StatsRepository = RoomStatsRepository(database)
    val settingsRepository: SettingsRepository = PrefsSettingsRepository(context)
    val scheduler: Scheduler = SimpleScheduler()
    val languageProvider: LanguageProvider = StaticLanguageProvider()
    val ipaGenerator: IpaGenerator = EspeakIpaGenerator(context)
}

// ProvidableCompositionLocal
val LocalAppContainer =
    staticCompositionLocalOf<AppContainer> {
        error("AppContainer не предоставлен")
    }
