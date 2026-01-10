package com.muchakucha.app.data.remote.api

import com.muchakucha.app.data.remote.dto.TaskCreateDto
import com.muchakucha.app.data.remote.dto.TaskDto
import com.muchakucha.app.data.remote.dto.TaskUpdateDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface TaskApi {
    @GET("/api/groups/{group_id}/tasks")
    suspend fun getTasks(
        @Path("group_id") groupId: Int,
        @Query("status") status: String? = null,
        @Query("priority") priority: String? = null,
        @Query("label_ids") labelIds: String? = null
    ): List<TaskDto>

    @POST("/api/groups/{group_id}/tasks")
    suspend fun createTask(
        @Path("group_id") groupId: Int,
        @Body request: TaskCreateDto
    ): TaskDto

    @GET("/api/groups/{group_id}/tasks/{task_id}")
    suspend fun getTask(
        @Path("group_id") groupId: Int,
        @Path("task_id") taskId: Int
    ): TaskDto

    @PUT("/api/groups/{group_id}/tasks/{task_id}")
    suspend fun updateTask(
        @Path("group_id") groupId: Int,
        @Path("task_id") taskId: Int,
        @Body request: TaskUpdateDto
    ): TaskDto

    @DELETE("/api/groups/{group_id}/tasks/{task_id}")
    suspend fun deleteTask(
        @Path("group_id") groupId: Int,
        @Path("task_id") taskId: Int
    ): Response<Unit>
}

