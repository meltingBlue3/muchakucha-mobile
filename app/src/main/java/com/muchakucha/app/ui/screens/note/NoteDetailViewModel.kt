package com.muchakucha.app.ui.screens.note

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muchakucha.app.domain.model.Note
import com.muchakucha.app.domain.model.Result
import com.muchakucha.app.domain.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NoteDetailUiState(
    val note: Note? = null,
    val isEditMode: Boolean = false,
    val editTitle: String = "",
    val editContent: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val deleteSuccess: Boolean = false
)

@HiltViewModel
class NoteDetailViewModel @Inject constructor(
    private val noteRepository: NoteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NoteDetailUiState())
    val uiState: StateFlow<NoteDetailUiState> = _uiState.asStateFlow()

    fun loadNote(groupId: Int, noteId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            when (val result = noteRepository.getNote(groupId, noteId)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            note = result.data,
                            editTitle = result.data.title,
                            editContent = result.data.content ?: "",
                            isLoading = false
                        )
                    }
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

    fun enterEditMode() {
        _uiState.update { it.copy(isEditMode = true) }
    }

    fun cancelEdit() {
        val note = _uiState.value.note
        _uiState.update {
            it.copy(
                isEditMode = false,
                editTitle = note?.title ?: "",
                editContent = note?.content ?: ""
            )
        }
    }

    fun onTitleChange(title: String) {
        _uiState.update { it.copy(editTitle = title) }
    }

    fun onContentChange(content: String) {
        _uiState.update { it.copy(editContent = content) }
    }

    fun saveNote(groupId: Int, noteId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            when (noteRepository.updateNote(
                groupId = groupId,
                noteId = noteId,
                title = _uiState.value.editTitle,
                content = _uiState.value.editContent.takeIf { it.isNotBlank() }
            )) {
                is Result.Success -> {
                    _uiState.update { it.copy(isEditMode = false, isLoading = false) }
                    loadNote(groupId, noteId)
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = "保存失败") }
                }
                else -> {}
            }
        }
    }

    fun deleteNote(groupId: Int, noteId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            when (noteRepository.deleteNote(groupId, noteId)) {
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

