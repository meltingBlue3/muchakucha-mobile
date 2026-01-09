package com.muchakucha.app.ui.screens.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muchakucha.app.data.local.PreferencesManager
import com.muchakucha.app.domain.model.Group
import com.muchakucha.app.domain.model.Result
import com.muchakucha.app.domain.repository.AuthRepository
import com.muchakucha.app.domain.repository.GroupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MainUiState(
    val currentGroupId: Int? = null,
    val currentGroupName: String? = null,
    val groups: List<Group> = emptyList(),
    val isLoading: Boolean = false,
    val showGroupPicker: Boolean = false
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val groupRepository: GroupRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        loadGroups()
    }

    fun loadGroups() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            when (val result = groupRepository.getMyGroups()) {
                is Result.Success -> {
                    val groups = result.data
                    _uiState.update { it.copy(groups = groups, isLoading = false) }
                    
                    // 恢复上次选择的群组，或选择第一个
                    val savedGroupId = preferencesManager.getCurrentGroupId()
                    val groupToSelect = when {
                        savedGroupId != null && groups.any { it.id == savedGroupId } -> {
                            groups.first { it.id == savedGroupId }
                        }
                        groups.isNotEmpty() -> groups.first()
                        else -> null
                    }
                    
                    groupToSelect?.let { selectGroup(it.id, it.name) }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                }
                else -> {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    fun selectGroup(groupId: Int, groupName: String? = null) {
        val name = groupName ?: _uiState.value.groups.find { it.id == groupId }?.name
        _uiState.update { 
            it.copy(
                currentGroupId = groupId,
                currentGroupName = name,
                showGroupPicker = false
            )
        }
        preferencesManager.saveCurrentGroupId(groupId)
    }

    fun showGroupPicker() {
        _uiState.update { it.copy(showGroupPicker = true) }
    }

    fun hideGroupPicker() {
        _uiState.update { it.copy(showGroupPicker = false) }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            preferencesManager.clearCurrentGroupId()
        }
    }
}

