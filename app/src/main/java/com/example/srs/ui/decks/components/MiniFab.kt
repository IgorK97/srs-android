package com.example.srs.ui.decks.components

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.srs.ui.utils.LocalSrsColors

@Composable
fun MiniFab(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = LocalSrsColors.current.action,
        contentColor = Color.White,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.size(56.dp),
    ) { Icon(icon, description) }
}
