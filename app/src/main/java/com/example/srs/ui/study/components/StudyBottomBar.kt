package com.example.srs.ui.study.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.srs.domain.utils.Rating
import com.example.srs.ui.study.StudyUiState
import com.example.srs.ui.utils.FormatMethods
import com.example.srs.ui.utils.LocalSrsColors

@Composable
fun StudyBottomBar(
    s: StudyUiState,
    onShow: () -> Unit,
    onRate: (Rating) -> Unit,
) {
    val c = LocalSrsColors.current
    Column(Modifier.fillMaxWidth().background(c.background)) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(c.topBar)
                .navigationBarsPadding()
                .height(64.dp),
        ) {
            if (!s.answerShown) {
                BarButton("Показать ответ", null, false, onShow)
            } else {
                Rating.entries.forEachIndexed { i, r ->
                    if (i > 0) BarDivider()
                    BarButton(
                        label = FormatMethods.ratingLabel(r),
                        sub = s.intervals[r]?.let { FormatMethods.intervalLabel(it) },
                        highlighted = false,
                        onClick = { onRate(r) },
                    )
                }
            }
        }
    }
}
