package com.savers.app.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AppFoundationUiState(
    val appTitle: String = "Savers",
    val stageLabel: String = "Tahap 0 — Kerangka Awal Android",
    val statusSummary: String =
        "Fondasi proyek Android Compose Material 3, Navigation Compose, MVVM + StateFlow, Retrofit/OkHttp, Kotlinx Serialization, DataStore + AES-GCM Keystore, dan AppContainer telah disiapkan. Fitur aplikasi belum diimplementasikan.",
    val configuredApiBaseUrl: String = "",
)

/**
 * ViewModel awal untuk layar sementara Tahap 0 menggunakan StateFlow.
 */
class AppFoundationViewModel(
    apiBaseUrl: String,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AppFoundationUiState(configuredApiBaseUrl = apiBaseUrl),
    )
    val uiState: StateFlow<AppFoundationUiState> = _uiState.asStateFlow()
}
