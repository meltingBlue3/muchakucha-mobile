package com.muchakucha.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muchakucha.app.domain.model.*
import com.muchakucha.app.domain.repository.EventRepository
import com.muchakucha.app.domain.repository.TaskRepository
import com.muchakucha.app.domain.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class HomeUiState(
    val upcomingEvents: List<Event> = emptyList(),
    val pendingTasks: List<Task> = emptyList(),
    val recentNotes: List<Note> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentGroupId: Int? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val eventRepository: EventRepository,
    private val taskRepository: TaskRepository,
    private val noteRepository: NoteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun loadData(groupId: Int) {
        _uiState.update { it.copy(currentGroupId = groupId, isLoading = true, error = null) }
        
        viewModelScope.launch {
            // 并发加载所有数据
            launch { loadUpcomingEvents(groupId) }
            launch { loadPendingTasks(groupId) }
            launch { loadRecentNotes(groupId) }
        }
    }

    private suspend fun loadUpcomingEvents(groupId: Int) {
        val now = LocalDateTime.now()
        val endDate = now.plusDays(7)
        
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
        
        when (val result = eventRepository.getEvents(
            groupId = groupId,
            startDate = now.format(formatter),
            endDate = endDate.format(formatter)
        )) {
            is Result.Success -> {
                _uiState.update {
                    it.copy(
                        upcomingEvents = result.data.take(5), // 最多显示5个
                        isLoading = false
                    )
                }
            }
            is Result.Error -> {
                _uiState.update { it.copy(isLoading = false) }
            }
            else -> {}
        }
    }

    private suspend fun loadPendingTasks(groupId: Int) {
        when (val result = taskRepository.getTasks(
            groupId = groupId,
            status = TaskStatus.PENDING
        )) {
            is Result.Success -> {
                _uiState.update {
                    it.copy(
                        pendingTasks = result.data.take(5), // 最多显示5个
                        isLoading = false
                    )
                }
            }
            is Result.Error -> {
                _uiState.update { it.copy(isLoading = false) }
            }
            else -> {}
        }
    }

    private suspend fun loadRecentNotes(groupId: Int) {
        when (val result = noteRepository.getNotes(groupId)) {
            is Result.Success -> {
                _uiState.update {
                    it.copy(
                        recentNotes = result.data.take(5), // 最多显示5个
                        isLoading = false
                    )
                }
            }
            is Result.Error -> {
                _uiState.update { it.copy(isLoading = false) }
            }
            else -> {}
        }
    }

    fun refresh() {
        _uiState.value.currentGroupId?.let { loadData(it) }
    }
}

