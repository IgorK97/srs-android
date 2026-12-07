package com.example.srs.ui.study

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.srs.domain.utils.Rating
import com.example.srs.ui.Fmt
import com.example.srs.ui.study.BarButton
import com.example.srs.ui.theme.Srs

@Suppress("ktlint:standard:function-naming")
@Composable
fun StudyBottomBar(
    s: StudyUiState,
    onShow: () -> Unit,
    onRate: (Rating) -> Unit,
) {
    val c = Srs.colors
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
                        label = Fmt.ratingLabel(r),
                        sub = s.intervals[r]?.let { Fmt.intervalLabel(it) },
                        highlighted = false,
                        onClick = { onRate(r) },
                    )
                }
            }
        }
    }
}
