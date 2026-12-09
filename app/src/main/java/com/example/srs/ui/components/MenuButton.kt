package com.example.srs.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable

@Composable
fun MenuButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) { Icon(Icons.Default.Menu, contentDescription = "Меню") }
}
