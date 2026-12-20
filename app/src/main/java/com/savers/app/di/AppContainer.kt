package com.savers.app.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.savers.app.BuildConfig
import com.savers.app.data.local.AndroidKeystoreCrypto
import com.savers.app.data.local.DashboardCacheStorage
import com.savers.app.data.local.DataStorePendingRevocationStorage
import com.savers.app.data.local.DataStoreSecureTokenStorage
import com.savers.app.data.local.FileDashboardCacheStorage
import com.savers.app.data.local.LocalReportStorage
import com.savers.app.data.local.OkHttpLogoutRevocationExecutor
import com.savers.app.data.local.PendingRevocationProcessor
import com.savers.app.data.local.PendingRevocationScheduler
import com.savers.app.data.local.PendingRevocationStorage
import com.savers.app.data.local.ReminderScheduler
import com.savers.app.data.local.SecureTokenStorage
import com.savers.app.data.local.WorkManagerPendingRevocationScheduler
import com.savers.app.data.local.WorkManagerRecurringReminderScheduler
import com.savers.app.data.local.saversDataStore
import com.savers.app.data.remote.ApiClientFactory
import com.savers.app.data.remote.AuthApi
import com.savers.app.data.remote.BudgetApi
import com.savers.app.data.remote.CategoryApi
import com.savers.app.data.remote.DashboardApi
import com.savers.app.data.remote.OkHttpRefreshAuthExecutor
import com.savers.app.data.remote.ProfileApi
import com.savers.app.data.remote.RecurringPlanApi
import com.savers.app.data.remote.ReportApi
import com.savers.app.data.remote.TargetApi
import com.savers.app.data.remote.TokenRefreshAuthenticator
import com.savers.app.data.remote.TokenRefreshCoordinator
import com.savers.app.data.remote.TransactionApi
import com.savers.app.data.repository.AuthRepository
import com.savers.app.data.repository.AuthUser
import com.savers.app.data.repository.BudgetRepository
import com.savers.app.data.repository.CategoryRepository
import com.savers.app.data.repository.DashboardRepository
import com.savers.app.data.repository.ProfileRepository
import com.savers.app.data.repository.RecurringPlanRepository
import com.savers.app.data.repository.ReportRepository
import com.savers.app.data.repository.SessionManager
import com.savers.app.data.repository.TargetRepository
import com.savers.app.data.repository.TransactionRepository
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
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import retrofit2.Retrofit

interface AppContainer {
    val json: Json
    val okHttpClient: OkHttpClient
    val retrofit: Retrofit
    val preferencesDataStore: DataStore<Preferences>
    val secureTokenStorage: SecureTokenStorage
    val dashboardCacheStorage: DashboardCacheStorage
    val pendingRevocationStorage: PendingRevocationStorage
    val pendingRevocationScheduler: PendingRevocationScheduler
    val pendingRevocationProcessor: PendingRevocationProcessor
    val sessionManager: SessionManager
    val tokenRefreshCoordinator: TokenRefreshCoordinator
    val reminderScheduler: ReminderScheduler
    val authRepository: AuthRepository
    val dashboardRepository: DashboardRepository
    val profileRepository: ProfileRepository
    val categoryRepository: CategoryRepository
    val targetRepository: TargetRepository
    val transactionRepository: TransactionRepository
    val recurringPlanRepository: RecurringPlanRepository
    val budgetRepository: BudgetRepository
    val reportRepository: ReportRepository
    val appFoundationViewModelFactory: ViewModelProvider.Factory
    val sessionRestoreViewModelFactory: ViewModelProvider.Factory
    val loginViewModelFactory: ViewModelProvider.Factory
    val registerViewModelFactory: ViewModelProvider.Factory
    fun dashboardViewModelFactory(user: AuthUser): ViewModelProvider.Factory
    fun profileViewModelFactory(user: AuthUser): ViewModelProvider.Factory
    fun categoriesViewModelFactory(user: AuthUser): ViewModelProvider.Factory
    fun targetsViewModelFactory(user: AuthUser): ViewModelProvider.Factory
    fun transactionsViewModelFactory(user: AuthUser): ViewModelProvider.Factory
    fun recurringPlansViewModelFactory(user: AuthUser): ViewModelProvider.Factory
    fun budgetsViewModelFactory(user: AuthUser): ViewModelProvider.Factory
    fun reportsViewModelFactory(user: AuthUser): ViewModelProvider.Factory
}

