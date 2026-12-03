@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.example.srs.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.srs.domain.NO_ID
import com.example.srs.domain.StudyMode
import com.example.srs.ui.cards.CardListScreen
import com.example.srs.ui.deckSettings.DeckSettingsScreen
import com.example.srs.ui.decks.DecksScreen
import com.example.srs.ui.editor.NoteEditorScreen
import com.example.srs.ui.settings.HelpScreen
import com.example.srs.ui.settings.SettingsScreen
import com.example.srs.ui.stats.StatsScreen
import com.example.srs.ui.study.StudyScreen
import com.example.srs.ui.theme.Srs
import kotlinx.coroutines.launch

private data class DrawerItem(
    val label: String,
    val icon: ImageVector,
    val pattern: String,
    val target: String,
)

private val drawerItems =
    listOf(
        DrawerItem("Колоды", Icons.Default.List, Routes.DECKS, Routes.DECKS),
        DrawerItem("Список карточек", Icons.Default.Style, Routes.CARDS, Routes.cards(ByteArray(0.toInt()))),
        DrawerItem("Статистика", Icons.Default.BarChart, Routes.STATS, Routes.stats(ByteArray(0.toInt()))),
        DrawerItem("Настройки", Icons.Default.Settings, Routes.SETTINGS, Routes.SETTINGS),
        DrawerItem("Справка", Icons.Default.HelpOutline, Routes.HELP, Routes.HELP),
    )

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

@Suppress("ktlint:standard:function-naming")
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

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = route in drawerRoutes || drawerState.isOpen,
        drawerContent = {
            DrawerContent(currentRoute = route) { target ->
                scope.launch { drawerState.close() }
                nav.navigate(target) {
                    popUpTo(Routes.DECKS)
                    launchSingleTop = true
                }
            }
        },
    ) {
        NavHost(navController = nav, startDestination = Routes.DECKS) {
            composable(Routes.DECKS) {
                DecksScreen(
                    onMenu = openDrawer,
                    onStudy = { id, mode -> nav.navigate(Routes.study(id, mode)) },
                    onAddNote = { id -> nav.navigate(Routes.editor(ByteArray(0.toInt()), deckId = id ?: NO_ID)) },
                )
            }

            composable(
                Routes.STUDY,
                arguments =
                    listOf(
                        navArgument("deckId") { type = NavType.StringType },
                        navArgument("mode") { type = NavType.StringType },
                    ),
            ) { e ->
                val deckId = e.arguments?.getString("deckId").toIdBytes()
                val mode = StudyMode.valueOf(e.arguments?.getString("mode") ?: StudyMode.NORMAL.name)
                StudyScreen(
                    deckId = deckId,
                    mode = mode,
                    onMenu = openDrawer,
                    onOpenDeckSettings = { nav.navigate(Routes.deckSettings(it)) },
                    onEditNote = { noteId, dId -> nav.navigate(Routes.editor(noteId, dId)) },
                    onFinished = { nav.popBackStack() },
                )
            }

            composable(Routes.CARDS, arguments = listOf(idArg("deckId"))) { e ->
                CardListScreen(
                    deckId = e.arguments?.getString("deckId").toIdBytes(),
                    onMenu = openDrawer,
                    onAddNote = { id -> nav.navigate(Routes.editor(ByteArray(0.toInt()), deckId = id)) },
                    onEditNote = { noteId, dId -> nav.navigate(Routes.editor(noteId, dId)) },
                )
            }

            composable(Routes.EDITOR, arguments = listOf(idArg("noteId"), idArg("deckId"))) { e ->
                NoteEditorScreen(
                    noteId = e.arguments?.getString("noteId").toIdBytes(),
                    deckId = e.arguments?.getString("deckId").toIdBytes(),
                    onBack = { nav.popBackStack() },
                )
            }

            composable(Routes.DECK_SETTINGS, arguments = listOf(idArg("deckId"))) { e ->
                DeckSettingsScreen(
                    deckId = e.arguments?.getString("deckId").toIdBytes(),
                    onBack = { nav.popBackStack() },
                    onDeleted = { nav.popBackStack(Routes.DECKS, inclusive = false) },
                )
            }

            composable(Routes.STATS, arguments = listOf(idArg("deckId"))) { e ->
                StatsScreen(deckId = e.arguments?.getString("deckId").toIdBytes(), onMenu = openDrawer)
            }

            composable(Routes.SETTINGS) { SettingsScreen(onMenu = openDrawer) }
            composable(Routes.HELP) { HelpScreen(onMenu = openDrawer) }
        }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun DrawerContent(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
) {
    val c = Srs.colors
    ModalDrawerSheet(drawerContainerColor = c.background) {
        // Сюда можно поставить настоящий логотип (ресурс drawable) вместо иконки.
        Box(
            Modifier.fillMaxWidth().height(150.dp).background(c.background),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Default.Style, null, Modifier.size(88.dp), tint = c.accent)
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
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
            )
        }
    }
}

