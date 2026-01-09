package com.muchakucha.app.ui.screens.label

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muchakucha.app.domain.model.Label
import com.muchakucha.app.domain.model.Result
import com.muchakucha.app.domain.repository.LabelRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LabelManagementUiState(
    val labels: List<Label> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class LabelManagementViewModel @Inject constructor(
    private val labelRepository: LabelRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LabelManagementUiState())
    val uiState: StateFlow<LabelManagementUiState> = _uiState.asStateFlow()

    fun loadLabels(groupId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            when (val result = labelRepository.getLabels(groupId)) {
                is Result.Success -> {
                    _uiState.update { it.copy(labels = result.data, isLoading = false) }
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

    fun createLabel(groupId: Int, name: String, color: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            when (labelRepository.createLabel(groupId, name, color)) {
                is Result.Success -> {
                    loadLabels(groupId)
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = "创建失败") }
                }
                else -> {}
            }
        }
    }

    fun deleteLabel(groupId: Int, labelId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            when (labelRepository.deleteLabel(groupId, labelId)) {
                is Result.Success -> {
                    loadLabels(groupId)
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = "删除失败") }
                }
                else -> {}
            }
        }
    }
}

