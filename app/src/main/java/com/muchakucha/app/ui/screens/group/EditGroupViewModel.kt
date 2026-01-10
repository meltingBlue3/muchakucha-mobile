package com.muchakucha.app.ui.screens.group

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muchakucha.app.domain.model.Result
import com.muchakucha.app.domain.repository.GroupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EditGroupUiState(
    val name: String = "",
    val description: String = "",
    val nameError: String? = null,
    val isLoading: Boolean = false,
    val isUpdating: Boolean = false,
    val error: String? = null,
    val groupLoaded: Boolean = false
)

@HiltViewModel
class EditGroupViewModel @Inject constructor(
    private val groupRepository: GroupRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditGroupUiState())
    val uiState: StateFlow<EditGroupUiState> = _uiState.asStateFlow()

    fun loadGroup(groupId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            when (val result = groupRepository.getGroup(groupId)) {
                is Result.Success -> {
                    val group = result.data
                    _uiState.update {
                        it.copy(
                            name = group.name,
                            description = group.description ?: "",
                            isLoading = false,
                            groupLoaded = true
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
                else -> {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name, nameError = null, error = null) }
    }

    fun onDescriptionChange(description: String) {
        _uiState.update { it.copy(description = description, error = null) }
    }

    fun updateGroup(groupId: Int, onSuccess: () -> Unit) {
        // 验证
        val nameError = validateName(_uiState.value.name)
        if (nameError != null) {
            _uiState.update { it.copy(nameError = nameError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isUpdating = true, error = null) }

            val description = _uiState.value.description.takeIf { it.isNotBlank() }
            when (val result = groupRepository.updateGroup(
                groupId,
                _uiState.value.name.takeIf { it.isNotBlank() },
                description
            )) {
                is Result.Success -> {
                    _uiState.update { it.copy(isUpdating = false) }
                    onSuccess()
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isUpdating = false,
                            error = result.message ?: "更新失败，请重试"
                        )
                    }
                }
                else -> {
                    _uiState.update { it.copy(isUpdating = false) }
                }
            }
        }
    }

    private fun validateName(name: String): String? {
        return when {
            name.isBlank() -> "群组名称不能为空"
            name.length > 100 -> "群组名称不能超过100个字符"
            else -> null
        }
    }
}

