package com.muchakucha.app.ui.screens.calendar

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewModeSelector(
    currentMode: CalendarViewMode,
    onModeChange: (CalendarViewMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = currentMode == CalendarViewMode.MONTH_VIEW,
            onClick = { onModeChange(CalendarViewMode.MONTH_VIEW) },
            label = { Text("月视图") },
            modifier = Modifier.weight(1f)
        )
        
        FilterChip(
            selected = currentMode == CalendarViewMode.LIST_VIEW,
            onClick = { onModeChange(CalendarViewMode.LIST_VIEW) },
            label = { Text("列表视图") },
            modifier = Modifier.weight(1f)
        )
    }
}

