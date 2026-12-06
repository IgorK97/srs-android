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

data class StatsUiState(
    val decks: List<Deck> = emptyList(),
    val deck: Deck? = null,
    val stats: DeckStats? = null,
    val range: StatsRange = StatsRange.MONTH,
)

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModel(
    private val c: AppContainer,
    initialDeckId: String,
) : ViewModel() {
    private val deckId = MutableStateFlow(initialDeckId)
    private val range = MutableStateFlow(StatsRange.MONTH)

    val state: StateFlow<StatsUiState> =
        combine(
            c.deckRepository.observeDecks().map { l -> l.map { it.deck } },
            deckId,
            range,
        ) { decks, id, r -> Triple(decks, id, r) }
            .flatMapLatest { (decks, id, r) ->
                val deck = decks.firstOrNull { it.id.contentEquals(id) } ?: decks.firstOrNull()
                if (deck == null) {
                    flowOf(StatsUiState(decks = decks, range = r))
                } else {
                    c.statsRepository.observe(deck.id).map { StatsUiState(decks, deck, it, r) }
                }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatsUiState())

    fun setDeck(id: String) {
        deckId.value = id
    }

    fun setRange(r: StatsRange) {
        range.value = r
    }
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
    val s by vm.state.collectAsStateWithLifecycle()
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
                "${if (studyDays == 0) 0 else totalReviews / studyDays} повторений",
            )

            SectionTitle("Добавленные")
            DayBarChart(added.map { it.toBar() })
            Spacer(Modifier.height(12.dp))
            StatLine("Всего:", "$addedTotal ${Fmt.plural(addedTotal, "карточка", "карточки", "карточек")}")
            StatLine("В среднем:", "${if (added.isEmpty()) 0 else added.sumOf { it.count } / added.size} карточек в день")
        }
    }

    if (pickDeck) {
        DeckPickerDialog(s.decks, {
            vm.setDeck(it.id)
            pickDeck = false
        }, { pickDeck = false })
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun SectionTitle(text: String) {
    Text(text, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(top = 20.dp, bottom = 10.dp))
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun StatLine(
    label: String,
    value: String,
) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(label, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Text(value, modifier = Modifier.weight(1f))
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun RangeChips(
    selected: StatsRange,
    onSelect: (StatsRange) -> Unit,
) {
    val c = Srs.colors
    Row(Modifier.padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatsRange.entries.forEach { r ->
            FilterChip(
                selected = r == selected,
                onClick = { onSelect(r) },
                label = { Text(r.label) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = c.selected, selectedLabelColor = c.onSurface),
            )
        }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun Pie(
    values: List<Pair<Int, Color>>,
    modifier: Modifier,
) {
    val c = Srs.colors
    val total = values.sumOf { it.first }
    Canvas(modifier) {
        if (total == 0) {
            drawCircle(c.selected)
            return@Canvas
        }
        var start = -90f
        values.forEach { (v, color) ->
            if (v <= 0) return@forEach
            val sweep = 360f * v / total
            drawArc(color, start, sweep, useCenter = true)
            drawArc(c.background, start, sweep, useCenter = true, style = Stroke(3f))
            start += sweep
        }
    }
}

private fun niceMax(max: Int): Int {
    var top = 4
    while (top < max) top *= 2
    return top
}

private class DayBar(
    val day: LocalDate,
    val parts: List<Pair<Int, Color>>,
    val description: String,
) {
    val total: Int get() = parts.sumOf { it.first }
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

@Suppress("ktlint:standard:function-naming")
@Composable
private fun Legend(items: List<Pair<String, Color>>) {
    val c = Srs.colors
    Row(Modifier.padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        items.forEach { (name, color) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(color))
                Spacer(Modifier.width(6.dp))
                Text(name, fontSize = 12.sp, color = c.onSurfaceVariant)
            }
        }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun DayBarChart(bars: List<DayBar>) {
    if (bars.isEmpty()) return
    val c = Srs.colors
    val haptics = LocalHapticFeedback.current
    val n = bars.size
    val top = niceMax(bars.maxOf { it.total })
    var selected by remember(n, bars.first().day) { mutableStateOf<Int?>(null) }

    Column {
        Box(Modifier.fillMaxWidth().heightIn(min = 44.dp)) {
            val picked = selected?.let { bars.getOrNull(it) }
            Text(
                picked?.description ?: "Удерживайте столбец, чтобы увидеть день",
                fontSize = 13.sp,
                fontWeight = if (picked != null) FontWeight.SemiBold else FontWeight.Normal,
                color = if (picked != null) c.onSurface else c.onSurfaceVariant,
            )
        }
        Row(Modifier.fillMaxWidth().height(160.dp)) {
            Column(
                Modifier.fillMaxHeight().padding(end = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End,
            ) {
                listOf(4, 3, 2, 1, 0).forEach { Text("${top * it / 4}", fontSize = 11.sp, color = c.onSurfaceVariant) }
            }
            Canvas(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(c.selected)
                    .pointerInput(n) {
                        detectTapGestures(
                            onLongPress = { offset ->
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                selected = (offset.x / (size.width.toFloat() / n)).toInt().coerceIn(0, n - 1)
                            },
                            onTap = { selected = null },
                        )
                    },
            ) {
                val slot = size.width / n
                val barW = slot * 0.8f
                bars.forEachIndexed { i, bar ->
                    val x = i * slot + (slot - barW) / 2
                    if (selected == i) {
                        drawRect(
                            c.onSurface.copy(alpha = 0.15f),
                            Offset(i * slot, 0f),
                            Size(slot, size.height),
                        )
                    }
                    var y = size.height
                    bar.parts.forEach { (v, color) ->
                        val h = v.toFloat() / top * size.height
                        y -= h
                        drawRect(color, Offset(x, y), Size(barW, h))
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(start = 30.dp, top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(Fmt.shortDate(bars.first().day), fontSize = 11.sp, color = c.onSurfaceVariant)
            Text(Fmt.shortDate(bars.last().day), fontSize = 11.sp, color = c.onSurfaceVariant)
        }
    }
}
