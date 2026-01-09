package com.muchakucha.app.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// 标签基础信息
@JsonClass(generateAdapter = true)
data class LabelBasicDto(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val name: String,
    @Json(name = "color") val color: String
)

// 事件响应
@JsonClass(generateAdapter = true)
data class EventDto(
    @Json(name = "id") val id: Int,
    @Json(name = "group_id") val groupId: Int,
    @Json(name = "title") val title: String,
    @Json(name = "description") val description: String?,
    @Json(name = "start_time") val startTime: String,
    @Json(name = "end_time") val endTime: String,
    @Json(name = "all_day") val allDay: Boolean = false,
    @Json(name = "location") val location: String?,
    @Json(name = "created_by") val createdBy: Int,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String,
    @Json(name = "labels") val labels: List<LabelBasicDto> = emptyList()
)

// 事件创建请求
@JsonClass(generateAdapter = true)
data class EventCreateDto(
    @Json(name = "title") val title: String,
    @Json(name = "description") val description: String?,
    @Json(name = "start_time") val startTime: String,
    @Json(name = "end_time") val endTime: String,
    @Json(name = "all_day") val allDay: Boolean = false,
    @Json(name = "location") val location: String?,
    @Json(name = "label_ids") val labelIds: List<Int> = emptyList()
)

// 事件更新请求
@JsonClass(generateAdapter = true)
data class EventUpdateDto(
    @Json(name = "title") val title: String?,
    @Json(name = "description") val description: String?,
    @Json(name = "start_time") val startTime: String?,
    @Json(name = "end_time") val endTime: String?,
    @Json(name = "all_day") val allDay: Boolean?,
    @Json(name = "location") val location: String?,
    @Json(name = "label_ids") val labelIds: List<Int>?
)

