package com.example.srs.ui.editor

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.srs.ui.theme.Srs

@Suppress("ktlint:standard:function-naming")
@Composable
fun IpaField(
    text: String,
    cursor: Int,
    editing: Boolean,
    onCursorChange: (Int) -> Unit,
    onStartEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Srs.colors
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val blink by rememberInfiniteTransition(label = "ipa-caret").animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 530, easing = LinearEasing), RepeatMode.Reverse),
        label = "ipa-caret-alpha",
    )
    val caretColor = c.onSurface

    Row(
        modifier
            .fillMaxWidth()
            .background(if (text.isEmpty()) c.divider else Color.Transparent)
            .defaultMinSize(minHeight = 56.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("/", fontSize = 22.sp, color = c.onSurfaceVariant)
        Box(
            Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 40.dp)
                .pointerInput(editing, text) {
                    detectTapGestures { pos ->
                        if (!editing) {
                            onStartEdit()
                        } else {
                            layout?.let { onCursorChange(it.getOffsetForPosition(pos)) }
                        }
                    }
                }.drawWithContent {
                    drawContent()
                    val l = layout
                    if (editing && l != null && blink > 0.5f) {
                        val pos = cursor.coerceIn(0, l.layoutInput.text.length)
                        val r = l.getCursorRect(pos)
                        drawLine(caretColor, r.topCenter, r.bottomCenter, strokeWidth = 2.dp.toPx())
                    }
                },
        ) {
            Text(text, fontSize = 22.sp, onTextLayout = { layout = it })
        }
        Text("/", fontSize = 22.sp, color = c.onSurfaceVariant)
    }
}