// package com.example.srs.ui.navigation
//
// import androidx.compose.foundation.background
// import androidx.compose.foundation.layout.*
// import androidx.compose.material.icons.Icons
// import androidx.compose.material.icons.filled.*
// import androidx.compose.material3.*
// import androidx.compose.runtime.*
// import androidx.compose.ui.Alignment
// import androidx.compose.ui.Modifier
// import androidx.compose.ui.graphics.vector.ImageVector
// import androidx.compose.ui.text.font.FontWeight
// import androidx.compose.ui.unit.dp
// import androidx.navigation.NavType
// import androidx.navigation.compose.NavHost
// import androidx.navigation.compose.composable
// import androidx.navigation.compose.currentBackStackEntryAsState
// import androidx.navigation.compose.rememberNavController
// import androidx.navigation.navArgument
// import com.example.srs.domain.StudyMode
// import com.example.srs.ui.cards.CardListScreen
// import com.example.srs.ui.deckSettings.DeckSettingsScreen
// import com.example.srs.ui.decks.DecksScreen
// import com.example.srs.ui.editor.NoteEditorScreen
// import com.example.srs.ui.settings.HelpScreen
// import com.example.srs.ui.settings.SettingsScreen
// import com.example.srs.ui.stats.StatsScreen
// import com.example.srs.ui.study.StudyScreen
// import com.example.srs.ui.theme.Srs
// import kotlinx.coroutines.launch
//
// private data class DrawerItem(
//    val label: String,
//    val icon: ImageVector,
//    val pattern: String,
//    val target: String,
// )
//
// private val drawerItems =
//    listOf(
//        DrawerItem("Колоды", Icons.Default.List, Routes.DECKS, Routes.DECKS),
//        DrawerItem("Список карточек", Icons.Default.Style, Routes.CARDS, Routes.cards()),
//        DrawerItem("Статистика", Icons.Default.BarChart, Routes.STATS, Routes.stats()),
//        DrawerItem("Настройки", Icons.Default.Settings, Routes.SETTINGS, Routes.SETTINGS),
//        DrawerItem("Справка", Icons.Default.HelpOutline, Routes.HELP, Routes.HELP),
//    )
//
// private val drawerRoutes =
//    setOf(
//        Routes.DECKS,
//        Routes.STUDY,
//        Routes.CARDS,
//        Routes.STATS,
//        Routes.SETTINGS,
//        Routes.HELP,
//    )
//
// private fun longArg(name: String) =
//    navArgument(name) {
//        type = NavType.LongType
//        defaultValue = -1L
//    }
//
// @Composable
// fun AppNav() {
//    val nav = rememberNavController()
//    val drawerState = rememberDrawerState(DrawerValue.Closed)
//    val scope = rememberCoroutineScope()
//    val route =
//        nav
//            .currentBackStackEntryAsState()
//            .value
//            ?.destination
//            ?.route
//    val openDrawer: () -> Unit = { scope.launch { drawerState.open() } }
//
//    ModalNavigationDrawer(
//        drawerState = drawerState,
//        gesturesEnabled = route in drawerRoutes || drawerState.isOpen,
//        drawerContent = {
//            DrawerContent(currentRoute = route) { target ->
//                scope.launch { drawerState.close() }
//                nav.navigate(target) {
//                    popUpTo(Routes.DECKS)
//                    launchSingleTop = true
//                }
//            }
//        },
//    ) {
//        NavHost(navController = nav, startDestination = Routes.DECKS) {
//            composable(Routes.DECKS) {
//                DecksScreen(
//                    onMenu = openDrawer,
//                    onStudy = { id, mode -> nav.navigate(Routes.study(id, mode)) },
//                    onAddNote = { id -> nav.navigate(Routes.editor(deckId = id ?: -1)) },
//                )
//            }
//
//            composable(
//                Routes.STUDY,
//                arguments =
//                    listOf(
//                        navArgument("deckId") { type = NavType.LongType },
//                        navArgument("mode") { type = NavType.StringType },
//                    ),
//            ) { e ->
//                val deckId = e.arguments?.getByteArray("deckId") ?: ByteArray((-1L).toInt())
//                val mode = StudyMode.valueOf(e.arguments?.getString("mode") ?: StudyMode.NORMAL.name)
//                StudyScreen(
//                    deckId = deckId,
//                    mode = mode,
//                    onMenu = openDrawer,
//                    onOpenDeckSettings = { nav.navigate(Routes.deckSettings(it)) },
//                    onEditNote = { noteId, dId -> nav.navigate(Routes.editor(noteId, dId)) },
//                    onFinished = { nav.popBackStack() },
//                )
//            }
//
//            composable(Routes.CARDS, arguments = listOf(longArg("deckId"))) { e ->
//                CardListScreen(
//                    deckId = e.arguments?.getByteArray("deckId") ?: ByteArray(-1L.toInt()),
//                    onMenu = openDrawer,
//                    onAddNote = { id -> nav.navigate(Routes.editor(deckId = id)) },
//                    onEditNote = { noteId, dId -> nav.navigate(Routes.editor(noteId, dId)) },
//                )
//            }
//
//            composable(Routes.EDITOR, arguments = listOf(longArg("noteId"), longArg("deckId"))) { e ->
//                NoteEditorScreen(
//                    noteId = e.arguments?.getByteArray("noteId") ?: ByteArray(-1L.toInt()),
//                    deckId = e.arguments?.getByteArray("deckId") ?: ByteArray(-1L.toInt()),
//                    onBack = { nav.popBackStack() },
//                )
//            }
//
//            composable(Routes.DECK_SETTINGS, arguments = listOf(longArg("deckId"))) { e ->
//                DeckSettingsScreen(
//                    deckId = e.arguments?.getByteArray("deckId") ?: ByteArray(-1L.toInt()),
//                    onBack = { nav.popBackStack() },
//                    onDeleted = { nav.popBackStack(Routes.DECKS, inclusive = false) },
//                )
//            }
//
//            composable(Routes.STATS, arguments = listOf(longArg("deckId"))) { e ->
//                StatsScreen(deckId = e.arguments?.getByteArray("deckId") ?: ByteArray(-1L.toInt()), onMenu = openDrawer)
//            }
//
//            composable(Routes.SETTINGS) { SettingsScreen(onMenu = openDrawer) }
//            composable(Routes.HELP) { HelpScreen(onMenu = openDrawer) }
//        }
//    }
// }
//
// @Composable
// private fun DrawerContent(
//    currentRoute: String?,
//    onNavigate: (String) -> Unit,
// ) {
//    val c = Srs.colors
//    ModalDrawerSheet(drawerContainerColor = c.background) {
//        // Сюда можно поставить настоящий логотип (ресурс drawable) вместо иконки.
//        Box(
//            Modifier.fillMaxWidth().height(150.dp).background(c.background),
//            contentAlignment = Alignment.Center,
//        ) {
//            Icon(Icons.Default.Style, null, Modifier.size(88.dp), tint = c.accent)
//        }
//        HorizontalDivider(color = c.divider)
//        Spacer(Modifier.height(8.dp))
//        drawerItems.forEach { item ->
//            NavigationDrawerItem(
//                label = { Text(item.label, fontWeight = FontWeight.Bold) },
//                icon = { Icon(item.icon, null) },
//                selected = currentRoute == item.pattern,
//                onClick = { onNavigate(item.target) },
//                colors =
//                    NavigationDrawerItemDefaults.colors(
//                        selectedContainerColor = c.selected,
//                        unselectedContainerColor = c.background,
//                        selectedTextColor = c.onSurface,
//                        unselectedTextColor = c.onSurface,
//                        selectedIconColor = c.onSurface,
//                        unselectedIconColor = c.onSurface,
//                    ),
//                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
//            )
//        }
//    }
// }
