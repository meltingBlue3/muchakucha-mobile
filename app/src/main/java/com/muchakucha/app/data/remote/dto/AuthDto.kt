package com.muchakucha.app.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// 用户创建请求
@JsonClass(generateAdapter = true)
data class UserCreateDto(
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String,
    @Json(name = "nickname") val nickname: String
)

// 登录请求
@JsonClass(generateAdapter = true)
data class LoginRequestDto(
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String
)

// Token 响应
@JsonClass(generateAdapter = true)
data class TokenDto(
    @Json(name = "access_token") val accessToken: String,
    @Json(name = "token_type") val tokenType: String = "bearer"
)

// 用户响应
@JsonClass(generateAdapter = true)
data class UserDto(
    @Json(name = "id") val id: Int,
    @Json(name = "email") val email: String,
    @Json(name = "nickname") val nickname: String,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

// 用户更新请求
@JsonClass(generateAdapter = true)
data class UserUpdateDto(
    @Json(name = "nickname") val nickname: String?
)

