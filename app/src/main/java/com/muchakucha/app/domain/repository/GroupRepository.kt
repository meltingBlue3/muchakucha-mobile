package com.muchakucha.app.domain.repository

import com.muchakucha.app.domain.model.Group
import com.muchakucha.app.domain.model.GroupMemberDetail
import com.muchakucha.app.domain.model.GroupRole
import com.muchakucha.app.domain.model.Result
import kotlinx.coroutines.flow.Flow

interface GroupRepository {
    val groupsFlow: Flow<List<Group>>
    suspend fun getMyGroups(): Result<List<Group>>
    suspend fun createGroup(name: String, description: String?): Result<Group>
    suspend fun getGroup(groupId: Int): Result<Group>
    suspend fun updateGroup(groupId: Int, name: String?, description: String?): Result<Group>
    suspend fun deleteGroup(groupId: Int): Result<Unit>
    suspend fun getGroupMembers(groupId: Int): Result<List<GroupMemberDetail>>
    suspend fun addMember(groupId: Int, email: String, role: GroupRole): Result<Unit>
    suspend fun updateMemberRole(groupId: Int, userId: Int, role: GroupRole): Result<Unit>
    suspend fun removeMember(groupId: Int, userId: Int): Result<Unit>
}

