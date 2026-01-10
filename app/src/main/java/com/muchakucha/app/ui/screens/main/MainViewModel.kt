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

    // 用于跟踪初始加载状态，避免在初始加载时误触发新群组选择
    private var isInitialLoadComplete = false

    init {
        // 先加载群组，加载完成后再启用新群组检测
        viewModelScope.launch {
            loadGroups()
            // 等待初始加载完成后再启用新群组检测
            isInitialLoadComplete = true
        }
        
        // 观察群组变化，自动检测新群组并处理群组选择
        viewModelScope.launch {
            var knownGroupIds = emptySet<Int>()
            var hasInitializedKnownGroups = false
            
            groupRepository.groupsFlow.collect { groups ->
                val newGroupIds = groups.map { it.id }.toSet()
                val currentGroupId = _otherState.value.currentGroupId
                
                // 如果是第一次接收到非空列表，初始化 knownGroupIds，但不触发检测
                if (!hasInitializedKnownGroups && newGroupIds.isNotEmpty()) {
                    knownGroupIds = newGroupIds
                    hasInitializedKnownGroups = true
                } else if (hasInitializedKnownGroups && isInitialLoadComplete) {
                    // 检测新群组（仅在已知群组已初始化且初始加载完成后）
                    if (newGroupIds.size > knownGroupIds.size) {
                        // 找到新增的群组
                        val newGroupId = newGroupIds.minus(knownGroupIds).firstOrNull()
                        newGroupId?.let { id ->
                            val newGroup = groups.find { it.id == id }
                            newGroup?.let { group ->
                                // 自动选择新创建的群组
                                selectGroup(group.id, group.name)
                            }
                        }
                    }
                    
                    // 如果当前选择的群组不在新列表中，需要重新选择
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
                    
                    // 更新已知群组 ID 集合
                    knownGroupIds = newGroupIds
                }
            }
        }
    }

    private suspend fun loadGroups() {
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

