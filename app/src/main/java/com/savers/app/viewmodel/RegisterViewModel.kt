package com.savers.app.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

/**
 * ViewModel fondasi UI layar Register dengan StateFlow.
 * Belum terhubung ke endpoint backend maupun penyimpanan sesi/token.
 */
class RegisterViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.update { current ->
            current.copy(
                name = value,
                nameError = null,
                errorMessage = null,
            )
        }
    }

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
                confirmPasswordError = null,
                errorMessage = null,
            )
        }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { current ->
            current.copy(
                confirmPassword = value,
                confirmPasswordError = null,
                errorMessage = null,
            )
        }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { current ->
            current.copy(isPasswordVisible = !current.isPasswordVisible)
        }
    }

    fun onToggleConfirmPasswordVisibility() {
        _uiState.update { current ->
            current.copy(isConfirmPasswordVisible = !current.isConfirmPasswordVisible)
        }
    }

    fun onSubmit() {
        val current = _uiState.value
        val nameError = AuthFormValidator.validateName(current.name)
        val emailError = AuthFormValidator.validateEmail(current.email)
        val passwordError = AuthFormValidator.validateRegistrationPassword(current.password)
        val confirmPasswordError = AuthFormValidator.validateConfirmPassword(
            password = current.password,
            confirmPassword = current.confirmPassword,
        )

        if (
            nameError != null ||
            emailError != null ||
            passwordError != null ||
            confirmPasswordError != null
        ) {
            _uiState.update {
                it.copy(
                    nameError = nameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmPasswordError,
                    errorMessage = null,
                )
            }
            return
        }

        // Tahap fondasi UI: tidak memanggil API, tidak membuat akun palsu atau token dummy.
        _uiState.update {
            it.copy(
                nameError = null,
                emailError = null,
                passwordError = null,
                confirmPasswordError = null,
                isLoading = false,
                errorMessage = "Form valid. Pendaftaran akun belum terhubung ke backend Savers.",
            )
        }
    }
}
