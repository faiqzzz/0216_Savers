package com.savers.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.savers.app.data.repository.AuthUser
import com.savers.app.di.AppContainer
import com.savers.app.ui.auth.DashboardScreen
import com.savers.app.ui.auth.LoginScreen
import com.savers.app.ui.auth.RegisterScreen
import com.savers.app.ui.auth.SessionRestoreScreen
import com.savers.app.ui.budgets.BudgetsScreen
import com.savers.app.ui.categories.CategoriesScreen
import com.savers.app.ui.components.SaversNavTab
import com.savers.app.ui.initial.InitialFoundationScreen
import com.savers.app.ui.profile.ProfileScreen
import com.savers.app.ui.recurring.RecurringPlansScreen
import com.savers.app.ui.reports.ReportsScreen
import com.savers.app.ui.targets.TargetsScreen
import com.savers.app.ui.transactions.TransactionsScreen
import com.savers.app.viewmodel.AppFoundationViewModel
import com.savers.app.viewmodel.BudgetsViewModel
import com.savers.app.viewmodel.CategoriesViewModel
import com.savers.app.viewmodel.DashboardViewModel
import com.savers.app.viewmodel.LoginViewModel
import com.savers.app.viewmodel.ProfileViewModel
import com.savers.app.viewmodel.RecurringPlansViewModel
import com.savers.app.viewmodel.RegisterViewModel
import com.savers.app.viewmodel.ReportsViewModel
import com.savers.app.viewmodel.SessionRestoreViewModel
import com.savers.app.viewmodel.TargetsViewModel
import com.savers.app.viewmodel.TransactionsViewModel