class DefaultAppContainer(private val appContext: Context) : AppContainer {
    override val json: Json by lazy { ApiClientFactory.createJson() }
    override val sessionManager: SessionManager by lazy { SessionManager() }
    private val refreshOkHttpClient: OkHttpClient by lazy { ApiClientFactory.createPlainOkHttpClient() }
    override val tokenRefreshCoordinator: TokenRefreshCoordinator by lazy {
        TokenRefreshCoordinator(
            tokenStorage = secureTokenStorage,
            refreshExecutor = OkHttpRefreshAuthExecutor(BuildConfig.API_BASE_URL, refreshOkHttpClient, json),
            sessionManager = sessionManager,
            reminderScheduler = reminderScheduler,
            dashboardCacheStorage = dashboardCacheStorage,
        )
    }
    override val okHttpClient: OkHttpClient by lazy {
        ApiClientFactory.createOkHttpClient(
            tokenStorage = secureTokenStorage,
            authenticator = TokenRefreshAuthenticator(tokenRefreshCoordinator),
        )
    }
    override val retrofit: Retrofit by lazy { ApiClientFactory.createRetrofit(BuildConfig.API_BASE_URL, okHttpClient, json) }
    override val preferencesDataStore: DataStore<Preferences> get() = appContext.saversDataStore
    override val secureTokenStorage: SecureTokenStorage by lazy { DataStoreSecureTokenStorage(preferencesDataStore, AndroidKeystoreCrypto()) }
    override val dashboardCacheStorage: DashboardCacheStorage by lazy {
        FileDashboardCacheStorage(
            context = appContext,
            crypto = AndroidKeystoreCrypto(keyAlias = "savers_dashboard_cache_aes_gcm_key"),
            json = json,
        )
    }
    override val pendingRevocationStorage: PendingRevocationStorage by lazy {
        DataStorePendingRevocationStorage(
            dataStore = preferencesDataStore,
            crypto = AndroidKeystoreCrypto(keyAlias = "savers_pending_revocations_aes_gcm_key"),
            json = json,
        )
    }
    override val pendingRevocationScheduler: PendingRevocationScheduler by lazy {
        WorkManagerPendingRevocationScheduler(appContext)
    }
    override val pendingRevocationProcessor: PendingRevocationProcessor by lazy {
        PendingRevocationProcessor(
            storage = pendingRevocationStorage,
            executor = OkHttpLogoutRevocationExecutor(BuildConfig.API_BASE_URL, refreshOkHttpClient, json),
        )
    }
    override val reminderScheduler: ReminderScheduler by lazy { WorkManagerRecurringReminderScheduler(appContext) }
    override val authRepository: AuthRepository by lazy {
        AuthRepository(
            api = retrofit.create(AuthApi::class.java),
            tokenStorage = secureTokenStorage,
            json = json,
            profileApi = retrofit.create(ProfileApi::class.java),
            dashboardCacheStorage = dashboardCacheStorage,
        )
    }
    override val dashboardRepository: DashboardRepository by lazy {
        DashboardRepository(retrofit.create(DashboardApi::class.java), json, dashboardCacheStorage)
    }
    override val profileRepository: ProfileRepository by lazy {
        ProfileRepository(
            api = retrofit.create(ProfileApi::class.java),
            tokenStorage = secureTokenStorage,
            reminderScheduler = reminderScheduler,
            json = json,
            dashboardCacheStorage = dashboardCacheStorage,
            pendingRevocationStorage = pendingRevocationStorage,
            pendingRevocationScheduler = pendingRevocationScheduler,
        )
    }
    override val categoryRepository: CategoryRepository by lazy { CategoryRepository(retrofit.create(CategoryApi::class.java), json) }
    override val targetRepository: TargetRepository by lazy { TargetRepository(retrofit.create(TargetApi::class.java), json) }
    override val transactionRepository: TransactionRepository by lazy { TransactionRepository(retrofit.create(TransactionApi::class.java), json) }
    override val recurringPlanRepository: RecurringPlanRepository by lazy { RecurringPlanRepository(retrofit.create(RecurringPlanApi::class.java), json) }
    override val budgetRepository: BudgetRepository by lazy { BudgetRepository(retrofit.create(BudgetApi::class.java), json) }
    override val reportRepository: ReportRepository by lazy { ReportRepository(retrofit.create(ReportApi::class.java), LocalReportStorage(appContext), json) }

    override val appFoundationViewModelFactory: ViewModelProvider.Factory by lazy { factory { AppFoundationViewModel(BuildConfig.API_BASE_URL) } }
    override val sessionRestoreViewModelFactory: ViewModelProvider.Factory by lazy { factory { SessionRestoreViewModel(authRepository, sessionManager) } }
    override val loginViewModelFactory: ViewModelProvider.Factory by lazy { factory { LoginViewModel(authRepository) } }
    override val registerViewModelFactory: ViewModelProvider.Factory by lazy { factory { RegisterViewModel(authRepository) } }
    override fun dashboardViewModelFactory(user: AuthUser): ViewModelProvider.Factory = factory { DashboardViewModel(user, dashboardRepository) }
    override fun profileViewModelFactory(user: AuthUser): ViewModelProvider.Factory = factory { ProfileViewModel(user, profileRepository) }
    override fun categoriesViewModelFactory(user: AuthUser): ViewModelProvider.Factory = factory { CategoriesViewModel(user, categoryRepository) }
    override fun targetsViewModelFactory(user: AuthUser): ViewModelProvider.Factory = factory { TargetsViewModel(user, targetRepository) }
    override fun transactionsViewModelFactory(user: AuthUser): ViewModelProvider.Factory = factory { TransactionsViewModel(user, transactionRepository) }
    override fun recurringPlansViewModelFactory(user: AuthUser): ViewModelProvider.Factory = factory { RecurringPlansViewModel(user, recurringPlanRepository, reminderScheduler) }
    override fun budgetsViewModelFactory(user: AuthUser): ViewModelProvider.Factory = factory { BudgetsViewModel(user, budgetRepository) }
    override fun reportsViewModelFactory(user: AuthUser): ViewModelProvider.Factory = factory { ReportsViewModel(user, reportRepository) }

    private inline fun <reified T : ViewModel> factory(crossinline creator: () -> T): ViewModelProvider.Factory =
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <VM : ViewModel> create(modelClass: Class<VM>): VM {
                if (!modelClass.isAssignableFrom(T::class.java)) throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
                return creator() as VM
            }
        }
}
