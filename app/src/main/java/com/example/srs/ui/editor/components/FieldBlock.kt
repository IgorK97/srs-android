package com.example.srs.ui.editor.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.srs.ui.theme.Srs

@Suppress("ktlint:standard:function-naming")
@Composable
fun FieldBlock(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    readOnly: Boolean = false,
    grayWhenEmpty: Boolean = false,
    trailing: @Composable RowScope.() -> Unit = {},
    onFocused: () -> Unit = {},
) {
    val c = Srs.colors
    Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
        Row(Modifier.padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(Modifier.width(4.dp))
            trailing()
        }
        val gray = if (grayWhenEmpty && value.isBlank()) c.divider else Color.Transparent
        TextField(
            value = value,
            onValueChange = onChange,
            readOnly = readOnly,
            modifier =
                Modifier.fillMaxWidth().onFocusChanged {
                    if (it.isFocused) onFocused()
                },
            textStyle =
                TextStyle(fontSize = 22.sp),
            colors =
                TextFieldDefaults.colors(
                    focusedContainerColor = gray,
                    unfocusedContainerColor = gray,
                    focusedIndicatorColor = c.onSurface,
                    unfocusedIndicatorColor = c.onSurface,
                ),
        )
    }
}
