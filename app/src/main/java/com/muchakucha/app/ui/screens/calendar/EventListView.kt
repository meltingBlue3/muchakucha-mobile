package com.muchakucha.app.ui.screens.calendar

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.muchakucha.app.domain.model.Event
import java.time.LocalDate

sealed class EventListDataItem {
    data class Header(val date: LocalDate, val eventCount: Int, val isToday: Boolean) : EventListDataItem()
    data class EventItem(val event: com.muchakucha.app.domain.model.Event) : EventListDataItem()
}

@Composable
fun EventListView(
    groupedEvents: Map<LocalDate, List<Event>>,
    selectedDate: LocalDate?,
    isLoading: Boolean,
    onEventClick: (Int) -> Unit,
    onDateClick: ((LocalDate) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    when {
        isLoading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        groupedEvents.isEmpty() -> {
            EmptyEventListView(modifier = modifier)
        }
        else -> {
            val sortedDates = groupedEvents.keys.sorted()
            
            // 构建扁平化的列表项
            val listItems = mutableListOf<EventListDataItem>()
            sortedDates.forEach { date ->
                val events = groupedEvents[date] ?: emptyList()
                listItems.add(EventListDataItem.Header(date, events.size, date == selectedDate))
                events.forEach { event ->
                    listItems.add(EventListDataItem.EventItem(event))
                }
            }
            
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(listItems) { index, item ->
                    when (item) {
                        is EventListDataItem.Header -> {
                    EventGroupHeader(
                        date = item.date,
                        eventCount = item.eventCount,
                        isSelected = item.isToday,
                        modifier = Modifier.fillMaxWidth()
                    )
                        }
                        is EventListDataItem.EventItem -> {
                            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                                EventListItem(
                                    event = item.event,
                                    onClick = { onEventClick(item.event.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyEventListView(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Event,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
            Text(
                text = "该时间范围内暂无事件",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

