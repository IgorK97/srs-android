@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.example.srs.di

import android.content.Context
import android.content.pm.ApplicationInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.srs.data.*
import com.example.srs.data.db.DatabaseFactory
import com.example.srs.data.fakes.FakeIpaGenerator
import com.example.srs.data.fakes.FakePronunciationAnalyzer
import com.example.srs.data.repository.RoomDeckRepository
import com.example.srs.data.repository.RoomNoteRepository
import com.example.srs.data.repository.RoomStatsRepository
import com.example.srs.data.settings.PrefsSettingsRepository
import com.example.srs.data.settings.StaticLanguageProvider
import com.example.srs.data.speech.AndroidSpeechPlayer
import com.example.srs.domain.contracts.Scheduler
import com.example.srs.domain.contracts.repos.DeckRepository
import com.example.srs.domain.contracts.repos.NoteRepository
import com.example.srs.domain.contracts.repos.SettingsRepository
import com.example.srs.domain.contracts.repos.StatsRepository
import com.example.srs.domain.contracts.speech.IpaGenerator
import com.example.srs.domain.contracts.speech.LanguageProvider
import com.example.srs.domain.contracts.speech.PronunciationAnalyzer
import com.example.srs.domain.contracts.speech.SpeechPlayer
import com.example.srs.domain.services.SimpleScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * «Корень композиции». ЕДИНСТВЕННОЕ место, где выбираются реализации.
 * Хотите заменить заглушку FSRS на настоящий алгоритм — поменяйте строку со scheduler.
 */
class AppContainer(
    context: Context,
) {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val database = DatabaseFactory.create(context) // Room/SQLite: файл databases/srs.db

    val deckRepository: DeckRepository = RoomDeckRepository(database)
    val noteRepository: NoteRepository = RoomNoteRepository(database)
    val statsRepository: StatsRepository = RoomStatsRepository(database)
    val settingsRepository: SettingsRepository = PrefsSettingsRepository(context)

    val scheduler: Scheduler = SimpleScheduler()
    val languageProvider: LanguageProvider = StaticLanguageProvider()
    val ipaGenerator: IpaGenerator = FakeIpaGenerator()
    val pronunciationAnalyzer: PronunciationAnalyzer = FakePronunciationAnalyzer()
    val speechPlayer: SpeechPlayer = AndroidSpeechPlayer(context)

    init {
        // Демо-данные — только в отладочной сборке и один раз (флаг в SharedPreferences).
        val debuggable = context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        val prefs = context.getSharedPreferences("app_state", Context.MODE_PRIVATE)
        if (debuggable && !prefs.getBoolean("demo_seeded", false)) {
            prefs.edit().putBoolean("demo_seeded", true).apply()
            appScope.launch { DemoData.insert(deckRepository, noteRepository) }
        }
    }
}

val LocalAppContainer =
    staticCompositionLocalOf<AppContainer> {
        error("AppContainer не предоставлен")
    }

/** Создаёт ViewModel с доступом к контейнеру зависимостей. */
@Composable
inline fun <reified VM : ViewModel> appViewModel(crossinline create: (AppContainer) -> VM): VM {
    val container = LocalAppContainer.current
    return viewModel<VM>(factory = viewModelFactory { initializer<VM> { create(container) } })
}

// @file:Suppress("ktlint:standard:no-wildcard-imports")
//
// package com.example.srs.di
//
// import android.content.Context
// import androidx.compose.runtime.Composable
// import androidx.compose.runtime.staticCompositionLocalOf
// import androidx.lifecycle.ViewModel
// import androidx.lifecycle.viewmodel.compose.viewModel
// import androidx.lifecycle.viewmodel.initializer
// import androidx.lifecycle.viewmodel.viewModelFactory
// import com.example.srs.data.*
// import com.example.srs.domain.*
// import com.google.firebase.firestore.local.LocalStore
// import kotlinx.coroutines.CoroutineScope
// import kotlinx.coroutines.Dispatchers
// import kotlinx.coroutines.SupervisorJob
// import java.io.File
//
// /**
// * «Корень композиции». ЕДИНСТВЕННОЕ место, где выбираются реализации.
// * Хотите заменить заглушку FSRS на настоящий алгоритм — поменяйте строку со scheduler.
// */
// class AppContainer(
//    context: Context,
// ) {
//    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
//    private val store = LocalStore(File(context.filesDir, "srs_data.json"), appScope)
//
//    val deckRepository: DeckRepository = LocalDeckRepository(store)
//    val noteRepository: NoteRepository = LocalNoteRepository(store)
//    val statsRepository: StatsRepository = LocalStatsRepository(store)
//    val settingsRepository: SettingsRepository = PrefsSettingsRepository(context)
//
//    val scheduler: Scheduler = StubScheduler()
//    val languageProvider: LanguageProvider = StaticLanguageProvider()
//    val ipaGenerator: IpaGenerator = FakeIpaGenerator()
//    val pronunciationAnalyzer: PronunciationAnalyzer = FakePronunciationAnalyzer()
//    val speechPlayer: SpeechPlayer = AndroidSpeechPlayer(context)
// }
//
// val LocalAppContainer =
//    staticCompositionLocalOf<AppContainer> {
//        error("AppContainer не предоставлен")
//    }
//
// /** Создаёт ViewModel с доступом к контейнеру зависимостей. */
// @Composable
// inline fun <reified VM : ViewModel> appViewModel(crossinline create: (AppContainer) -> VM): VM {
//    val container = LocalAppContainer.current
//    return viewModel<VM>(factory = viewModelFactory { initializer<VM> { create(container) } })
// }
