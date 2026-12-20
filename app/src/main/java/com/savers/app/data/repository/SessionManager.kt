package com.savers.app.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Menyimpan state sesi pengguna aktif di memori agar perubahan role dari refresh token,
 * edit profil, atau pencabutan sesi langsung tersinkron ke seluruh layar (termasuk Dashboard).
 */
class SessionManager {
    private val _currentUser = MutableStateFlow<AuthUser?>(null)
    val currentUser: StateFlow<AuthUser?> = _currentUser.asStateFlow()

    private val _sessionNotice = MutableStateFlow<String?>(null)
    val sessionNotice: StateFlow<String?> = _sessionNotice.asStateFlow()

    fun setAuthenticatedUser(user: AuthUser) {
        _currentUser.value = user
        _sessionNotice.value = null
    }

    fun clearSession(notice: String? = null) {
        _currentUser.value = null
        if (!notice.isNullOrBlank()) {
            _sessionNotice.value = notice
        }
    }

    fun consumeNotice() {
        _sessionNotice.value = null
    }
}
