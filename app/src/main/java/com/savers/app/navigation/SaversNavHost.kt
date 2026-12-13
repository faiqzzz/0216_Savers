package com.savers.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.savers.app.di.AppContainer
import com.savers.app.ui.auth.LoginScreen
import com.savers.app.ui.auth.RegisterScreen
import com.savers.app.ui.initial.InitialFoundationScreen
import com.savers.app.viewmodel.AppFoundationViewModel
import com.savers.app.viewmodel.LoginViewModel
import com.savers.app.viewmodel.RegisterViewModel

@Composable
fun SaversNavHost(
    appContainer: AppContainer,
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoute.LOGIN,
    ) {
        composable(route = AppRoute.LOGIN) {
            val loginViewModel: LoginViewModel = viewModel(
                factory = appContainer.loginViewModelFactory,
            )
            val uiState by loginViewModel.uiState.collectAsStateWithLifecycle()

            LoginScreen(
                uiState = uiState,
                onEmailChange = loginViewModel::onEmailChange,
                onPasswordChange = loginViewModel::onPasswordChange,
                onTogglePasswordVisibility = loginViewModel::onTogglePasswordVisibility,
                onSubmit = loginViewModel::onSubmit,
                onNavigateToRegister = {
                    navController.navigate(AppRoute.REGISTER) {
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(route = AppRoute.REGISTER) {
            val registerViewModel: RegisterViewModel = viewModel(
                factory = appContainer.registerViewModelFactory,
            )
            val uiState by registerViewModel.uiState.collectAsStateWithLifecycle()

            RegisterScreen(
                uiState = uiState,
                onNameChange = registerViewModel::onNameChange,
                onEmailChange = registerViewModel::onEmailChange,
                onPasswordChange = registerViewModel::onPasswordChange,
                onConfirmPasswordChange = registerViewModel::onConfirmPasswordChange,
                onTogglePasswordVisibility = registerViewModel::onTogglePasswordVisibility,
                onToggleConfirmPasswordVisibility = registerViewModel::onToggleConfirmPasswordVisibility,
                onSubmit = registerViewModel::onSubmit,
                onNavigateToLogin = {
                    if (!navController.popBackStack(route = AppRoute.LOGIN, inclusive = false)) {
                        navController.navigate(AppRoute.LOGIN) {
                            launchSingleTop = true
                        }
                    }
                },
            )
        }

        composable(route = AppRoute.INITIAL) {
            val foundationViewModel: AppFoundationViewModel = viewModel(
                factory = appContainer.appFoundationViewModelFactory,
            )
            val uiState by foundationViewModel.uiState.collectAsStateWithLifecycle()
            InitialFoundationScreen(uiState = uiState)
        }
    }
}
