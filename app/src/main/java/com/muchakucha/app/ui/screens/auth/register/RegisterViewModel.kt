package com.muchakucha.app.ui.screens.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muchakucha.app.domain.model.Result
import com.muchakucha.app.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val email: String = "",
    val nickname: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val emailError: String? = null,
    val nicknameError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val registerSuccess: Boolean = false
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, emailError = null, error = null) }
    }

    fun onNicknameChange(nickname: String) {
        _uiState.update { it.copy(nickname = nickname, nicknameError = null, error = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, passwordError = null, error = null) }
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _uiState.update { it.copy(confirmPassword = confirmPassword, confirmPasswordError = null, error = null) }
    }

    fun register() {
        // 验证输入
        val emailError = validateEmail(_uiState.value.email)
        val nicknameError = validateNickname(_uiState.value.nickname)
        val passwordError = validatePassword(_uiState.value.password)
        val confirmPasswordError = validateConfirmPassword(
            _uiState.value.password,
            _uiState.value.confirmPassword
        )

        if (emailError != null || nicknameError != null || 
            passwordError != null || confirmPasswordError != null) {
            _uiState.update {
                it.copy(
                    emailError = emailError,
                    nicknameError = nicknameError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmPasswordError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            // 注册
            when (val registerResult = authRepository.register(
                _uiState.value.email,
                _uiState.value.password,
                _uiState.value.nickname
            )) {
                is Result.Success -> {
                    // 注册成功后自动登录
                    when (val loginResult = authRepository.login(
                        _uiState.value.email,
                        _uiState.value.password
                    )) {
                        is Result.Success -> {
                            _uiState.update { it.copy(isLoading = false, registerSuccess = true) }
                        }
                        is Result.Error -> {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    error = "注册成功但登录失败，请手动登录"
                                )
                            }
                        }
                        else -> {}
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = registerResult.message ?: "注册失败，请重试"
                        )
                    }
                }
                else -> {}
            }
        }
    }

    private fun validateEmail(email: String): String? {
        return when {
            email.isBlank() -> "邮箱不能为空"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "邮箱格式不正确"
            else -> null
        }
    }

    private fun validateNickname(nickname: String): String? {
        return when {
            nickname.isBlank() -> "昵称不能为空"
            nickname.length > 50 -> "昵称不能超过50个字符"
            else -> null
        }
    }

    private fun validatePassword(password: String): String? {
        return when {
            password.isBlank() -> "密码不能为空"
            password.length < 6 -> "密码至少需要6个字符"
            else -> null
        }
    }

    private fun validateConfirmPassword(password: String, confirmPassword: String): String? {
        return when {
            confirmPassword.isBlank() -> "请确认密码"
            password != confirmPassword -> "两次输入的密码不一致"
            else -> null
        }
    }
}

