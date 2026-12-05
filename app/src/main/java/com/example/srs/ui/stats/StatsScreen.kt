@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.example.srs.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import com.example.srs.domain.models.DayReviews
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.DeckStats
import com.example.srs.ui.Fmt
import com.example.srs.ui.components.*
import com.example.srs.ui.theme.Srs
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*

enum class StatsRange(
    val label: String,
    val days: Int,
) {
    WEEK("Неделя", 7),
    MONTH("Месяц", 30),
    ALL("Всё время", 31),
}

data class StatsUiState(
    val decks: List<Deck> = emptyList(),
    val deck: Deck? = null,
    val stats: DeckStats? = null,
    val range: StatsRange = StatsRange.ALL,
)

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModel(
    private val c: AppContainer,
    initialDeckId: String,
) : ViewModel() {
    private val deckId = MutableStateFlow(initialDeckId)
    private val range = MutableStateFlow(StatsRange.ALL)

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
        val addedTotal = added.sum()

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
                    Triple("Закреплённые", st.mature, c.review),
                    Triple("Свежие", st.young, Color(0xFF8BC34A)),
                    Triple("Переучиваемые", st.relearning, c.learning),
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
                Donut(parts.map { it.second to it.third }, Modifier.size(120.dp))
            }

            RangeChips(s.range, vm::setRange)
            SectionTitle("Повторение карточек")
            StackedBars(reviews)
            Spacer(Modifier.height(12.dp))
            StatLine("Дней учёбы:", "$studyDays из ${reviews.size}")
            StatLine("Всего:", "$totalReviews ${Fmt.plural(totalReviews, "повторение", "повторения", "повторений")}")
            StatLine(
                "В среднем в день учёбы:",
                "${if (studyDays == 0) 0 else totalReviews / studyDays} повторений",
            )

            SectionTitle("Добавленные")
            AddedBars(added)
            Spacer(Modifier.height(12.dp))
            StatLine("Всего:", "$addedTotal ${Fmt.plural(addedTotal, "карточка", "карточки", "карточек")}")
            StatLine("В среднем:", "${if (added.isEmpty()) 0 else addedTotal / added.size} карточек в день")
            Text(
                "Графики пока строятся на демо-данных.",
                fontSize = 12.sp,
                color = c.onSurfaceVariant,
                modifier = Modifier.padding(top = 16.dp),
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
private fun Donut(
    values: List<Pair<Int, Color>>,
    modifier: Modifier,
) {
    val total = values.sumOf { it.first }.coerceAtLeast(1)
    Canvas(modifier) {
        val stroke = size.minDimension * 0.22f
        var start = -90f
        values.forEach { (v, color) ->
            val sweep = 360f * v / total
            drawArc(
                color = color,
                startAngle = start,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(stroke / 2, stroke / 2),
                size = Size(size.width - stroke, size.height - stroke),
                style = Stroke(stroke),
            )
            start += sweep
        }
    }
}

private fun niceMax(max: Int): Int = (((max.coerceAtLeast(1)) + 39) / 40) * 40

@Suppress("ktlint:standard:function-naming")
@Composable
private fun StackedBars(data: List<DayReviews>) {
    val c = Srs.colors
    val top = niceMax(data.maxOfOrNull { it.total } ?: 1)
    BarsFrame(top) {
        val n = data.size.coerceAtLeast(1)
        val slot = size.width / n
        val barW = slot * 0.8f
        data.forEachIndexed { i, d ->
            var y = size.height
            val x = i * slot + (slot - barW) / 2
            listOf(d.mature to BlueBar, d.young to GreenBar, d.relearn to RedBar).forEach { (v, color) ->
                val h = v.toFloat() / top * size.height
                y -= h
                drawRect(color, Offset(x, y), Size(barW, h))
            }
        }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun AddedBars(data: List<Int>) {
    val top = niceMax(data.maxOrNull() ?: 1)
    BarsFrame(top) {
        val n = data.size.coerceAtLeast(1)
        val slot = size.width / n
        val barW = slot * 0.8f
        data.forEachIndexed { i, v ->
            val h = v.toFloat() / top * size.height
            drawRect(BlueBar, Offset(i * slot + (slot - barW) / 2, size.height - h), Size(barW, h))
        }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun BarsFrame(
    top: Int,
    draw: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit,
) {
    val c = Srs.colors
    Row(Modifier.fillMaxWidth().height(160.dp)) {
        Column(
            Modifier.fillMaxHeight().padding(end = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.End,
        ) {
            listOf(4, 3, 2, 1, 0).forEach { Text("${top * it / 4}", fontSize = 11.sp, color = c.onSurfaceVariant) }
        }
        Canvas(Modifier.weight(1f).fillMaxHeight().background(c.selected)) { draw() }
    }
}
