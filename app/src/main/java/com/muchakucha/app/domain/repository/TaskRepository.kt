package com.muchakucha.app.domain.repository

import com.muchakucha.app.domain.model.Result
import com.muchakucha.app.domain.model.Task
import com.muchakucha.app.domain.model.TaskPriority
import com.muchakucha.app.domain.model.TaskStatus

interface TaskRepository {
    suspend fun getTasks(
        groupId: Int,
        status: TaskStatus? = null,
        priority: TaskPriority? = null,
        labelIds: List<Int>? = null
    ): Result<List<Task>>

    suspend fun createTask(
        groupId: Int,
        title: String,
        description: String?,
        dueDate: String?,
        status: TaskStatus,
        priority: TaskPriority,
        assignedTo: Int?,
        labelIds: List<Int>
    ): Result<Task>

    suspend fun getTask(groupId: Int, taskId: Int): Result<Task>

    suspend fun updateTask(
        groupId: Int,
        taskId: Int,
        title: String?,
        description: String?,
        dueDate: String?,
        status: TaskStatus?,
        priority: TaskPriority?,
        assignedTo: Int?,
        labelIds: List<Int>?
    ): Result<Task>

    suspend fun deleteTask(groupId: Int, taskId: Int): Result<Unit>
}

