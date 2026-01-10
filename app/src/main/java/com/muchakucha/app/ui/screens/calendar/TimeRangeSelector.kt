package com.muchakucha.app.ui.screens.calendar

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeRangeSelector(
    currentRange: TimeRange,
    onRangeChange: (TimeRange) -> Unit,
    onCustomRangeSelected: (LocalDate, LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCustomDateDialog by remember { mutableStateOf(false) }
    
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = currentRange == TimeRange.TODAY,
                onClick = { onRangeChange(TimeRange.TODAY) },
                label = { Text("今天") }
            )
        }
        
        item {
            FilterChip(
                selected = currentRange == TimeRange.NEXT_7_DAYS,
                onClick = { onRangeChange(TimeRange.NEXT_7_DAYS) },
                label = { Text("未来7天") }
            )
        }
        
        item {
            FilterChip(
                selected = currentRange == TimeRange.NEXT_30_DAYS,
                onClick = { onRangeChange(TimeRange.NEXT_30_DAYS) },
                label = { Text("未来30天") }
            )
        }
        
        item {
            FilterChip(
                selected = currentRange == TimeRange.CUSTOM,
                onClick = { showCustomDateDialog = true },
                label = { Text("自定义") }
            )
        }
    }
    
    if (showCustomDateDialog) {
        CustomDateRangeDialog(
            onConfirm = { start, end ->
                onCustomRangeSelected(start, end)
                showCustomDateDialog = false
            },
            onDismiss = { showCustomDateDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomDateRangeDialog(
    onConfirm: (LocalDate, LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    var startDate by remember { mutableStateOf(LocalDate.now()) }
    var endDate by remember { mutableStateOf(LocalDate.now().plusDays(6)) }
    var currentPicker by remember { mutableStateOf<Int?>(null) } // 1 = start, 2 = end
    
    val startDatePickerState = rememberDatePickerState(
        initialSelectedDateMillis = startDate.atStartOfDay(java.time.ZoneId.systemDefault())
            .toInstant().toEpochMilli()
    )
    
    val endDatePickerState = rememberDatePickerState(
        initialSelectedDateMillis = endDate.atStartOfDay(java.time.ZoneId.systemDefault())
            .toInstant().toEpochMilli()
    )
    
    // 监听开始日期选择
    LaunchedEffect(startDatePickerState.selectedDateMillis) {
        if (currentPicker == 1) {
            startDatePickerState.selectedDateMillis?.let { millis ->
                val selected = java.time.Instant.ofEpochMilli(millis)
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate()
                startDate = selected
                if (startDate.isAfter(endDate)) {
                    endDate = startDate
                }
            }
        }
    }
    
    // 监听结束日期选择
    LaunchedEffect(endDatePickerState.selectedDateMillis) {
        if (currentPicker == 2) {
            endDatePickerState.selectedDateMillis?.let { millis ->
                val selected = java.time.Instant.ofEpochMilli(millis)
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate()
                if (!selected.isBefore(startDate)) {
                    endDate = selected
                }
            }
        }
    }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("选择日期范围") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "开始日期: ${formatDateForDisplay(startDate)}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    TextButton(onClick = { currentPicker = 1 }) {
                        Text("选择")
                    }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "结束日期: ${formatDateForDisplay(endDate)}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    TextButton(onClick = { currentPicker = 2 }) {
                        Text("选择")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (!startDate.isAfter(endDate)) {
                        onConfirm(startDate, endDate)
                    }
                },
                enabled = !startDate.isAfter(endDate)
            ) {
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
    
    // 显示开始日期选择器
    if (currentPicker == 1) {
        DatePickerDialog(
            onDismissRequest = { currentPicker = null },
            confirmButton = {
                TextButton(onClick = { currentPicker = null }) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { currentPicker = null }) {
                    Text("取消")
                }
            }
        ) {
            DatePicker(
                state = startDatePickerState,
                showModeToggle = true
            )
        }
    }
    
    // 显示结束日期选择器
    if (currentPicker == 2) {
        DatePickerDialog(
            onDismissRequest = { currentPicker = null },
            confirmButton = {
                TextButton(onClick = { currentPicker = null }) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { currentPicker = null }) {
                    Text("取消")
                }
            }
        ) {
            DatePicker(
                state = endDatePickerState,
                showModeToggle = true
            )
        }
    }
}

private fun formatDateForDisplay(date: LocalDate): String {
    val formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy年M月d日")
    return date.format(formatter)
}

