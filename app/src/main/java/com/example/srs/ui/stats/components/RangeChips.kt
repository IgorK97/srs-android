package com.example.srs.ui.stats.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.srs.ui.stats.StatsRange
import com.example.srs.ui.theme.LocalSrsColors

@Composable
fun RangeChips(
    selected: StatsRange,
    onSelect: (StatsRange) -> Unit,
) {
    val c = LocalSrsColors.current
    Row(Modifier.padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatsRange.entries.forEach { r ->
            FilterChip(
                selected = r == selected,
                onClick = { onSelect(r) },
                label = { Text(r.label) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = c.selected, selectedLabelColor = c.onSurface),
            )
        }
    }
}
