package com.example.srs.ui.study

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.srs.ui.theme.Srs

@Suppress("ktlint:standard:function-naming")
@Composable
private fun PronunciationRow(
    ipa: String?,
    canSpeak: Boolean,
    onSpeak: () -> Unit,
) {
    if (ipa == null && !canSpeak) return
    val c = Srs.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (ipa != null) {
            Box(Modifier.border(1.dp, c.onSurfaceVariant, RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 1.dp)) {
                Text(ipa, fontSize = 24.sp)
            }
            if (canSpeak) {
                IconButton(
                    onClick = onSpeak,
                    modifier = Modifier.size(48.dp).border(1.5.dp, c.actionText, CircleShape),
                ) { Icon(Icons.Default.VolumeUp, "Озвучить", tint = c.actionText) }
            }
        }
    }
}
