package com.muchakucha.app.domain.repository

import com.muchakucha.app.domain.model.Result
import com.muchakucha.app.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun register(email: String, password: String, nickname: String): Result<User>
    suspend fun login(email: String, password: String): Result<String>
    suspend fun getCurrentUser(): Result<User>
    suspend fun updateCurrentUser(nickname: String): Result<User>
    suspend fun logout()
    fun isLoggedIn(): Flow<Boolean>
}

