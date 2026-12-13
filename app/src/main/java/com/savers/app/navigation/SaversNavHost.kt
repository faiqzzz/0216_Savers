package com.savers.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.savers.app.di.AppContainer
import com.savers.app.ui.initial.InitialFoundationScreen
import com.savers.app.viewmodel.AppFoundationViewModel

@Composable
fun SaversNavHost(
    appContainer: AppContainer,
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoute.INITIAL,
    ) {
        composable(route = AppRoute.INITIAL) {
            val foundationViewModel: AppFoundationViewModel = viewModel(
                factory = appContainer.appFoundationViewModelFactory,
            )
            val uiState by foundationViewModel.uiState.collectAsStateWithLifecycle()
            InitialFoundationScreen(uiState = uiState)
        }
    }
}
