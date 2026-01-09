package com.muchakucha.app.data.repository

import com.muchakucha.app.data.mapper.toDomain
import com.muchakucha.app.data.remote.api.TaskApi
import com.muchakucha.app.data.remote.dto.TaskCreateDto
import com.muchakucha.app.data.remote.dto.TaskUpdateDto
import com.muchakucha.app.domain.model.Result
import com.muchakucha.app.domain.model.Task
import com.muchakucha.app.domain.model.TaskPriority
import com.muchakucha.app.domain.model.TaskStatus
import com.muchakucha.app.domain.repository.TaskRepository
import javax.inject.Inject

class TaskRepositoryImpl @Inject constructor(
    private val taskApi: TaskApi
) : TaskRepository {

    override suspend fun getTasks(
        groupId: Int,
        status: TaskStatus?,
        priority: TaskPriority?,
        labelIds: List<Int>?
    ): Result<List<Task>> {
        return try {
            val labelIdsStr = labelIds?.joinToString(",")
            val response = taskApi.getTasks(
                groupId,
                status?.value,
                priority?.value,
                labelIdsStr
            )
            Result.Success(response.map { it.toDomain() })
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun createTask(
        groupId: Int,
        title: String,
        description: String?,
        dueDate: String?,
        status: TaskStatus,
        priority: TaskPriority,
        assignedTo: Int?,
        labelIds: List<Int>
    ): Result<Task> {
        return try {
            val response = taskApi.createTask(
                groupId,
                TaskCreateDto(
                    title = title,
                    description = description,
                    dueDate = dueDate,
                    status = status.value,
                    priority = priority.value,
                    assignedTo = assignedTo,
                    labelIds = labelIds
                )
            )
            Result.Success(response.toDomain())
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun getTask(groupId: Int, taskId: Int): Result<Task> {
        return try {
            val response = taskApi.getTask(groupId, taskId)
            Result.Success(response.toDomain())
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun updateTask(
        groupId: Int,
        taskId: Int,
        title: String?,
        description: String?,
        dueDate: String?,
        status: TaskStatus?,
        priority: TaskPriority?,
        assignedTo: Int?,
        labelIds: List<Int>?
    ): Result<Task> {
        return try {
            val response = taskApi.updateTask(
                groupId,
                taskId,
                TaskUpdateDto(
                    title = title,
                    description = description,
                    dueDate = dueDate,
                    status = status?.value,
                    priority = priority?.value,
                    assignedTo = assignedTo,
                    labelIds = labelIds
                )
            )
            Result.Success(response.toDomain())
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun deleteTask(groupId: Int, taskId: Int): Result<Unit> {
        return try {
            taskApi.deleteTask(groupId, taskId)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }
}

