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

data class TaskListUiState(
    val tasks: List<Task> = emptyList(),
    val currentGroupId: Int = 1, // TODO: 从全局状态获取
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class TaskListViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskListUiState())
    val uiState: StateFlow<TaskListUiState> = _uiState.asStateFlow()

    fun loadTasks() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            when (val result = taskRepository.getTasks(_uiState.value.currentGroupId)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            tasks = result.data,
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

    fun updateTaskStatus(task: Task, newStatus: TaskStatus) {
        viewModelScope.launch {
            when (taskRepository.updateTask(
                groupId = _uiState.value.currentGroupId,
                taskId = task.id,
                title = null,
                description = null,
                dueDate = null,
                status = newStatus,
                priority = null,
                assignedTo = null,
                labelIds = null
            )) {
                is Result.Success -> {
                    loadTasks() // 重新加载列表
                }
                is Result.Error -> {
                    // 显示错误但不阻塞UI
                }
                else -> {}
            }
        }
    }
}

