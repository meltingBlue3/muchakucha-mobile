package com.muchakucha.app.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// 标签响应
@JsonClass(generateAdapter = true)
data class LabelDto(
    @Json(name = "id") val id: Int,
    @Json(name = "group_id") val groupId: Int,
    @Json(name = "name") val name: String,
    @Json(name = "color") val color: String = "#3B82F6",
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

// 标签带统计信息
@JsonClass(generateAdapter = true)
data class LabelWithStatsDto(
    @Json(name = "id") val id: Int,
    @Json(name = "group_id") val groupId: Int,
    @Json(name = "name") val name: String,
    @Json(name = "color") val color: String = "#3B82F6",
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String,
    @Json(name = "event_count") val eventCount: Int = 0,
    @Json(name = "task_count") val taskCount: Int = 0
)

// 标签创建请求
@JsonClass(generateAdapter = true)
data class LabelCreateDto(
    @Json(name = "name") val name: String,
    @Json(name = "color") val color: String = "#3B82F6"
)

// 标签更新请求
@JsonClass(generateAdapter = true)
data class LabelUpdateDto(
    @Json(name = "name") val name: String?,
    @Json(name = "color") val color: String?
)

