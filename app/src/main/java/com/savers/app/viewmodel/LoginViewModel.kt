package com.savers.app.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

/**
 * ViewModel fondasi UI layar Login dengan StateFlow.
 * Belum terhubung ke endpoint backend maupun penyimpanan sesi/token.
 */
class LoginViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { current ->
            current.copy(
                email = value,
                emailError = null,
                errorMessage = null,
            )
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { current ->
            current.copy(
                password = value,
                passwordError = null,
                errorMessage = null,
            )
        }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { current ->
            current.copy(isPasswordVisible = !current.isPasswordVisible)
        }
    }

    fun onSubmit() {
        val current = _uiState.value
        val emailError = AuthFormValidator.validateEmail(current.email)
        val passwordError = AuthFormValidator.validateLoginPassword(current.password)

        if (emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    emailError = emailError,
                    passwordError = passwordError,
                    errorMessage = null,
                )
            }
            return
        }

        // Tahap fondasi UI: tidak memanggil API, tidak membuat login palsu atau token dummy.
        _uiState.update {
            it.copy(
                emailError = null,
                passwordError = null,
                isLoading = false,
                errorMessage = "Form valid. Autentikasi belum terhubung ke backend Savers.",
            )
        }
    }
}
