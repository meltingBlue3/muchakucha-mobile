package com.muchakucha.app.ui.screens.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muchakucha.app.domain.model.Event
import com.muchakucha.app.domain.model.Result
import com.muchakucha.app.domain.repository.EventRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import javax.inject.Inject

enum class CalendarViewMode {
    MONTH_VIEW,
    LIST_VIEW
}

enum class TimeRange {
    TODAY,
    NEXT_7_DAYS,
    NEXT_30_DAYS,
    CUSTOM
}

data class CalendarDay(
    val date: LocalDate,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val events: List<Event>
)

data class CalendarUiState(
    val events: List<Event> = emptyList(),
    val calendarDays: List<CalendarDay> = emptyList(),
    val currentMonth: String = "",
    val currentGroupId: Int? = null,
    val selectedDate: LocalDate? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val viewMode: CalendarViewMode = CalendarViewMode.MONTH_VIEW,
    val timeRange: TimeRange = TimeRange.NEXT_7_DAYS,
    val customStartDate: LocalDate? = null,
    val customEndDate: LocalDate? = null,
    val listViewEvents: List<Event> = emptyList(),
    val groupedEvents: Map<LocalDate, List<Event>> = emptyMap(),
    val isLoadingListView: Boolean = false
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val eventRepository: EventRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()
    
    private var currentYearMonth = YearMonth.now()

    init {
        updateMonthDisplay()
    }

    fun setGroupId(groupId: Int?) {
        _uiState.update { it.copy(currentGroupId = groupId) }
    }

    fun loadEvents() {
        val groupId = _uiState.value.currentGroupId ?: return
        
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            // 计算月份的开始和结束日期
            val startDate = currentYearMonth.atDay(1).toString() + "T00:00:00"
            val endDate = currentYearMonth.atEndOfMonth().toString() + "T23:59:59"
            
            when (val result = eventRepository.getEvents(
                groupId = groupId,
                startDate = startDate,
                endDate = endDate
            )) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            events = result.data,
                            isLoading = false
                        )
                    }
                    updateCalendarDays()
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message ?: "加载失败"
                        )
                    }
                }
                else -> {}
            }
        }
    }

    fun previousMonth() {
        val newYearMonth = currentYearMonth.minusMonths(1)
        clearSelectedDateIfNotInMonth(newYearMonth)
        currentYearMonth = newYearMonth
        updateMonthDisplay()
        loadEvents()
    }

    fun nextMonth() {
        val newYearMonth = currentYearMonth.plusMonths(1)
        clearSelectedDateIfNotInMonth(newYearMonth)
        currentYearMonth = newYearMonth
        updateMonthDisplay()
        loadEvents()
    }

    fun goToToday() {
        val newYearMonth = YearMonth.now()
        clearSelectedDateIfNotInMonth(newYearMonth)
        currentYearMonth = newYearMonth
        updateMonthDisplay()
        loadEvents()
    }

    private fun clearSelectedDateIfNotInMonth(yearMonth: YearMonth) {
        val selectedDate = _uiState.value.selectedDate
        if (selectedDate != null && 
            (selectedDate.year != yearMonth.year || selectedDate.month != yearMonth.month)) {
            _uiState.update { it.copy(selectedDate = null) }
        }
    }

    fun selectDate(date: LocalDate) {
        _uiState.update {
            it.copy(selectedDate = date)
        }
    }

    fun clearSelectedDate() {
        _uiState.update {
            it.copy(selectedDate = null)
        }
    }

    fun getSelectedDateEvents(): List<Event> {
        val selectedDate = _uiState.value.selectedDate ?: return emptyList()
        return _uiState.value.calendarDays
            .find { it.date == selectedDate }
            ?.events ?: emptyList()
    }

    private fun getEventsForDate(date: LocalDate): List<Event> {
        return _uiState.value.events.filter { event ->
            try {
                val startDateTime = LocalDateTime.parse(event.startTime)
                val endDateTime = LocalDateTime.parse(event.endTime)
                val startDate = startDateTime.toLocalDate()
                val endDate = endDateTime.toLocalDate()

                // 对于全天事件，直接匹配日期
                if (event.allDay) {
                    startDate == date
                } else {
                    // 对于跨天事件，判断事件是否覆盖该日期
                    (date.isAfter(startDate) && date.isBefore(endDate)) ||
                    date == startDate || date == endDate
                }
            } catch (e: Exception) {
                false
            }
        }
    }

    private fun updateCalendarDays() {
        val firstDayOfMonth = currentYearMonth.atDay(1)
        val firstDayOfWeek = firstDayOfMonth.dayOfWeek.value // 1=Monday, 7=Sunday
        val startDate = firstDayOfMonth.minusDays((firstDayOfWeek - 1).toLong())
        
        val today = LocalDate.now()
        val calendarDays = (0..41).map { offset ->
            val date = startDate.plusDays(offset.toLong())
            CalendarDay(
                date = date,
                isCurrentMonth = date.month == currentYearMonth.month,
                isToday = date == today,
                events = getEventsForDate(date)
            )
        }

        _uiState.update {
            it.copy(calendarDays = calendarDays)
        }
    }

    private fun updateMonthDisplay() {
        val formatter = DateTimeFormatter.ofPattern("yyyy年M月")
        _uiState.update {
            it.copy(currentMonth = currentYearMonth.format(formatter))
        }
        updateCalendarDays()
    }

    fun setViewMode(mode: CalendarViewMode) {
        _uiState.update { it.copy(viewMode = mode) }
        if (mode == CalendarViewMode.LIST_VIEW) {
            loadListViewEvents()
        }
    }

    fun setTimeRange(range: TimeRange) {
        _uiState.update { it.copy(timeRange = range) }
        if (_uiState.value.viewMode == CalendarViewMode.LIST_VIEW) {
            loadListViewEvents()
        }
    }

    fun setCustomDateRange(start: LocalDate, end: LocalDate) {
        _uiState.update {
            it.copy(
                timeRange = TimeRange.CUSTOM,
                customStartDate = start,
                customEndDate = end
            )
        }
        if (_uiState.value.viewMode == CalendarViewMode.LIST_VIEW) {
            loadListViewEvents()
        }
    }

    fun loadListViewEvents() {
        val groupId = _uiState.value.currentGroupId ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingListView = true, error = null) }

            val (startDate, endDate) = calculateTimeRange()
            val startDateStr = startDate.toString() + "T00:00:00"
            val endDateStr = endDate.toString() + "T23:59:59"

            when (val result = eventRepository.getEvents(
                groupId = groupId,
                startDate = startDateStr,
                endDate = endDateStr
            )) {
                is Result.Success -> {
                    val events = result.data
                    val grouped = groupEventsByDate(events)
                    
                    // 检查选中日期是否在新范围内，如果不在则清除
                    val selectedDate = _uiState.value.selectedDate
                    val shouldClearSelection = selectedDate != null && 
                        (selectedDate.isBefore(startDate) || selectedDate.isAfter(endDate))
                    
                    _uiState.update {
                        it.copy(
                            listViewEvents = events,
                            groupedEvents = grouped,
                            isLoadingListView = false,
                            selectedDate = if (shouldClearSelection) null else it.selectedDate
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoadingListView = false,
                            error = result.message ?: "加载失败"
                        )
                    }
                }
                else -> {}
            }
        }
    }

    private fun calculateTimeRange(): Pair<LocalDate, LocalDate> {
        val today = LocalDate.now()
        return when (_uiState.value.timeRange) {
            TimeRange.TODAY -> {
                Pair(today, today)
            }
            TimeRange.NEXT_7_DAYS -> {
                Pair(today, today.plusDays(6))
            }
            TimeRange.NEXT_30_DAYS -> {
                Pair(today, today.plusDays(29))
            }
            TimeRange.CUSTOM -> {
                val start = _uiState.value.customStartDate ?: today
                val end = _uiState.value.customEndDate ?: today.plusDays(6)
                Pair(start, end)
            }
        }
    }

    private fun groupEventsByDate(events: List<Event>): Map<LocalDate, List<Event>> {
        val grouped = mutableMapOf<LocalDate, MutableList<Event>>()
        
        events.forEach { event ->
            try {
                val startDateTime = LocalDateTime.parse(event.startTime)
                val endDateTime = LocalDateTime.parse(event.endTime)
                val startDate = startDateTime.toLocalDate()
                val endDate = endDateTime.toLocalDate()
                
                if (event.allDay) {
                    // 全天事件只显示在开始日期
                    grouped.getOrPut(startDate) { mutableListOf() }.add(event)
                } else {
                    // 跨天事件需要显示在涉及的所有日期
                    var currentDate = startDate
                    while (!currentDate.isAfter(endDate)) {
                        grouped.getOrPut(currentDate) { mutableListOf() }.add(event)
                        currentDate = currentDate.plusDays(1)
                    }
                }
            } catch (e: Exception) {
                // 忽略解析错误的事件
            }
        }
        
        // 按日期排序，相同日期的事件按开始时间排序
        return grouped.mapValues { (_, eventList) ->
            eventList.distinct().sortedBy { event ->
                try {
                    LocalDateTime.parse(event.startTime)
                } catch (e: Exception) {
                    LocalDateTime.MIN
                }
            }
        }.toSortedMap()
    }
}

