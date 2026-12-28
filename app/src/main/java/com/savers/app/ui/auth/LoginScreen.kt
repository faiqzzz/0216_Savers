package com.savers.app.ui.auth

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.savers.app.ui.theme.SaversTheme
import com.savers.app.viewmodel.LoginUiState

/**
 * Layar Login (stateless) yang terpisah dari ViewModel dan logika validasi.
 */
@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onSubmit: () -> Unit,
    onNavigateToRegister: () -> Unit,
    sessionNotice: String? = null,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    AuthScreenContainer(
        title = "Masuk ke akun Anda",
        subtitle = "Pantau target tabungan dan arus kas bulanan dalam satu tempat.",
        footerPrompt = "Belum punya akun?",
        footerActionLabel = "Daftar",
        onFooterActionClick = onNavigateToRegister,
        isActionEnabled = !uiState.isLoading,
        heroHeight = 288.dp,
        modifier = modifier,
    ) {
        AuthTextField(
            value = uiState.email,
            onValueChange = onEmailChange,
            label = "Alamat Email",
            placeholder = "nama@email.com",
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
            isPasswordVisible = uiState.isPasswordVisible,
            onTogglePasswordVisibility = onTogglePasswordVisibility,
            errorMessage = uiState.passwordError,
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

        (uiState.errorMessage ?: sessionNotice)?.let { message ->
            AuthErrorBanner(message = message)
        }

        AuthPrimaryButton(
            text = "Masuk",
            isLoading = uiState.isLoading,
            onClick = {
                focusManager.clearFocus()
                onSubmit()
            },
        )
    }
}

@Preview(showBackground = true, name = "Login Light")
@Composable
private fun LoginScreenPreviewLight() {
    SaversTheme(darkTheme = false) {
        LoginScreen(
            uiState = LoginUiState(email = "ridho@example.com"),
            onEmailChange = {},
            onPasswordChange = {},
            onTogglePasswordVisibility = {},
            onSubmit = {},
            onNavigateToRegister = {},
        )
    }
}

@Preview(showBackground = true, name = "Login Dark")
@Composable
private fun LoginScreenPreviewDark() {
    SaversTheme(darkTheme = true) {
        LoginScreen(
            uiState = LoginUiState(
                email = "email-tidak-valid",
                emailError = "Format email tidak valid.",
            ),
            onEmailChange = {},
            onPasswordChange = {},
            onTogglePasswordVisibility = {},
            onSubmit = {},
            onNavigateToRegister = {},
        )
    }
}
