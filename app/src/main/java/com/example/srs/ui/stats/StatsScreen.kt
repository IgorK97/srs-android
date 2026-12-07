@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.example.srs.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.srs.di.AppContainer
import com.example.srs.di.appViewModel
import com.example.srs.domain.*
import com.example.srs.domain.models.DayAdded
import com.example.srs.domain.models.DayReviews
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.DeckStats
import com.example.srs.ui.Fmt
import com.example.srs.ui.components.*
import com.example.srs.ui.stats.components.DayBar
import com.example.srs.ui.stats.components.DayBarChart
import com.example.srs.ui.stats.components.Legend
import com.example.srs.ui.stats.components.Pie
import com.example.srs.ui.stats.components.RangeChips
import com.example.srs.ui.stats.components.SectionTitle
import com.example.srs.ui.stats.components.StatLine
import com.example.srs.ui.theme.Srs
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import java.time.LocalDate

enum class StatsRange(
    val label: String,
    val days: Int,
) {
    WEEK("Неделя", 7),
    MONTH("Месяц", 30),
//    ALL("Всё время", 31),
}

private val BlueBar = Color(0xFF4F6FA8)
private val GreenBar = Color(0xFF66A57A)
private val RedBar = Color(0xFFC00000)
private val YoungGreen = Color(0xFF8BC34A)

@Suppress("ktlint:standard:function-naming")
@Composable
fun StatsScreen(
    deckId: String,
    onMenu: () -> Unit,
) {
    val vm = appViewModel { StatsViewModel(it, deckId) }
    val s by vm.state.collectAsStateWithLifecycle() // ключевое слово by для делегирования свойства
    val c = Srs.colors
    var pickDeck by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = c.background,
        topBar = {
            SrsTopBar(
                title = {
                    TitleWithSubtitle(
                        s.deck?.name ?: "Статистика",
                        dropdown = true,
                        modifier = Modifier.clickable { pickDeck = true },
                    )
                },
                navigationIcon = { MenuButton(onMenu) },
            )
        },
    ) { padding ->
        val st = s.stats
        if (st == null) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Нет данных", color = c.onSurfaceVariant)
            }
            return@Scaffold
        }
        val reviews = st.reviews.takeLast(s.range.days)
        val added = st.added.takeLast(s.range.days)
        val studyDays = reviews.count { it.total > 0 }
        val totalReviews = reviews.sumOf { it.total }
        val addedTotal = added.sumOf { it.count }

        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            SectionTitle("Количество карточек")
            val parts =
                listOf(
                    Triple("Новые", st.newCount, c.newCards),
                    Triple("Освоенные", st.mature, c.review),
                    Triple("Свежие", st.young, YoungGreen),
                    Triple("В работе", st.relearning, c.learning),
                )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    parts.forEach { (name, n, color) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(12.dp).clip(CircleShape).background(color))
                            Spacer(Modifier.width(8.dp))
                            Text("$name $n", fontSize = 16.sp, modifier = Modifier.weight(1f))
                            Text(Fmt.percent(n, st.totalCards), fontSize = 14.sp, color = c.onSurfaceVariant)
                        }
                    }
                }
                Spacer(Modifier.width(16.dp))
                Pie(parts.map { it.second to it.third }, Modifier.size(120.dp))
            }

            RangeChips(s.range, vm::setRange)
            SectionTitle("Повторение карточек")
            Legend(
                listOf(
                    "Повторение" to BlueBar,
                    "Изучение" to GreenBar,
                    "Переучивание" to RedBar,
                ),
            )
            DayBarChart(reviews.map { it.toBar() })
            Spacer(Modifier.height(12.dp))
            StatLine("Дней учёбы:", "$studyDays из ${reviews.size}")
            StatLine("Всего:", "$totalReviews ${Fmt.plural(totalReviews, "повторение", "повторения", "повторений")}")
            StatLine(
                "В среднем в день учёбы:",
                "${if (studyDays == 0) 0 else totalReviews.toDouble() / studyDays} повторений",
            )

            SectionTitle("Добавленные")
            DayBarChart(added.map { it.toBar() })
            Spacer(Modifier.height(12.dp))
            StatLine("Всего:", "$addedTotal ${Fmt.plural(addedTotal, "карточка", "карточки", "карточек")}")
            StatLine(
                "В среднем:",
                "${if (added.isEmpty()) 0 else addedTotal.toDouble() / added.size} карточек в день",
            )
        }
    }

    if (pickDeck) {
        DeckPickerDialog(s.decks, {
            vm.setDeck(it.id)
            pickDeck = false
        }, { pickDeck = false })
    }
}

private fun DayReviews.toBar() =
    DayBar(
        day = day,
        parts = listOf(review to BlueBar, learn to GreenBar, relearn to RedBar),
        description =
            "${Fmt.fullDate(day)}\nПовторений: $total" +
                if (total > 0) " (повторение $review --- изучение $learn --- переучивание $relearn)" else "",
    )

private fun DayAdded.toBar() =
    DayBar(
        day = day,
        parts = listOf(count to BlueBar),
        description = "${Fmt.fullDate(day)}\nДобавлено карточек: $count",
    )
