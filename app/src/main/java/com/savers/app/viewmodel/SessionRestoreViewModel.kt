package com.savers.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.savers.app.data.repository.AuthRepository
import com.savers.app.data.repository.AuthUser
import com.savers.app.data.repository.SessionManager
import com.savers.app.data.repository.SessionRestoreResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SessionRestoreUiState(
    val isChecking: Boolean = true,
    val restoredUser: AuthUser? = null,
    val shouldGoToLogin: Boolean = false,
    val errorMessage: String? = null,
)

class SessionRestoreViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SessionRestoreUiState())
    val uiState: StateFlow<SessionRestoreUiState> = _uiState.asStateFlow()

    init {
        restore()
    }

    fun restore() {
        viewModelScope.launch {
            _uiState.update { it.copy(isChecking = true, errorMessage = null, shouldGoToLogin = false) }
            when (val result = authRepository.restoreSession()) {
                is SessionRestoreResult.Restored -> {
                    sessionManager.setAuthenticatedUser(result.user)
                    _uiState.update { it.copy(isChecking = false, restoredUser = result.user) }
                }
                is SessionRestoreResult.NoSession -> {
                    sessionManager.clearSession(result.notice)
                    _uiState.update { it.copy(isChecking = false, shouldGoToLogin = true) }
                }
                is SessionRestoreResult.NetworkError -> {
                    _uiState.update { it.copy(isChecking = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun onContinueToLogin() {
        _uiState.update { it.copy(shouldGoToLogin = true) }
    }
}
