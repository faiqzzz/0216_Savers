package com.savers.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.savers.app.navigation.SaversNavHost
import com.savers.app.ui.theme.SaversTheme

/**
 * Satu-satunya Activity aplikasi Savers.
 * Seluruh antarmuka dan navigasi dibangun menggunakan Jetpack Compose Material 3 & Navigation Compose.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as SaversApplication).appContainer

        setContent {
            SaversTheme {
                SaversNavHost(appContainer = appContainer)
            }
        }
    }
}
