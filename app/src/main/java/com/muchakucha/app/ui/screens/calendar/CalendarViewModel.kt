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
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class CalendarUiState(
    val events: List<Event> = emptyList(),
    val currentMonth: String = "",
    val currentGroupId: Int? = null,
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
        currentYearMonth = currentYearMonth.minusMonths(1)
        updateMonthDisplay()
        loadEvents()
    }

    fun nextMonth() {
        currentYearMonth = currentYearMonth.plusMonths(1)
        updateMonthDisplay()
        loadEvents()
    }

    fun goToToday() {
        currentYearMonth = YearMonth.now()
        updateMonthDisplay()
        loadEvents()
    }

    private fun updateMonthDisplay() {
        val formatter = DateTimeFormatter.ofPattern("yyyy年M月")
        _uiState.update {
            it.copy(currentMonth = currentYearMonth.format(formatter))
        }
    }
}

