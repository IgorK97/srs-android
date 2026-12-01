@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.example.srs.di

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.srs.data.*
import com.example.srs.domain.*
import com.google.firebase.firestore.local.LocalStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.io.File

/**
 * «Корень композиции». ЕДИНСТВЕННОЕ место, где выбираются реализации.
 * Хотите заменить заглушку FSRS на настоящий алгоритм — поменяйте строку со scheduler.
 */
class AppContainer(
    context: Context,
) {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val store = LocalStore(File(context.filesDir, "srs_data.json"), appScope)

    val deckRepository: DeckRepository = LocalDeckRepository(store)
    val noteRepository: NoteRepository = LocalNoteRepository(store)
    val statsRepository: StatsRepository = LocalStatsRepository(store)
    val settingsRepository: SettingsRepository = PrefsSettingsRepository(context)

    val scheduler: Scheduler = StubScheduler()
    val languageProvider: LanguageProvider = StaticLanguageProvider()
    val ipaGenerator: IpaGenerator = FakeIpaGenerator()
    val pronunciationAnalyzer: PronunciationAnalyzer = FakePronunciationAnalyzer()
    val speechPlayer: SpeechPlayer = AndroidSpeechPlayer(context)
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
