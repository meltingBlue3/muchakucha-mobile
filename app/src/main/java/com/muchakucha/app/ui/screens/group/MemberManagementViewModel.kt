package com.muchakucha.app.ui.screens.group

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muchakucha.app.domain.model.GroupMemberDetail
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

data class MemberManagementUiState(
    val members: List<GroupMemberDetail> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val showAddDialog: Boolean = false,
    val showEditRoleDialog: Boolean = false,
    val showDeleteMemberDialog: Boolean = false,
    val selectedMember: GroupMemberDetail? = null,
    val email: String = "",
    val selectedRole: GroupRole = GroupRole.MEMBER,
    val currentUserRole: GroupRole? = null,
    val currentGroupId: Int? = null
)

@HiltViewModel
class MemberManagementViewModel @Inject constructor(
    private val groupRepository: GroupRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MemberManagementUiState())
    val uiState: StateFlow<MemberManagementUiState> = _uiState.asStateFlow()

    fun loadMembers(groupId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, currentGroupId = groupId) }
            
            // 同时加载成员和当前用户信息以确定权限
            val membersResult = groupRepository.getGroupMembers(groupId)
            val currentUserResult = authRepository.getCurrentUser()
            
            when (membersResult) {
                is Result.Success -> {
                    // 确定当前用户角色
                    val currentUserRole = if (currentUserResult is Result.Success) {
                        val currentUser = currentUserResult.data
                        membersResult.data.find { it.userId == currentUser.id }?.role
                    } else {
                        null
                    }
                    
                    _uiState.update {
                        it.copy(
                            members = membersResult.data,
                            currentUserRole = currentUserRole,
                            isLoading = false
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = membersResult.message ?: "加载失败"
                        )
                    }
                }
                else -> {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    fun showAddMemberDialog() {
        _uiState.update { 
            it.copy(
                showAddDialog = true,
                email = "",
                selectedRole = GroupRole.MEMBER
            ) 
        }
    }

    fun hideAddMemberDialog() {
        _uiState.update { it.copy(showAddDialog = false, email = "") }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email) }
    }

    fun onRoleChange(role: GroupRole) {
        _uiState.update { it.copy(selectedRole = role) }
    }

    fun addMember() {
        val groupId = _uiState.value.currentGroupId ?: return
        val email = _uiState.value.email.trim()
        
        if (email.isBlank()) {
            _uiState.update { it.copy(error = "邮箱不能为空") }
            return
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.update { it.copy(error = "请输入有效的邮箱地址") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            when (val result = groupRepository.addMember(groupId, email, _uiState.value.selectedRole)) {
                is Result.Success -> {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            showAddDialog = false,
                            email = ""
                        ) 
                    }
                    // 刷新成员列表
                    loadMembers(groupId)
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message ?: "添加成员失败"
                        )
                    }
                }
                else -> {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    fun showEditRoleDialog(member: GroupMemberDetail) {
        _uiState.update {
            it.copy(
                showEditRoleDialog = true,
                selectedMember = member,
                selectedRole = member.role
            )
        }
    }

    fun hideEditRoleDialog() {
        _uiState.update { it.copy(showEditRoleDialog = false, selectedMember = null) }
    }

    fun updateMemberRole() {
        val groupId = _uiState.value.currentGroupId ?: return
        val member = _uiState.value.selectedMember ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            when (val result = groupRepository.updateMemberRole(
                groupId,
                member.userId,
                _uiState.value.selectedRole
            )) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            showEditRoleDialog = false,
                            selectedMember = null
                        )
                    }
                    // 刷新成员列表
                    loadMembers(groupId)
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message ?: "更新角色失败"
                        )
                    }
                }
                else -> {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    fun showDeleteMemberDialog(member: GroupMemberDetail) {
        _uiState.update {
            it.copy(
                showDeleteMemberDialog = true,
                selectedMember = member
            )
        }
    }

    fun hideDeleteMemberDialog() {
        _uiState.update { it.copy(showDeleteMemberDialog = false, selectedMember = null) }
    }

    fun removeMember() {
        val groupId = _uiState.value.currentGroupId ?: return
        val member = _uiState.value.selectedMember ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, showDeleteMemberDialog = false) }
            
            when (val result = groupRepository.removeMember(groupId, member.userId)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedMember = null
                        )
                    }
                    // 刷新成员列表
                    loadMembers(groupId)
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message ?: "删除成员失败"
                        )
                    }
                }
                else -> {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    fun canManageMembers(): Boolean {
        val role = _uiState.value.currentUserRole
        return role == GroupRole.OWNER || role == GroupRole.ADMIN
    }

    fun canEditMember(member: GroupMemberDetail): Boolean {
        if (!canManageMembers()) return false
        // 不能修改 OWNER 的角色
        if (member.role == GroupRole.OWNER) return false
        // OWNER 可以修改 ADMIN，但 ADMIN 不能修改其他 ADMIN（除非是 OWNER）
        val currentRole = _uiState.value.currentUserRole
        if (currentRole == GroupRole.ADMIN && member.role == GroupRole.ADMIN) return false
        return true
    }

    fun canDeleteMember(member: GroupMemberDetail): Boolean {
        if (!canManageMembers()) return false
        // 不能删除 OWNER
        if (member.role == GroupRole.OWNER) return false
        // OWNER 可以删除 ADMIN，但 ADMIN 不能删除其他 ADMIN
        val currentRole = _uiState.value.currentUserRole
        if (currentRole == GroupRole.ADMIN && member.role == GroupRole.ADMIN) return false
        return true
    }
}

