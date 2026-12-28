package com.savers.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.savers.app.data.repository.AuthFailure
import com.savers.app.data.repository.AuthRepository
import com.savers.app.data.repository.AuthResult
import com.savers.app.data.repository.AuthUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val authenticatedUser: AuthUser? = null,
)

class LoginViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, errorMessage = null) }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onSubmit() {
        val current = _uiState.value
        if (current.isLoading) return
        val emailError = AuthFormValidator.validateEmail(current.email)
        val passwordError = AuthFormValidator.validateLoginPassword(current.password)
        if (emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(emailError = emailError, passwordError = passwordError, errorMessage = null)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = authRepository.login(current.email.trim(), current.password)) {
                is AuthResult.Success -> _uiState.update {
                    it.copy(isLoading = false, password = "", authenticatedUser = result.user)
                }
                is AuthResult.Failure -> applyFailure(result.error)
            }
        }
    }

    private fun applyFailure(error: AuthFailure) {
        val mappedEmailError = error.fields["email"]
            ?: if (error.code == "ACCOUNT_NOT_FOUND") error.message else null
        val mappedPasswordError = error.fields["password"]
            ?: if (error.code == "INVALID_PASSWORD") error.message else null
        val bannerMessage = if (mappedEmailError != null || mappedPasswordError != null) {
            null
        } else {
            error.message
        }
        _uiState.update {
            it.copy(
                isLoading = false,
                emailError = mappedEmailError,
                passwordError = mappedPasswordError,
                errorMessage = bannerMessage,
            )
        }
    }
}