@Composable
fun SaversNavHost(appContainer: AppContainer) {
    val navController = rememberNavController()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route
    val authenticatedUser by appContainer.sessionManager.currentUser.collectAsStateWithLifecycle()
    val sessionNotice by appContainer.sessionManager.sessionNotice.collectAsStateWithLifecycle()
    var hasVisitedDashboard by remember { mutableStateOf(false) }

    val navigateToMainTab: (SaversNavTab) -> Unit = { tab ->
        val route = when (tab) {
            SaversNavTab.DASHBOARD -> AppRoute.DASHBOARD
            SaversNavTab.TARGETS -> AppRoute.TARGETS
            SaversNavTab.TRANSACTIONS -> AppRoute.TRANSACTIONS
            SaversNavTab.PROFILE -> AppRoute.PROFILE
        }
        if (route == AppRoute.DASHBOARD) {
            if (!navController.popBackStack(route = AppRoute.DASHBOARD, inclusive = false)) {
                navController.navigate(AppRoute.DASHBOARD) { launchSingleTop = true }
            }
        } else {
            navController.navigate(route) {
                popUpTo(AppRoute.DASHBOARD) { saveState = false }
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(authenticatedUser, currentRoute) {
        val publicRoutes = setOf(AppRoute.SESSION_RESTORE, AppRoute.LOGIN, AppRoute.REGISTER, AppRoute.INITIAL)
        if (authenticatedUser == null && currentRoute != null && currentRoute !in publicRoutes) {
            hasVisitedDashboard = false
            navController.navigate(AppRoute.LOGIN) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(navController = navController, startDestination = AppRoute.SESSION_RESTORE) {
        composable(route = AppRoute.SESSION_RESTORE) {
            val vm: SessionRestoreViewModel = viewModel(factory = appContainer.sessionRestoreViewModelFactory)
            val state by vm.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(state.restoredUser) {
                if (state.restoredUser != null) {
                    hasVisitedDashboard = false
                    navController.navigate(AppRoute.DASHBOARD) {
                        popUpTo(AppRoute.SESSION_RESTORE) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
            LaunchedEffect(state.shouldGoToLogin) {
                if (state.shouldGoToLogin) {
                    navController.navigate(AppRoute.LOGIN) {
                        popUpTo(AppRoute.SESSION_RESTORE) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
            SessionRestoreScreen(
                state = state,
                onRetry = vm::restore,
                onGoToLogin = vm::onContinueToLogin,
            )
        }

        composable(route = AppRoute.LOGIN) {
            val vm: LoginViewModel = viewModel(factory = appContainer.loginViewModelFactory)
            val state by vm.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(state.authenticatedUser) {
                state.authenticatedUser?.let { user ->
                    hasVisitedDashboard = false
                    appContainer.sessionManager.setAuthenticatedUser(user)
                    navController.navigate(AppRoute.DASHBOARD) {
                        popUpTo(AppRoute.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
            LoginScreen(
                uiState = state,
                onEmailChange = {
                    appContainer.sessionManager.consumeNotice()
                    vm.onEmailChange(it)
                },
                onPasswordChange = {
                    appContainer.sessionManager.consumeNotice()
                    vm.onPasswordChange(it)
                },
                onTogglePasswordVisibility = vm::onTogglePasswordVisibility,
                onSubmit = vm::onSubmit,
                onNavigateToRegister = {
                    appContainer.sessionManager.consumeNotice()
                    navController.navigate(AppRoute.REGISTER) { launchSingleTop = true }
                },
                sessionNotice = sessionNotice,
            )
        }

        composable(route = AppRoute.REGISTER) {
            val vm: RegisterViewModel = viewModel(factory = appContainer.registerViewModelFactory)
            val state by vm.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(state.authenticatedUser) {
                state.authenticatedUser?.let { user ->
                    hasVisitedDashboard = false
                    appContainer.sessionManager.setAuthenticatedUser(user)
                    navController.navigate(AppRoute.DASHBOARD) {
                        popUpTo(AppRoute.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
            RegisterScreen(
                uiState = state,
                onNameChange = vm::onNameChange,
                onEmailChange = vm::onEmailChange,
                onPasswordChange = vm::onPasswordChange,
                onConfirmPasswordChange = vm::onConfirmPasswordChange,
                onTogglePasswordVisibility = vm::onTogglePasswordVisibility,
                onToggleConfirmPasswordVisibility = vm::onToggleConfirmPasswordVisibility,
                onSubmit = vm::onSubmit,
                onNavigateToLogin = {
                    if (!navController.popBackStack(route = AppRoute.LOGIN, inclusive = false)) navController.navigate(AppRoute.LOGIN) { launchSingleTop = true }
                },
            )
        }

        composable(route = AppRoute.DASHBOARD) {
            val user = authenticatedUser
            if (user != null) {
                val vm: DashboardViewModel = viewModel(factory = appContainer.dashboardViewModelFactory(user))
                val state by vm.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(user) {
                    vm.syncUser(user)
                }
                LaunchedEffect(currentRoute) {
                    if (currentRoute == AppRoute.DASHBOARD) {
                        if (hasVisitedDashboard) {
                            vm.refresh()
                        } else {
                            hasVisitedDashboard = true
                        }
                    }
                }
                LaunchedEffect(state.requiresLogin) {
                    if (state.requiresLogin) {
                        appContainer.secureTokenStorage.clearTokens()
                        appContainer.dashboardCacheStorage.clear()
                        appContainer.reminderScheduler.cancelAll()
                        appContainer.sessionManager.clearSession("Sesi berakhir. Silakan masuk kembali.")
                    }
                }
                DashboardScreen(
                    state = state,
                    onRetry = vm::refresh,
                    onOpenTargets = {
                        navController.navigate(AppRoute.TARGETS) { launchSingleTop = true }
                    },
                    onOpenTransactions = {
                        navController.navigate(AppRoute.TRANSACTIONS) { launchSingleTop = true }
                    },
                    onOpenCategories = {
                        navController.navigate(AppRoute.CATEGORIES) { launchSingleTop = true }
                    },
                    onOpenProfile = {
                        navController.navigate(AppRoute.PROFILE) { launchSingleTop = true }
                    },
                    onOpenRecurringPlans = {
                        navController.navigate(AppRoute.RECURRING_PLANS) { launchSingleTop = true }
                    },
                    onOpenBudgets = {
                        navController.navigate(AppRoute.BUDGETS) { launchSingleTop = true }
                    },
                    onOpenReports = {
                        navController.navigate(AppRoute.REPORTS) { launchSingleTop = true }
                    },
                )
            }
        }

        composable(route = AppRoute.TARGETS) {
            val user = authenticatedUser
            if (user != null) {
                val vm: TargetsViewModel = viewModel(factory = appContainer.targetsViewModelFactory(user))
                val state by vm.uiState.collectAsStateWithLifecycle()
                TargetsScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onQueryChange = vm::onQueryChange,
                    onStatusFilterChange = vm::onStatusFilterChange,
                    onRefresh = vm::refresh,
                    onOpenCreate = vm::onOpenCreate,
                    onOpenEdit = vm::onOpenEdit,
                    onRequestDelete = vm::onRequestDelete,
                    onDismissDelete = vm::onDismissDelete,
                    onConfirmDelete = vm::onConfirmDelete,
                    onCloseCreate = vm::onCloseCreate,
                    onTitleChange = vm::onTitleChange,
                    onCategoryChange = vm::onCategoryChange,
                    onAmountChange = vm::onAmountChange,
                    onDeadlineSelected = vm::onDeadlineSelected,
                    onStatusChange = vm::onStatusChange,
                    onSelectPresetKey = vm::onSelectPresetKey,
                    onManualCustomKeyChange = vm::onManualCustomKeyChange,
                    onCustomValueChange = vm::onCustomValueChange,
                    onAddCustomField = vm::onAddCustomField,
                    onRemoveCustomField = vm::onRemoveCustomField,
                    onSaveTarget = vm::onSaveTarget,
                    onNavigateTab = navigateToMainTab,
                )
            }
        }

        composable(route = AppRoute.TRANSACTIONS) {
            val user = authenticatedUser
            if (user != null) {
                val vm: TransactionsViewModel = viewModel(factory = appContainer.transactionsViewModelFactory(user))
                val state by vm.uiState.collectAsStateWithLifecycle()
                TransactionsScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onQueryChange = vm::onQueryChange,
                    onTypeFilterChange = vm::onTypeFilterChange,
                    onRefresh = vm::refresh,
                    onOpenCreate = vm::onOpenCreate,
                    onOpenEdit = vm::onOpenEdit,
                    onCloseForm = vm::onCloseForm,
                    onTypeChange = vm::onTypeChange,
                    onTargetChange = vm::onTargetChange,
                    onCategoryChange = vm::onCategoryChange,
                    onAmountChange = vm::onAmountChange,
                    onNoteChange = vm::onNoteChange,
                    onSaveTransaction = vm::onSaveTransaction,
                    onRequestDelete = vm::onRequestDelete,
                    onDismissDelete = vm::onDismissDelete,
                    onConfirmDelete = vm::onConfirmDelete,
                    onNavigateTab = navigateToMainTab,
                )
            }
        }

        composable(route = AppRoute.CATEGORIES) {
            val user = authenticatedUser
            if (user != null) {
                val vm: CategoriesViewModel = viewModel(factory = appContainer.categoriesViewModelFactory(user))
                val state by vm.uiState.collectAsStateWithLifecycle()
                CategoriesScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onQueryChange = vm::onQueryChange,
                    onTypeFilterChange = vm::onTypeFilterChange,
                    onRefresh = vm::refresh,
                    onOpenCreate = vm::onOpenCreate,
                    onOpenEdit = vm::onOpenEdit,
                    onCloseForm = vm::onCloseForm,
                    onNameChange = vm::onNameChange,
                    onTypeChange = vm::onTypeChange,
                    onColorChange = vm::onColorChange,
                    onSaveCategory = vm::onSaveCategory,
                    onRequestDelete = vm::onRequestDelete,
                    onDismissDelete = vm::onDismissDelete,
                    onConfirmDelete = vm::onConfirmDelete,
                )
            }
        }

        composable(route = AppRoute.PROFILE) {
            val user = authenticatedUser
            if (user != null) {
                val vm: ProfileViewModel = viewModel(factory = appContainer.profileViewModelFactory(user))
                val state by vm.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(state.updatedUser) {
                    state.updatedUser?.let { updated -> appContainer.sessionManager.setAuthenticatedUser(updated) }
                }
                LaunchedEffect(state.loggedOut) {
                    if (state.loggedOut) {
                        hasVisitedDashboard = false
                        appContainer.sessionManager.clearSession(null)
                        navController.navigate(AppRoute.LOGIN) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
                ProfileScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onRefresh = vm::refresh,
                    onNameChange = vm::onNameChange,
                    onSaveProfile = vm::onSaveProfile,
                    onSwitchPlan = vm::onSwitchPlan,
                    onRequestLogout = vm::onRequestLogout,
                    onDismissLogout = vm::onDismissLogout,
                    onConfirmLogout = vm::onConfirmLogout,
                    onNavigateTab = navigateToMainTab,
                )
            }
        }

        composable(route = AppRoute.RECURRING_PLANS) {
            val user = authenticatedUser
            if (user != null) {
                val vm: RecurringPlansViewModel = viewModel(factory = appContainer.recurringPlansViewModelFactory(user))
                val state by vm.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(user) {
                    vm.syncUser(user)
                }
                LaunchedEffect(currentRoute) {
                    if (currentRoute == AppRoute.DASHBOARD) {
                        if (hasVisitedDashboard) {
                            vm.refresh()
                        } else {
                            hasVisitedDashboard = true
                        }
                    }
                }
                RecurringPlansScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onOpenProfile = {
                        navController.navigate(AppRoute.PROFILE) { launchSingleTop = true }
                    },
                    onQueryChange = vm::onQueryChange,
                    onFrequencyFilterChange = vm::onFrequencyFilterChange,
                    onRefresh = vm::refresh,
                    onOpenCreate = vm::onOpenCreate,
                    onOpenEdit = vm::onOpenEdit,
                    onCloseForm = vm::onCloseForm,
                    onTargetChange = vm::onTargetChange,
                    onTitleChange = vm::onTitleChange,
                    onAmountChange = vm::onAmountChange,
                    onFrequencyChange = vm::onFrequencyChange,
                    onDateSelected = vm::onDateSelected,
                    onRemindTimeChange = vm::onRemindTimeChange,
                    onActiveChange = vm::onActiveChange,
                    onSavePlan = vm::onSavePlan,
                    onRequestConfirmDeposit = vm::onRequestConfirmDeposit,
                    onDismissConfirmDeposit = vm::onDismissConfirmDeposit,
                    onConfirmDeposit = vm::onConfirmDeposit,
                    onRequestDelete = vm::onRequestDelete,
                    onDismissDelete = vm::onDismissDelete,
                    onConfirmDelete = vm::onConfirmDelete,
                )
            }
        }

        composable(route = AppRoute.BUDGETS) {
            val user = authenticatedUser
            if (user != null) {
                val vm: BudgetsViewModel = viewModel(factory = appContainer.budgetsViewModelFactory(user))
                val state by vm.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(user) {
                    vm.syncUser(user)
                }
                BudgetsScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onOpenProfile = {
                        navController.navigate(AppRoute.PROFILE) { launchSingleTop = true }
                    },
                    onQueryChange = vm::onQueryChange,
                    onTogglePeriodFilter = vm::onTogglePeriodFilter,
                    onShiftFilterMonth = vm::onShiftFilterMonth,
                    onRefresh = vm::refresh,
                    onOpenCreate = vm::onOpenCreate,
                    onOpenEdit = vm::onOpenEdit,
                    onCloseForm = vm::onCloseForm,
                    onCategoryChange = vm::onCategoryChange,
                    onFormMonthChange = vm::onFormMonthChange,
                    onFormYearChange = vm::onFormYearChange,
                    onLimitAmountChange = vm::onLimitAmountChange,
                    onWarningPercentChange = vm::onWarningPercentChange,
                    onCriticalPercentChange = vm::onCriticalPercentChange,
                    onSaveBudget = vm::onSaveBudget,
                    onRequestDelete = vm::onRequestDelete,
                    onDismissDelete = vm::onDismissDelete,
                    onConfirmDelete = vm::onConfirmDelete,
                )
            }
        }

        composable(route = AppRoute.REPORTS) {
            val user = authenticatedUser
            if (user != null) {
                val vm: ReportsViewModel = viewModel(factory = appContainer.reportsViewModelFactory(user))
                val state by vm.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(user) {
                    vm.syncUser(user)
                }
                ReportsScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onOpenProfile = {
                        navController.navigate(AppRoute.PROFILE) { launchSingleTop = true }
                    },
                    onFromDateSelected = vm::onFromDateSelected,
                    onToDateSelected = vm::onToDateSelected,
                    onFormatSelected = vm::onFormatSelected,
                    onExportReport = vm::onExportReport,
                    onCancelExport = vm::onCancelExport,
                    onRefreshArchives = vm::loadArchives,
                    onOpenArchive = vm::onOpenArchive,
                    onClosePreview = vm::onClosePreview,
                    onRequestDelete = vm::onRequestDelete,
                    onDismissDelete = vm::onDismissDelete,
                    onConfirmDelete = vm::onConfirmDelete,
                )
            }
        }

        composable(route = AppRoute.INITIAL) {
            val vm: AppFoundationViewModel = viewModel(factory = appContainer.appFoundationViewModelFactory)
            val state by vm.uiState.collectAsStateWithLifecycle()
            InitialFoundationScreen(state)
        }
    }
}
