package com.muchakucha.app.ui.screens.group

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muchakucha.app.domain.model.Group
import com.muchakucha.app.domain.model.GroupRole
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

data class GroupDetailUiState(
    val group: Group? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentUserRole: GroupRole? = null,
    val showDeleteDialog: Boolean = false
)

@HiltViewModel
class GroupDetailViewModel @Inject constructor(
    private val groupRepository: GroupRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GroupDetailUiState())
    val uiState: StateFlow<GroupDetailUiState> = _uiState.asStateFlow()

    fun loadGroup(groupId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            // 同时加载群组和成员列表以确定权限
            val groupResult = groupRepository.getGroup(groupId)
            val membersResult = groupRepository.getGroupMembers(groupId)
            val currentUserResult = authRepository.getCurrentUser()
            
            when (groupResult) {
                is Result.Success -> {
                    // 确定当前用户角色
                    val currentUserRole = when {
                        currentUserResult is Result.Success && membersResult is Result.Success -> {
                            val currentUser = currentUserResult.data
                            membersResult.data.find { it.userId == currentUser.id }?.role
                        }
                        else -> null
                    }
                    
                    _uiState.update {
                        it.copy(
                            group = groupResult.data,
                            currentUserRole = currentUserRole,
                            isLoading = false
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = groupResult.message ?: "加载失败"
                        )
                    }
                }
                else -> {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    fun deleteGroup(groupId: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, showDeleteDialog = false) }
            
            when (val result = groupRepository.deleteGroup(groupId)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    onSuccess()
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message ?: "删除失败"
                        )
                    }
                }
                else -> {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    fun showDeleteDialog() {
        _uiState.update { it.copy(showDeleteDialog = true) }
    }

    fun hideDeleteDialog() {
        _uiState.update { it.copy(showDeleteDialog = false) }
    }

    fun canEditOrDelete(): Boolean {
        val role = _uiState.value.currentUserRole
        return role == GroupRole.OWNER || role == GroupRole.ADMIN
    }
}

