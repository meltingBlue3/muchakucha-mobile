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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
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

    private val _otherState = MutableStateFlow(
        MainUiState(
            isLoading = false,
            showGroupPicker = false
        )
    )
    
    // 将 groupsFlow 与 UI 状态合并
    val uiState: StateFlow<MainUiState> = combine(
        groupRepository.groupsFlow,
        _otherState
    ) { groups, otherState ->
        MainUiState(
            currentGroupId = otherState.currentGroupId,
            currentGroupName = otherState.currentGroupName,
            groups = groups,
            isLoading = otherState.isLoading,
            showGroupPicker = otherState.showGroupPicker
        )
    }.stateIn(
        scope = viewModelScope,
        started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    init {
        loadGroups()
        // 观察群组变化，如果当前选择的群组不在新列表中，则重新选择
        viewModelScope.launch {
            groupRepository.groupsFlow.collect { groups ->
                val currentGroupId = _otherState.value.currentGroupId
                // 如果当前有选择的群组，但该群组不在新列表中，需要重新选择
                if (currentGroupId != null && groups.isNotEmpty() && groups.none { it.id == currentGroupId }) {
                    // 当前群组不存在了，选择第一个或保存的群组
                    val savedGroupId = preferencesManager.getCurrentGroupId()
                    val groupToSelect = when {
                        savedGroupId != null && groups.any { it.id == savedGroupId } -> {
                            groups.first { it.id == savedGroupId }
                        }
                        else -> groups.first()
                    }
                    selectGroup(groupToSelect.id, groupToSelect.name)
                }
            }
        }
    }

    fun loadGroups() {
        viewModelScope.launch {
            _otherState.update { it.copy(isLoading = true) }
            
            when (val result = groupRepository.getMyGroups()) {
                is Result.Success -> {
                    _otherState.update { it.copy(isLoading = false) }
                    
                    // 加载成功后，如果当前没有选择的群组，则自动选择
                    val groups = result.data
                    val currentGroupId = _otherState.value.currentGroupId
                    if (currentGroupId == null && groups.isNotEmpty()) {
                        val savedGroupId = preferencesManager.getCurrentGroupId()
                        val groupToSelect = when {
                            savedGroupId != null && groups.any { it.id == savedGroupId } -> {
                                groups.first { it.id == savedGroupId }
                            }
                            else -> groups.first()
                        }
                        selectGroup(groupToSelect.id, groupToSelect.name)
                    }
                }
                is Result.Error -> {
                    _otherState.update { it.copy(isLoading = false) }
                }
                else -> {
                    _otherState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    fun selectGroup(groupId: Int, groupName: String? = null) {
        val name = groupName ?: uiState.value.groups.find { it.id == groupId }?.name
        _otherState.update { 
            it.copy(
                currentGroupId = groupId,
                currentGroupName = name,
                showGroupPicker = false
            )
        }
        preferencesManager.saveCurrentGroupId(groupId)
    }

    fun showGroupPicker() {
        _otherState.update { it.copy(showGroupPicker = true) }
    }

    fun hideGroupPicker() {
        _otherState.update { it.copy(showGroupPicker = false) }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            preferencesManager.clearCurrentGroupId()
        }
    }
}

