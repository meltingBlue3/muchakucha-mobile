package com.muchakucha.app.ui.screens.note

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muchakucha.app.domain.model.Result
import com.muchakucha.app.domain.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CreateNoteUiState(
    val title: String = "",
    val content: String = "",
    val titleError: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

@HiltViewModel
class CreateNoteViewModel @Inject constructor(
    private val noteRepository: NoteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateNoteUiState())
    val uiState: StateFlow<CreateNoteUiState> = _uiState.asStateFlow()

    fun onTitleChange(title: String) {
        _uiState.update { it.copy(title = title, titleError = null, error = null) }
    }

    fun onContentChange(content: String) {
        _uiState.update { it.copy(content = content, error = null) }
    }

    fun createNote(groupId: Int) {
        // 验证
        if (_uiState.value.title.isBlank()) {
            _uiState.update { it.copy(titleError = "标题不能为空") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val content = _uiState.value.content.takeIf { it.isNotBlank() }

            when (val result = noteRepository.createNote(
                groupId = groupId,
                title = _uiState.value.title,
                content = content
            )) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false, success = true) }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.message ?: "创建失败")
                    }
                }
                else -> {}
            }
        }
    }
}

