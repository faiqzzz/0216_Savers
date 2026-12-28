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
    val authenticatedUser: AuthUser? = null,
)

class RegisterViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, nameError = null, errorMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(password = value, passwordError = null, confirmPasswordError = null, errorMessage = null)
        }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, confirmPasswordError = null, errorMessage = null) }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onToggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun onSubmit() {
        val current = _uiState.value
        if (current.isLoading) return
        val nameError = AuthFormValidator.validateName(current.name)
        val emailError = AuthFormValidator.validateEmail(current.email)
        val passwordError = AuthFormValidator.validateRegistrationPassword(current.password)
        val confirmPasswordError = AuthFormValidator.validateConfirmPassword(
            password = current.password,
            confirmPassword = current.confirmPassword,
        )
        if (nameError != null || emailError != null || passwordError != null || confirmPasswordError != null) {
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

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val result = authRepository.register(
                    current.name.trim(), current.email.trim(), current.password, current.confirmPassword,
                )
            ) {
                is AuthResult.Success -> _uiState.update {
                    it.copy(password = "", confirmPassword = "", isLoading = false, authenticatedUser = result.user)
                }
                is AuthResult.Failure -> applyFailure(result.error)
            }
        }
    }

    private fun applyFailure(error: AuthFailure) {
        val mappedEmailError = error.fields["email"]
            ?: if (error.code == "EMAIL_ALREADY_EXISTS") error.message else null
        val hasFieldError = error.fields.isNotEmpty() || mappedEmailError != null
        _uiState.update {
            it.copy(
                isLoading = false,
                nameError = error.fields["name"],
                emailError = mappedEmailError,
                passwordError = error.fields["password"],
                confirmPasswordError = error.fields["confirm_password"],
                errorMessage = if (hasFieldError) null else error.message,
            )
        }
    }
}
