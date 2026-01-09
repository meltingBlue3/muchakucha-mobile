package com.muchakucha.app.ui.screens.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muchakucha.app.domain.model.Result
import com.muchakucha.app.domain.repository.EventRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class CreateEditEventUiState(
    val title: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val allDay: Boolean = false,
    val location: String = "",
    val description: String = "",
    val titleError: String? = null,
    val startTimeError: String? = null,
    val endTimeError: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

@HiltViewModel
class CreateEditEventViewModel @Inject constructor(
    private val eventRepository: EventRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateEditEventUiState())
    val uiState: StateFlow<CreateEditEventUiState> = _uiState.asStateFlow()

    fun loadEvent(groupId: Int, eventId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            when (val result = eventRepository.getEvent(groupId, eventId)) {
                is Result.Success -> {
                    val event = result.data
                    _uiState.update {
                        it.copy(
                            title = event.title,
                            startTime = formatForInput(event.startTime),
                            endTime = formatForInput(event.endTime),
                            allDay = event.allDay,
                            location = event.location ?: "",
                            description = event.description ?: "",
                            isLoading = false
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = "加载失败")
                    }
                }
                else -> {}
            }
        }
    }

    fun onTitleChange(title: String) {
        _uiState.update { it.copy(title = title, titleError = null, error = null) }
    }

    fun onStartTimeChange(time: String) {
        _uiState.update { it.copy(startTime = time, startTimeError = null, error = null) }
    }

    fun onEndTimeChange(time: String) {
        _uiState.update { it.copy(endTime = time, endTimeError = null, error = null) }
    }

    fun onAllDayChange(allDay: Boolean) {
        _uiState.update { it.copy(allDay = allDay) }
    }

    fun onLocationChange(location: String) {
        _uiState.update { it.copy(location = location, error = null) }
    }

    fun onDescriptionChange(description: String) {
        _uiState.update { it.copy(description = description, error = null) }
    }

    fun saveEvent(groupId: Int, eventId: Int?) {
        // 验证
        val titleError = if (_uiState.value.title.isBlank()) "标题不能为空" else null
        val startTimeError = if (_uiState.value.startTime.isBlank()) "开始时间不能为空" else null
        val endTimeError = if (_uiState.value.endTime.isBlank()) "结束时间不能为空" else null

        if (titleError != null || startTimeError != null || endTimeError != null) {
            _uiState.update {
                it.copy(
                    titleError = titleError,
                    startTimeError = startTimeError,
                    endTimeError = endTimeError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val startTimeIso = formatForApi(_uiState.value.startTime)
            val endTimeIso = formatForApi(_uiState.value.endTime)
            val location = _uiState.value.location.takeIf { it.isNotBlank() }
            val description = _uiState.value.description.takeIf { it.isNotBlank() }

            val result = if (eventId != null) {
                eventRepository.updateEvent(
                    groupId = groupId,
                    eventId = eventId,
                    title = _uiState.value.title,
                    description = description,
                    startTime = startTimeIso,
                    endTime = endTimeIso,
                    allDay = _uiState.value.allDay,
                    location = location,
                    labelIds = emptyList()
                )
            } else {
                eventRepository.createEvent(
                    groupId = groupId,
                    title = _uiState.value.title,
                    description = description,
                    startTime = startTimeIso,
                    endTime = endTimeIso,
                    allDay = _uiState.value.allDay,
                    location = location,
                    labelIds = emptyList()
                )
            }

            when (result) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false, success = true) }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message ?: "保存失败"
                        )
                    }
                }
                else -> {}
            }
        }
    }

    private fun formatForInput(isoTime: String): String {
        return try {
            val dateTime = LocalDateTime.parse(isoTime)
            dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        } catch (e: Exception) {
            isoTime
        }
    }

    private fun formatForApi(inputTime: String): String {
        return try {
            val dateTime = LocalDateTime.parse(inputTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
            dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        } catch (e: Exception) {
            inputTime
        }
    }
}

