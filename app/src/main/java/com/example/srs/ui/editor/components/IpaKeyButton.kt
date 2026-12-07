package com.example.srs.ui.editor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.srs.domain.ipa.IpaKey
import com.example.srs.ui.theme.Srs

@Suppress("ktlint:standard:function-naming")
@Composable
fun IpaKeyButton(
    key: IpaKey,
    onKey: (String) -> Unit,
) {
    val c = Srs.colors
    Box(
        Modifier
            .defaultMinSize(minWidth = 44.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(c.selected)
            .clickable(role = Role.Button) { onKey(key.insert) }
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) { Text(key.label, fontSize = 20.sp, color = c.onSurface) }
}
