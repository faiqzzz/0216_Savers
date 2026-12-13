package com.savers.app

import android.app.Application
import com.savers.app.di.AppContainer
import com.savers.app.di.DefaultAppContainer

/**
 * Entry point Application untuk menginisialisasi manual dependency injection [AppContainer].
 */
class SaversApplication : Application() {
    val appContainer: AppContainer by lazy {
        DefaultAppContainer(applicationContext)
    }
}
