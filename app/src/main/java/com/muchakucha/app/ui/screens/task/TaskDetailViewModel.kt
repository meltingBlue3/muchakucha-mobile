package com.muchakucha.app.ui.screens.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muchakucha.app.domain.model.Result
import com.muchakucha.app.domain.model.Task
import com.muchakucha.app.domain.model.TaskStatus
import com.muchakucha.app.domain.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TaskDetailUiState(
    val task: Task? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val deleteSuccess: Boolean = false
)

@HiltViewModel
class TaskDetailViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskDetailUiState())
    val uiState: StateFlow<TaskDetailUiState> = _uiState.asStateFlow()

    fun loadTask(groupId: Int, taskId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            when (val result = taskRepository.getTask(groupId, taskId)) {
                is Result.Success -> {
                    _uiState.update { it.copy(task = result.data, isLoading = false) }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.message ?: "加载失败")
                    }
                }
                else -> {}
            }
        }
    }

    fun updateStatus(groupId: Int, taskId: Int, newStatus: TaskStatus) {
        viewModelScope.launch {
            when (taskRepository.updateTask(
                groupId = groupId,
                taskId = taskId,
                title = null,
                description = null,
                dueDate = null,
                status = newStatus,
                priority = null,
                assignedTo = null,
                labelIds = null
            )) {
                is Result.Success -> {
                    loadTask(groupId, taskId)
                }
                else -> {}
            }
        }
    }

    fun deleteTask(groupId: Int, taskId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            when (taskRepository.deleteTask(groupId, taskId)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false, deleteSuccess = true) }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = "删除失败") }
                }
                else -> {}
            }
        }
    }
}

