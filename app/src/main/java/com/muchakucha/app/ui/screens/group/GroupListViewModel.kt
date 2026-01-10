package com.muchakucha.app.ui.screens.group

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muchakucha.app.domain.model.Group
import com.muchakucha.app.domain.model.Result
import com.muchakucha.app.domain.repository.GroupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GroupListUiState(
    val groups: List<Group> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class GroupListViewModel @Inject constructor(
    private val groupRepository: GroupRepository
) : ViewModel() {

    private val _loadingState = MutableStateFlow(
        GroupListUiState(
            isLoading = false,
            error = null
        )
    )

    // 将 groupsFlow 与加载状态合并
    val uiState: StateFlow<GroupListUiState> = combine(
        groupRepository.groupsFlow,
        _loadingState
    ) { groups, loadingState ->
        GroupListUiState(
            groups = groups,
            isLoading = loadingState.isLoading,
            error = loadingState.error
        )
    }.stateIn(
        scope = viewModelScope,
        started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
        initialValue = GroupListUiState()
    )

    fun loadGroups() {
        viewModelScope.launch {
            _loadingState.update { it.copy(isLoading = true, error = null) }
            
            when (val result = groupRepository.getMyGroups()) {
                is Result.Success -> {
                    _loadingState.update { it.copy(isLoading = false) }
                }
                is Result.Error -> {
                    _loadingState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message ?: "加载失败"
                        )
                    }
                }
                else -> {
                    _loadingState.update { it.copy(isLoading = false) }
                }
            }
        }
    }
}

