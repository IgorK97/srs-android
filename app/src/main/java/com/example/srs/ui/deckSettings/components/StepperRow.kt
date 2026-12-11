package com.example.srs.ui.deckSettings.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.srs.ui.utils.LocalSrsColors

@Composable
fun StepperRow(
    title: String,
    value: Int,
    step: Int,
    min: Int,
    max: Int,
    onChange: (Int) -> Unit,
) {
    val c = LocalSrsColors.current
    val focusManager = LocalFocusManager.current
    val textValue = remember(value) { mutableStateOf(value.toString()) }

    fun commitText() {
        val parsed = textValue.value.toIntOrNull()
        if (parsed != null) {
            val clamped = parsed.coerceIn(min, max)
            onChange(clamped)
            textValue.value = clamped.toString()
        } else {
            textValue.value = value.toString()
        }
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 18.sp, modifier = Modifier.weight(1f))
        Row(
            Modifier.border(1.dp, c.onSurface, RoundedCornerShape(12.dp)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = {
                focusManager.clearFocus()
                val current = textValue.value.toIntOrNull() ?: value
                val next =
                    if (current % step == 0) {
                        current - step
                    } else {
                        (current / step) * step
                    }
                onChange(next.coerceIn(min, max))
            }) {
                Icon(Icons.Default.Remove, "Меньше", tint = c.onSurfaceVariant)
            }
            BasicTextField(
                value = textValue.value,
                onValueChange = { input ->
                    val filtered =
                        input.filter {
                            it.isDigit() || (min < 0 && it == '-')
                        }
                    textValue.value = filtered
                    filtered.toIntOrNull()?.let { num ->
                        if (num in min..max) onChange(num)
                    }
                },
                textStyle =
                    TextStyle(
                        color = c.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                    ),
                cursorBrush = SolidColor(c.onSurface),
                singleLine = true,
                keyboardOptions =
                    KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                keyboardActions =
                    KeyboardActions(
                        onDone = {
                            commitText()
                            focusManager.clearFocus()
                        },
                    ),
                modifier =
                    Modifier
                        .widthIn(min = 48.dp, max = 72.dp)
                        .onFocusChanged { focusState ->
                            if (!focusState.isFocused) {
                                commitText()
                            }
                        },
            )
            IconButton(onClick = {
                focusManager.clearFocus()
                val current = textValue.value.toIntOrNull() ?: value
                val next = ((current / step) + 1) * step
                onChange(next.coerceIn(min, max))
            }) {
                Icon(Icons.Default.Add, "Больше", tint = c.onSurfaceVariant)
            }
        }
    }
}
