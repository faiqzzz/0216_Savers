package com.savers.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.savers.app.data.repository.AuthUser
import com.savers.app.data.repository.ProfileRepository
import com.savers.app.data.repository.ProfileResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: AuthUser,
    val nameInput: String = user.name,
    val email: String = user.email,
    val role: String = user.role,
    val preferences: Map<String, String> = emptyMap(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isLoggingOut: Boolean = false,
    val isSwitchingPlan: Boolean = false,
    val isLogoutDialogVisible: Boolean = false,
    val nameError: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val updatedUser: AuthUser? = null,
    val loggedOut: Boolean = false,
)

class ProfileViewModel(
    user: AuthUser,
    private val repository: ProfileRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState(user = user))
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init { refresh() }

    fun refresh() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.loadProfile()) {
                is ProfileResult.Success -> {
                    val p = res.data
                    val syncedUser = AuthUser(id = p.id, name = p.name, email = p.email, role = p.role)
                    _uiState.update {
                        it.copy(
                            user = syncedUser,
                            nameInput = p.name,
                            email = p.email,
                            role = p.role,
                            preferences = p.preferences,
                            isLoading = false,
                            errorMessage = null,
                            updatedUser = syncedUser,
                        )
                    }
                }
                is ProfileResult.Failure -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.error.message)
                }
            }
        }
    }

    fun onNameChange(value: String) = _uiState.update {
        it.copy(nameInput = value, nameError = null, errorMessage = null, successMessage = null)
    }

    fun onSaveProfile() {
        val state = _uiState.value
        if (state.isSaving) return
        val trimmed = state.nameInput.trim()
        val nameError = when {
            trimmed.isEmpty() -> "Nama lengkap wajib diisi."
            trimmed.codePointCount(0, trimmed.length) > 100 -> "Nama lengkap maksimal 100 karakter."
            else -> null
        }
        if (nameError != null) {
            _uiState.update { it.copy(nameError = nameError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null, successMessage = null) }
            when (val res = repository.updateProfile(trimmed, state.preferences)) {
                is ProfileResult.Success -> {
                    val p = res.data
                    val syncedUser = AuthUser(id = p.id, name = p.name, email = p.email, role = p.role)
                    _uiState.update {
                        it.copy(
                            user = syncedUser,
                            nameInput = p.name,
                            email = p.email,
                            role = p.role,
                            preferences = p.preferences,
                            isSaving = false,
                            errorMessage = null,
                            successMessage = "Profil berhasil diperbarui.",
                            updatedUser = syncedUser,
                        )
                    }
                }
                is ProfileResult.Failure -> {
                    val err = res.error
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = err.message,
                            nameError = err.fields["name"],
                        )
                    }
                }
            }
        }
    }

    fun onSwitchPlan(targetRole: String) {
        val state = _uiState.value
        if (state.isSwitchingPlan || state.role == targetRole) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSwitchingPlan = true, errorMessage = null, successMessage = null) }
            when (val res = repository.switchPlan(targetRole)) {
                is ProfileResult.Success -> {
                    val updated = res.data
                    _uiState.update {
                        it.copy(
                            user = updated,
                            role = updated.role,
                            isSwitchingPlan = false,
                            successMessage = "Paket berhasil diubah menjadi ${updated.role}.",
                            updatedUser = updated,
                        )
                    }
                }
                is ProfileResult.Failure -> _uiState.update {
                    it.copy(isSwitchingPlan = false, errorMessage = res.error.message)
                }
            }
        }
    }

    fun onRequestLogout() = _uiState.update { it.copy(isLogoutDialogVisible = true) }
    fun onDismissLogout() {
        if (_uiState.value.isLoggingOut) return
        _uiState.update { it.copy(isLogoutDialogVisible = false) }
    }

    fun onConfirmLogout() {
        if (_uiState.value.isLoggingOut) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoggingOut = true) }
            repository.logout()
            _uiState.update { it.copy(isLoggingOut = false, isLogoutDialogVisible = false, loggedOut = true) }
        }
    }
}
