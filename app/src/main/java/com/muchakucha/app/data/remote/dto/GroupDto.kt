package com.muchakucha.app.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// 群组响应
@JsonClass(generateAdapter = true)
data class GroupDto(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val name: String,
    @Json(name = "description") val description: String?,
    @Json(name = "created_by") val createdBy: Int,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

// 群组创建请求
@JsonClass(generateAdapter = true)
data class GroupCreateDto(
    @Json(name = "name") val name: String,
    @Json(name = "description") val description: String?
)

// 群组更新请求
@JsonClass(generateAdapter = true)
data class GroupUpdateDto(
    @Json(name = "name") val name: String?,
    @Json(name = "description") val description: String?
)

// 群组成员详情
@JsonClass(generateAdapter = true)
data class GroupMemberDetailDto(
    @Json(name = "id") val id: Int,
    @Json(name = "group_id") val groupId: Int,
    @Json(name = "user_id") val userId: Int,
    @Json(name = "role") val role: String,
    @Json(name = "joined_at") val joinedAt: String,
    @Json(name = "user_email") val userEmail: String,
    @Json(name = "user_nickname") val userNickname: String
)

// 添加成员请求
@JsonClass(generateAdapter = true)
data class GroupMemberAddDto(
    @Json(name = "email") val email: String,
    @Json(name = "role") val role: String = "member"
)

// 更新成员角色请求
@JsonClass(generateAdapter = true)
data class GroupMemberUpdateDto(
    @Json(name = "role") val role: String
)

