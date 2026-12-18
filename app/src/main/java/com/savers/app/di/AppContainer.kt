package com.savers.app.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.savers.app.BuildConfig
import com.savers.app.data.local.AndroidKeystoreCrypto
import com.savers.app.data.local.DataStoreSecureTokenStorage
import com.savers.app.data.local.SecureTokenStorage
import com.savers.app.data.local.saversDataStore
import com.savers.app.data.remote.ApiClientFactory
import com.savers.app.data.remote.AuthApi
import com.savers.app.data.repository.AuthRepository
import com.savers.app.viewmodel.AppFoundationViewModel
import com.savers.app.viewmodel.LoginViewModel
import com.savers.app.viewmodel.RegisterViewModel
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import retrofit2.Retrofit

interface AppContainer {
    val json: Json
    val okHttpClient: OkHttpClient
    val retrofit: Retrofit
    val preferencesDataStore: DataStore<Preferences>
    val secureTokenStorage: SecureTokenStorage
    val authRepository: AuthRepository
    val appFoundationViewModelFactory: ViewModelProvider.Factory
    val loginViewModelFactory: ViewModelProvider.Factory
    val registerViewModelFactory: ViewModelProvider.Factory
}

class DefaultAppContainer(
    private val appContext: Context,
) : AppContainer {
    override val json: Json by lazy { ApiClientFactory.createJson() }
    override val okHttpClient: OkHttpClient by lazy { ApiClientFactory.createOkHttpClient() }

    override val retrofit: Retrofit by lazy {
        ApiClientFactory.createRetrofit(
            baseUrl = BuildConfig.API_BASE_URL,
            okHttpClient = okHttpClient,
            json = json,
        )
    }

    override val preferencesDataStore: DataStore<Preferences>
        get() = appContext.saversDataStore

    override val secureTokenStorage: SecureTokenStorage by lazy {
        DataStoreSecureTokenStorage(preferencesDataStore, AndroidKeystoreCrypto())
    }

    override val authRepository: AuthRepository by lazy {
        AuthRepository(retrofit.create(AuthApi::class.java), secureTokenStorage, json)
    }

    override val appFoundationViewModelFactory: ViewModelProvider.Factory by lazy {
        factory { AppFoundationViewModel(apiBaseUrl = BuildConfig.API_BASE_URL) }
    }

    override val loginViewModelFactory: ViewModelProvider.Factory by lazy {
        factory { LoginViewModel(authRepository) }
    }

    override val registerViewModelFactory: ViewModelProvider.Factory by lazy {
        factory { RegisterViewModel(authRepository) }
    }

    private inline fun <reified T : ViewModel> factory(crossinline creator: () -> T): ViewModelProvider.Factory =
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <VM : ViewModel> create(modelClass: Class<VM>): VM {
                if (!modelClass.isAssignableFrom(T::class.java)) {
                    throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
                }
                return creator() as VM
            }
        }
}
