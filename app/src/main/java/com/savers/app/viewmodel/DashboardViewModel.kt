package com.savers.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.savers.app.data.repository.AuthUser
import com.savers.app.data.repository.DashboardRepository
import com.savers.app.data.repository.DashboardResult
import com.savers.app.data.repository.DashboardSummary
import kotlinx.coroutines.Job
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
    val isOfflineReadOnly: Boolean = false,
    val cachedAtMillis: Long? = null,
    val isOfflineEmpty: Boolean = false,
) {
    /**
     * Menyinkronkan perubahan profil/role user ke state Dashboard.
     * Mengembalikan Pair(stateBaru, perluMuatUlang) agar tidak memicu refresh loop.
     */
    fun applySyncedUser(updatedUser: AuthUser): Pair<DashboardUiState, Boolean> {
        if (updatedUser == user) return this to false
        val nextSummary = if (updatedUser.role != "PRO") {
            summary?.copy(budgetSummary = null)
        } else {
            summary
        }
        return copy(user = updatedUser, summary = nextSummary) to true
    }
}

class DashboardViewModel(
    user: AuthUser,
    private val repository: DashboardRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(DashboardUiState(user = user))
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    private var refreshJob: Job? = null

    init { refresh() }

    fun syncUser(updatedUser: AuthUser) {
        var shouldRefresh = false
        _uiState.update { current ->
            val (nextState, changed) = current.applySyncedUser(updatedUser)
            shouldRefresh = changed
            nextState
        }
        if (shouldRefresh) {
            refresh()
        }
    }

    fun refresh() {
        refreshJob?.cancel()
        val currentUser = _uiState.value.user
        refreshJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, isOfflineEmpty = false) }
            when (val result = repository.load(currentUser)) {
                is DashboardResult.Success -> _uiState.update {
                    it.copy(
                        summary = result.summary,
                        isLoading = false,
                        errorMessage = null,
                        isOfflineReadOnly = false,
                        cachedAtMillis = null,
                        isOfflineEmpty = false,
                    )
                }
                is DashboardResult.OfflineCached -> _uiState.update {
                    it.copy(
                        summary = result.summary,
                        isLoading = false,
                        errorMessage = null,
                        isOfflineReadOnly = true,
                        cachedAtMillis = result.cachedAtMillis,
                        isOfflineEmpty = false,
                    )
                }
                is DashboardResult.OfflineEmpty -> _uiState.update {
                    it.copy(
                        summary = null,
                        isLoading = false,
                        errorMessage = result.message,
                        isOfflineReadOnly = true,
                        cachedAtMillis = null,
                        isOfflineEmpty = true,
                    )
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
