package com.example.srs.ui.help

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.srs.ui.components.MenuButton
import com.example.srs.ui.components.SrsTopBar
import com.example.srs.ui.theme.Srs

@Suppress("ktlint:standard:function-naming")
@Composable
fun HelpScreen(onMenu: () -> Unit) {
    val c = Srs.colors
    Scaffold(
        containerColor = c.background,
        topBar = {
            SrsTopBar(
                title = { Text("Справка", fontWeight = FontWeight.Bold) },
                navigationIcon = { MenuButton(onMenu) },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Как пользоваться", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(
                "• Нажмите на колоду, чтобы начать повторение. Языковая колода сначала раскрывается — выберите режим «Обычный» или «Язык» и нажмите на неё ещё раз.",
            )
            Text("• Кнопка «+» создаёт колоду или добавляет карточку.")
            Text("• Долгое нажатие в списке карточек включает режим выбора.")
        }
    }
}
