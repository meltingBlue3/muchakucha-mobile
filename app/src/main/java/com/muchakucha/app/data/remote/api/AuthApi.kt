package com.muchakucha.app.data.remote.api

import com.muchakucha.app.data.remote.dto.LoginRequestDto
import com.muchakucha.app.data.remote.dto.TokenDto
import com.muchakucha.app.data.remote.dto.UserCreateDto
import com.muchakucha.app.data.remote.dto.UserDto
import com.muchakucha.app.data.remote.dto.UserUpdateDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

interface AuthApi {
    @POST("/api/auth/register")
    suspend fun register(@Body request: UserCreateDto): UserDto

    @POST("/api/auth/login")
    suspend fun login(@Body request: LoginRequestDto): TokenDto

    @GET("/api/auth/me")
    suspend fun getCurrentUser(): UserDto

    @PUT("/api/users/me")
    suspend fun updateCurrentUser(@Body request: UserUpdateDto): UserDto
}

