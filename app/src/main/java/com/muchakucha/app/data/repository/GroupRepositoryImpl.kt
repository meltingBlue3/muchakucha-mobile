package com.muchakucha.app.data.repository

import com.muchakucha.app.data.mapper.toDomain
import com.muchakucha.app.data.remote.api.GroupApi
import com.muchakucha.app.data.remote.dto.GroupCreateDto
import com.muchakucha.app.data.remote.dto.GroupMemberAddDto
import com.muchakucha.app.data.remote.dto.GroupMemberUpdateDto
import com.muchakucha.app.data.remote.dto.GroupUpdateDto
import com.muchakucha.app.domain.model.Group
import com.muchakucha.app.domain.model.GroupMemberDetail
import com.muchakucha.app.domain.model.GroupRole
import com.muchakucha.app.domain.model.Result
import com.muchakucha.app.domain.repository.GroupRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class GroupRepositoryImpl @Inject constructor(
    private val groupApi: GroupApi
) : GroupRepository {

    private val _groupsStateFlow = MutableStateFlow<List<Group>>(emptyList())
    override val groupsFlow: StateFlow<List<Group>> = _groupsStateFlow.asStateFlow()

    override suspend fun getMyGroups(): Result<List<Group>> {
        return try {
            val response = groupApi.getMyGroups()
            val groups = response.map { it.toDomain() }
            _groupsStateFlow.value = groups
            Result.Success(groups)
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun createGroup(name: String, description: String?): Result<Group> {
        return try {
            val response = groupApi.createGroup(
                GroupCreateDto(name = name, description = description)
            )
            val newGroup = response.toDomain()
            // 乐观更新：立即添加到列表
            _groupsStateFlow.value = _groupsStateFlow.value + newGroup
            // 重新同步确保数据一致性
            getMyGroups()
            Result.Success(newGroup)
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun getGroup(groupId: Int): Result<Group> {
        return try {
            val response = groupApi.getGroup(groupId)
            Result.Success(response.toDomain())
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun updateGroup(groupId: Int, name: String?, description: String?): Result<Group> {
        return try {
            val response = groupApi.updateGroup(
                groupId,
                GroupUpdateDto(name = name, description = description)
            )
            val updatedGroup = response.toDomain()
            // 更新列表中的群组
            _groupsStateFlow.value = _groupsStateFlow.value.map { group ->
                if (group.id == groupId) updatedGroup else group
            }
            Result.Success(updatedGroup)
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun deleteGroup(groupId: Int): Result<Unit> {
        return try {
            groupApi.deleteGroup(groupId)
            // 从列表中移除
            _groupsStateFlow.value = _groupsStateFlow.value.filter { it.id != groupId }
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun getGroupMembers(groupId: Int): Result<List<GroupMemberDetail>> {
        return try {
            val response = groupApi.getGroupMembers(groupId)
            Result.Success(response.map { it.toDomain() })
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun addMember(groupId: Int, email: String, role: GroupRole): Result<Unit> {
        return try {
            groupApi.addMember(
                groupId,
                GroupMemberAddDto(email = email, role = role.value)
            )
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun updateMemberRole(groupId: Int, userId: Int, role: GroupRole): Result<Unit> {
        return try {
            groupApi.updateMemberRole(
                groupId,
                userId,
                GroupMemberUpdateDto(role = role.value)
            )
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun removeMember(groupId: Int, userId: Int): Result<Unit> {
        return try {
            groupApi.removeMember(groupId, userId)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }
}

