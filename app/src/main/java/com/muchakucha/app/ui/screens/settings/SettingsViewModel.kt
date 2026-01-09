package com.muchakucha.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muchakucha.app.domain.model.Result
import com.muchakucha.app.domain.model.User
import com.muchakucha.app.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val user: User? = null,
    val nickname: String = "",
    val nicknameError: String? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val saveSuccess: Boolean = false,
    val hasChanges: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun loadCurrentUser() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            when (val result = authRepository.getCurrentUser()) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            user = result.data,
                            nickname = result.data.nickname,
                            isLoading = false
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message ?: "加载失败"
                        )
                    }
                }
                else -> {}
            }
        }
    }

    fun onNicknameChange(nickname: String) {
        val hasChanges = nickname != (_uiState.value.user?.nickname ?: "")
        _uiState.update {
            it.copy(
                nickname = nickname,
                nicknameError = null,
                error = null,
                saveSuccess = false,
                hasChanges = hasChanges
            )
        }
    }

    fun saveNickname() {
        val nicknameError = validateNickname(_uiState.value.nickname)
        if (nicknameError != null) {
            _uiState.update { it.copy(nicknameError = nicknameError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null, saveSuccess = false) }
            
            when (val result = authRepository.updateCurrentUser(_uiState.value.nickname)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            user = result.data,
                            isSaving = false,
                            saveSuccess = true,
                            hasChanges = false
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            error = result.message ?: "保存失败"
                        )
                    }
                }
                else -> {}
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }

    private fun validateNickname(nickname: String): String? {
        return when {
            nickname.isBlank() -> "昵称不能为空"
            nickname.length > 50 -> "昵称不能超过50个字符"
            else -> null
        }
    }
}

