package com.muchakucha.app.data.repository

import com.muchakucha.app.data.local.TokenManager
import com.muchakucha.app.data.mapper.toDomain
import com.muchakucha.app.data.remote.api.AuthApi
import com.muchakucha.app.data.remote.dto.LoginRequestDto
import com.muchakucha.app.data.remote.dto.UserCreateDto
import com.muchakucha.app.data.remote.dto.UserUpdateDto
import com.muchakucha.app.domain.model.Result
import com.muchakucha.app.domain.model.User
import com.muchakucha.app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val tokenManager: TokenManager
) : AuthRepository {

    override suspend fun register(email: String, password: String, nickname: String): Result<User> {
        return try {
            val response = authApi.register(
                UserCreateDto(email = email, password = password, nickname = nickname)
            )
            Result.Success(response.toDomain())
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun login(email: String, password: String): Result<String> {
        return try {
            val response = authApi.login(
                LoginRequestDto(email = email, password = password)
            )
            tokenManager.saveToken(response.accessToken)
            Result.Success(response.accessToken)
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun getCurrentUser(): Result<User> {
        return try {
            val response = authApi.getCurrentUser()
            Result.Success(response.toDomain())
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun updateCurrentUser(nickname: String): Result<User> {
        return try {
            val response = authApi.updateCurrentUser(
                UserUpdateDto(nickname = nickname)
            )
            Result.Success(response.toDomain())
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun logout() {
        tokenManager.clearToken()
    }

    override fun isLoggedIn(): Flow<Boolean> = flow {
        emit(tokenManager.hasToken())
    }
}

