package com.savers.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.savers.app.data.repository.AuthUser
import com.savers.app.data.repository.DashboardRepository
import com.savers.app.data.repository.DashboardResult
import com.savers.app.data.repository.DashboardSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val user: AuthUser,
    val summary: DashboardSummary? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val requiresLogin: Boolean = false,
)

class DashboardViewModel(
    user: AuthUser,
    private val repository: DashboardRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(DashboardUiState(user = user))
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init { refresh() }

    fun refresh() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.load()) {
                is DashboardResult.Success -> _uiState.update {
                    it.copy(summary = result.summary, isLoading = false, errorMessage = null)
                }
                is DashboardResult.Failure -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.error.message,
                        requiresLogin = result.requiresLogin,
                    )
                }
            }
        }
    }
}
