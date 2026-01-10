package com.muchakucha.app.ui.screens.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun EventGroupHeader(
    date: LocalDate,
    eventCount: Int,
    isSelected: Boolean = false,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    val isToday = date == today
    val weekDayNames = mapOf(
        java.time.DayOfWeek.MONDAY to "星期一",
        java.time.DayOfWeek.TUESDAY to "星期二",
        java.time.DayOfWeek.WEDNESDAY to "星期三",
        java.time.DayOfWeek.THURSDAY to "星期四",
        java.time.DayOfWeek.FRIDAY to "星期五",
        java.time.DayOfWeek.SATURDAY to "星期六",
        java.time.DayOfWeek.SUNDAY to "星期日"
    )
    
    val dateFormatter = DateTimeFormatter.ofPattern("M月d日")
    val weekDay = weekDayNames[date.dayOfWeek] ?: ""
    val dateStr = date.format(dateFormatter)
    
    val isHighlighted = isToday || isSelected
    
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                if (isHighlighted) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                }
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = dateStr,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isHighlighted) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            
            Text(
                text = weekDay,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isHighlighted) {
                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                }
            )
        }
        
        Text(
            text = "$eventCount 个事件",
            style = MaterialTheme.typography.bodySmall,
            color = if (isHighlighted) {
                MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            }
        )
    }
}

