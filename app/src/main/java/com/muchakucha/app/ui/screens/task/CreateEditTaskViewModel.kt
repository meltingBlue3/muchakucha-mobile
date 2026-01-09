package com.muchakucha.app.ui.screens.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muchakucha.app.domain.model.Result
import com.muchakucha.app.domain.model.TaskPriority
import com.muchakucha.app.domain.model.TaskStatus
import com.muchakucha.app.domain.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class CreateEditTaskUiState(
    val title: String = "",
    val description: String = "",
    val dueDate: LocalDate? = null,
    val status: TaskStatus = TaskStatus.PENDING,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val titleError: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

@HiltViewModel
class CreateEditTaskViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateEditTaskUiState())
    val uiState: StateFlow<CreateEditTaskUiState> = _uiState.asStateFlow()

    fun loadTask(groupId: Int, taskId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            when (val result = taskRepository.getTask(groupId, taskId)) {
                is Result.Success -> {
                    val task = result.data
                    _uiState.update {
                        it.copy(
                            title = task.title,
                            description = task.description ?: "",
                            dueDate = task.dueDate?.let { parseDate(it) },
                            status = task.status,
                            priority = task.priority,
                            isLoading = false
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = "加载失败") }
                }
                else -> {}
            }
        }
    }

    fun onTitleChange(title: String) {
        _uiState.update { it.copy(title = title, titleError = null, error = null) }
    }

    fun onDescriptionChange(description: String) {
        _uiState.update { it.copy(description = description, error = null) }
    }

    fun onDueDateChange(dueDate: LocalDate?) {
        _uiState.update { it.copy(dueDate = dueDate, error = null) }
    }

    fun onStatusChange(status: TaskStatus) {
        _uiState.update { it.copy(status = status) }
    }

    fun onPriorityChange(priority: TaskPriority) {
        _uiState.update { it.copy(priority = priority) }
    }

    fun saveTask(groupId: Int, taskId: Int?) {
        // 验证
        if (_uiState.value.title.isBlank()) {
            _uiState.update { it.copy(titleError = "标题不能为空") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val description = _uiState.value.description.takeIf { it.isNotBlank() }
            val dueDate = _uiState.value.dueDate?.toString()

            val result = if (taskId != null) {
                taskRepository.updateTask(
                    groupId = groupId,
                    taskId = taskId,
                    title = _uiState.value.title,
                    description = description,
                    dueDate = dueDate,
                    status = _uiState.value.status,
                    priority = _uiState.value.priority,
                    assignedTo = null,
                    labelIds = emptyList()
                )
            } else {
                taskRepository.createTask(
                    groupId = groupId,
                    title = _uiState.value.title,
                    description = description,
                    dueDate = dueDate,
                    status = _uiState.value.status,
                    priority = _uiState.value.priority,
                    assignedTo = null,
                    labelIds = emptyList()
                )
            }

            when (result) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false, success = true) }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.message ?: "保存失败")
                    }
                }
                else -> {}
            }
        }
    }

    private fun parseDate(dateString: String): LocalDate? {
        return try {
            LocalDate.parse(dateString)
        } catch (e: Exception) {
            null
        }
    }
}

