package com.example.srs.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import com.example.srs.ui.utils.LocalSrsColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SrsTopBar(
    title: @Composable () -> Unit,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {
    }, // метод-расширение класса RowScope, функцион тип с получателем (с объектом, на котором метод вызывается
) {
    val c = LocalSrsColors.current
    TopAppBar(
        title = title,
        navigationIcon = navigationIcon,
        actions = actions,
        colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = c.topBar,
                titleContentColor = c.onTopBar,
                navigationIconContentColor = c.onTopBar,
                actionIconContentColor = c.onTopBar,
            ),
    )
}
