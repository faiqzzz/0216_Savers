package com.savers.app.ui.auth

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.savers.app.ui.theme.SaversTheme
import com.savers.app.viewmodel.RegisterUiState

/**
 * Layar Register (stateless) yang terpisah dari ViewModel dan logika validasi.
 */
@Composable
fun RegisterScreen(
    uiState: RegisterUiState,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onToggleConfirmPasswordVisibility: () -> Unit,
    onSubmit: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    AuthScreenContainer(
        title = "Buat akun baru",
        subtitle = "Mulai rencanakan target tabungan dan catat keuangan Anda.",
        footerPrompt = "Sudah punya akun?",
        footerActionLabel = "Masuk",
        onFooterActionClick = onNavigateToLogin,
        isActionEnabled = !uiState.isLoading,
        heroHeight = 176.dp,
        modifier = modifier,
    ) {
        AuthTextField(
            value = uiState.name,
            onValueChange = onNameChange,
            label = "Nama Lengkap",
            errorMessage = uiState.nameError,
            enabled = !uiState.isLoading,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) },
            ),
        )

        AuthTextField(
            value = uiState.email,
            onValueChange = onEmailChange,
            label = "Email",
            errorMessage = uiState.emailError,
            enabled = !uiState.isLoading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) },
            ),
        )

        AuthPasswordField(
            value = uiState.password,
            onValueChange = onPasswordChange,
            label = "Kata Sandi",
            helperText = "Minimal 8 karakter, maksimal 72 byte UTF-8.",
            isPasswordVisible = uiState.isPasswordVisible,
            onTogglePasswordVisibility = onTogglePasswordVisibility,
            errorMessage = uiState.passwordError,
            enabled = !uiState.isLoading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) },
            ),
        )

        AuthPasswordField(
            value = uiState.confirmPassword,
            onValueChange = onConfirmPasswordChange,
            label = "Konfirmasi Kata Sandi",
            isPasswordVisible = uiState.isConfirmPasswordVisible,
            onTogglePasswordVisibility = onToggleConfirmPasswordVisibility,
            errorMessage = uiState.confirmPasswordError,
            enabled = !uiState.isLoading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    onSubmit()
                },
            ),
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
        ) {
            Text(
                text = "Akun baru dimulai dengan paket STANDARD.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            )
        }

        uiState.errorMessage?.let { message ->
            AuthErrorBanner(message = message)
        }

        AuthPrimaryButton(
            text = "Buat Akun",
            isLoading = uiState.isLoading,
            onClick = {
                focusManager.clearFocus()
                onSubmit()
            },
        )
    }
}

@Preview(showBackground = true, name = "Register Light")
@Composable
private fun RegisterScreenPreviewLight() {
    SaversTheme(darkTheme = false) {
        RegisterScreen(
            uiState = RegisterUiState(
                name = "Ridho Faiq Ahmad",
                email = "ridho@example.com",
            ),
            onNameChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onTogglePasswordVisibility = {},
            onToggleConfirmPasswordVisibility = {},
            onSubmit = {},
            onNavigateToLogin = {},
        )
    }
}

@Preview(showBackground = true, name = "Register Dark")
@Composable
private fun RegisterScreenPreviewDark() {
    SaversTheme(darkTheme = true) {
        RegisterScreen(
            uiState = RegisterUiState(
                confirmPasswordError = "Konfirmasi kata sandi tidak cocok.",
            ),
            onNameChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onTogglePasswordVisibility = {},
            onToggleConfirmPasswordVisibility = {},
            onSubmit = {},
            onNavigateToLogin = {},
        )
    }
}
