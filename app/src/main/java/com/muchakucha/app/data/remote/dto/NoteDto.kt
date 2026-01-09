package com.muchakucha.app.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// 笔记响应
@JsonClass(generateAdapter = true)
data class NoteDto(
    @Json(name = "id") val id: Int,
    @Json(name = "group_id") val groupId: Int,
    @Json(name = "title") val title: String,
    @Json(name = "content") val content: String?,
    @Json(name = "created_by") val createdBy: Int,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

// 笔记创建请求
@JsonClass(generateAdapter = true)
data class NoteCreateDto(
    @Json(name = "title") val title: String,
    @Json(name = "content") val content: String?
)

// 笔记更新请求
@JsonClass(generateAdapter = true)
data class NoteUpdateDto(
    @Json(name = "title") val title: String?,
    @Json(name = "content") val content: String?
)

