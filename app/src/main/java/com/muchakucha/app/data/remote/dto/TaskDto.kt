package com.muchakucha.app.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// 任务响应
@JsonClass(generateAdapter = true)
data class TaskDto(
    @Json(name = "id") val id: Int,
    @Json(name = "group_id") val groupId: Int,
    @Json(name = "title") val title: String,
    @Json(name = "description") val description: String?,
    @Json(name = "due_date") val dueDate: String?,
    @Json(name = "status") val status: String = "pending",
    @Json(name = "priority") val priority: String = "medium",
    @Json(name = "assigned_to") val assignedTo: Int?,
    @Json(name = "created_by") val createdBy: Int,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String,
    @Json(name = "labels") val labels: List<LabelBasicDto> = emptyList()
)

// 任务创建请求
@JsonClass(generateAdapter = true)
data class TaskCreateDto(
    @Json(name = "title") val title: String,
    @Json(name = "description") val description: String?,
    @Json(name = "due_date") val dueDate: String?,
    @Json(name = "status") val status: String = "pending",
    @Json(name = "priority") val priority: String = "medium",
    @Json(name = "assigned_to") val assignedTo: Int?,
    @Json(name = "label_ids") val labelIds: List<Int> = emptyList()
)

// 任务更新请求
@JsonClass(generateAdapter = true)
data class TaskUpdateDto(
    @Json(name = "title") val title: String?,
    @Json(name = "description") val description: String?,
    @Json(name = "due_date") val dueDate: String?,
    @Json(name = "status") val status: String?,
    @Json(name = "priority") val priority: String?,
    @Json(name = "assigned_to") val assignedTo: Int?,
    @Json(name = "label_ids") val labelIds: List<Int>?
)

