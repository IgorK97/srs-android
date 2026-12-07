package com.example.srs.ui.study.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.srs.domain.models.CardDirection
import com.example.srs.ui.study.StudyUiState
import com.example.srs.ui.theme.Srs

@Suppress("ktlint:standard:function-naming")
@Composable
fun CardBody(
    s: StudyUiState,
    onSpeak: () -> Unit,
) {
    val sc = s.current ?: return
    val note = sc.note
    val c = Srs.colors
    val isLang = s.deck?.isLanguage == true

    val reverse = sc.card.direction == CardDirection.REVERSE
    val question = if (reverse) note.back else note.front
    val answer = if (reverse) note.front else note.back

    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            question,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = c.onSurface.copy(alpha = if (s.answerShown) 0.7f else 1f),
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
        )
        if (s.answerShown) {
            HorizontalDivider(color = c.onSurfaceVariant)
            Text(
                answer,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
            )
            if (isLang) {
                PronunciationRow(
                    ipa = note.ipa.takeIf { s.showIpa && it.isNotBlank() },
                    canSpeak = s.canSpeak,
                    onSpeak = onSpeak,
                )
            }
        }
    }
}
