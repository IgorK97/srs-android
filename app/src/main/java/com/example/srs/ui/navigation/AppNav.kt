package com.example.srs.ui.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.srs.R
import com.example.srs.domain.utils.NO_ID
import com.example.srs.domain.utils.StudyMode
import com.example.srs.ui.cards.CardListScreen
import com.example.srs.ui.deckSettings.DeckSettingsScreen
import com.example.srs.ui.decks.DecksScreen
import com.example.srs.ui.editor.NoteEditorScreen
import com.example.srs.ui.help.HelpScreen
import com.example.srs.ui.settings.SettingsScreen
import com.example.srs.ui.stats.StatsScreen
import com.example.srs.ui.study.StudyScreen
import com.example.srs.ui.utils.LocalDarkTheme
import com.example.srs.ui.utils.LocalSrsColors
import kotlinx.coroutines.launch

private data class DrawerItem(
    val label: String,
    val icon: ImageVector,
    val pattern: String, // без параметра навигации, для сравнения и подсветки
    val target: String,
)

private val drawerItems =
    listOf(
        DrawerItem("Колоды", Icons.Default.List, Routes.DECKS, Routes.DECKS),
        DrawerItem("Список карточек", Icons.Default.Style, Routes.CARDS, Routes.cards(NO_ID)),
        DrawerItem("Статистика", Icons.Default.BarChart, Routes.STATS, Routes.stats(NO_ID)),
        DrawerItem("Настройки", Icons.Default.Settings, Routes.SETTINGS, Routes.SETTINGS),
        DrawerItem("Справка", Icons.Default.HelpOutline, Routes.HELP, Routes.HELP),
    )

// без экрана настроек колоды и редактирования карточки
private val drawerRoutes =
    setOf(
        Routes.DECKS,
        Routes.STUDY,
        Routes.CARDS,
        Routes.STATS,
        Routes.SETTINGS,
        Routes.HELP,
    )

private fun idArg(name: String) =
    navArgument(name) {
        type = NavType.StringType
        nullable = true
        defaultValue = null
    }

@Composable
fun AppNav() {
    val nav = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val route =
        nav
            .currentBackStackEntryAsState()
            .value
            ?.destination
            ?.route
    val openDrawer: () -> Unit = { scope.launch { drawerState.open() } }
    // suspend функции могу запускать только из корутин или иных suspend функций

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = route in drawerRoutes || drawerState.isOpen,
        drawerContent = {
            DrawerContent(currentRoute = route) { target ->
                scope.launch { drawerState.close() }
                nav.navigate(target) {
                    popUpTo(Routes.DECKS) // убрать все экраны после экрана колод из стека возврата (back stack)
                    launchSingleTop = true // не плодить дубликаты
                }
            }
        },
    ) {
        Box(Modifier.fillMaxSize().background(LocalSrsColors.current.background)) {
            NavHost(navController = nav, startDestination = Routes.DECKS) {
                composable(Routes.DECKS) {
                    DecksScreen(
                        onMenu = openDrawer,
                        onStudy = { id, mode -> nav.navigate(Routes.study(id, mode)) },
                        onAddNote = { id ->
                            nav.navigate(
                                Routes.editor(
                                    NO_ID,
                                    deckId = id ?: NO_ID,
                                ),
                            )
                        },
                        onDeckSettings = { id -> nav.navigate(Routes.deckSettings(id)) },
                    )
                }

                composable(
                    Routes.STUDY,
                    arguments =
                        listOf(
                            navArgument("deckId") { type = NavType.StringType },
                            navArgument("mode") { type = NavType.StringType },
                        ),
                ) { e: NavBackStackEntry ->
                    // сущность из стека возврата
                    val deckId = e.arguments?.getString("deckId") ?: NO_ID
                    val mode =
                        StudyMode.valueOf(e.arguments?.getString("mode") ?: StudyMode.PLAIN.name)
                    StudyScreen(
                        deckId = deckId,
                        mode = mode,
                        onMenu = openDrawer,
                        onOpenDeckSettings = { nav.navigate(Routes.deckSettings(it)) },
                        onEditNote = { noteId, dId -> nav.navigate(Routes.editor(noteId, dId)) },
                        onFinished = { nav.popBackStack() },
                    )
                }

                composable(Routes.CARDS, arguments = listOf(idArg("deckId"))) { e: NavBackStackEntry ->
                    CardListScreen(
                        deckId = e.arguments?.getString("deckId") ?: NO_ID,
                        onMenu = openDrawer,
                        onAddNote = { id -> nav.navigate(Routes.editor(NO_ID, deckId = id)) },
                        onEditNote = { noteId, dId -> nav.navigate(Routes.editor(noteId, dId)) },
                    )
                }

                composable(
                    Routes.EDITOR,
                    arguments = listOf(idArg("noteId"), idArg("deckId")),
                ) { e: NavBackStackEntry ->
                    NoteEditorScreen(
                        noteId = e.arguments?.getString("noteId") ?: NO_ID,
                        deckId = e.arguments?.getString("deckId") ?: NO_ID,
                        onBack = { nav.popBackStack() },
                    )
                }

                composable(Routes.DECK_SETTINGS, arguments = listOf(idArg("deckId"))) { e: NavBackStackEntry ->
                    DeckSettingsScreen(
                        deckId = e.arguments?.getString("deckId") ?: NO_ID,
                        onBack = { nav.popBackStack() },
                        onDeleted = { nav.popBackStack(Routes.DECKS, inclusive = false) },
                    )
                }

                composable(Routes.STATS, arguments = listOf(idArg("deckId"))) { e: NavBackStackEntry ->
                    StatsScreen(
                        deckId = e.arguments?.getString("deckId") ?: NO_ID,
                        onMenu = openDrawer,
                    )
                }

                composable(Routes.SETTINGS) { SettingsScreen(onMenu = openDrawer) }
                composable(Routes.HELP) { HelpScreen(onMenu = openDrawer) }
            }
        }
    }
}

@Composable
private fun DrawerContent(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
) {
    val c = LocalSrsColors.current
    val isDark = LocalDarkTheme.current
    val logoRes = if (isDark) R.drawable.logo_dark else R.drawable.logo_light
    ModalDrawerSheet(drawerContainerColor = c.background) {
        Box(
            Modifier.fillMaxWidth().height(150.dp).background(if (!isDark) c.background else Color(23, 26, 31)),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = logoRes),
                contentDescription = "Логотип приложения",
                modifier = Modifier.size(100.dp),
                contentScale = ContentScale.FillHeight,
            )
        }
        HorizontalDivider(color = c.divider)
        Spacer(Modifier.height(8.dp))
        drawerItems.forEach { item ->
            NavigationDrawerItem(
                label = { Text(item.label, fontWeight = FontWeight.Bold) },
                icon = { Icon(item.icon, null) },
                selected = currentRoute == item.pattern,
                onClick = { onNavigate(item.target) },
                colors =
                    NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = c.selected,
                        unselectedContainerColor = c.background,
                        selectedTextColor = c.onSurface,
                        unselectedTextColor = c.onSurface,
                        selectedIconColor = c.onSurface,
                        unselectedIconColor = c.onSurface,
                    ),
//                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
            )
        }
    }
}
