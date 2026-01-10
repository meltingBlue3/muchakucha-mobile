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
    val error: String? = null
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
}

