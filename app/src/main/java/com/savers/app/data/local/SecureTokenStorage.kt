package com.savers.app.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first

/**
 * Kontrak penyimpanan token terenkripsi (DataStore + AES-GCM Android Keystore).
 * Disiapkan sebagai fondasi untuk Tahap 1 (Autentikasi & Sesi).
 */
interface SecureTokenStorage {
    suspend fun saveTokens(accessToken: String, refreshToken: String, refreshTokenExpiresAt: String? = null)
    suspend fun readAccessToken(): String?
    suspend fun readRefreshToken(): String?
    suspend fun readRefreshTokenExpiresAt(): String? = null
    suspend fun clearTokens()
}

class DataStoreSecureTokenStorage(
    private val dataStore: DataStore<Preferences>,
    private val crypto: TokenCrypto,
) : SecureTokenStorage {

    override suspend fun saveTokens(accessToken: String, refreshToken: String, refreshTokenExpiresAt: String?) {
        val encryptedAccess = crypto.encrypt(accessToken)
        val encryptedRefresh = crypto.encrypt(refreshToken)
        val encryptedExpiresAt = refreshTokenExpiresAt?.takeIf { it.isNotBlank() }?.let { crypto.encrypt(it) }
        dataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = encryptedAccess
            prefs[KEY_REFRESH_TOKEN] = encryptedRefresh
            if (encryptedExpiresAt != null) {
                prefs[KEY_REFRESH_EXPIRES_AT] = encryptedExpiresAt
            } else {
                prefs.remove(KEY_REFRESH_EXPIRES_AT)
            }
        }
    }

    override suspend fun readAccessToken(): String? {
        val encrypted = dataStore.data.first()[KEY_ACCESS_TOKEN] ?: return null
        return crypto.decrypt(encrypted)
    }

    override suspend fun readRefreshToken(): String? {
        val encrypted = dataStore.data.first()[KEY_REFRESH_TOKEN] ?: return null
        return crypto.decrypt(encrypted)
    }

    override suspend fun readRefreshTokenExpiresAt(): String? {
        val encrypted = dataStore.data.first()[KEY_REFRESH_EXPIRES_AT] ?: return null
        return crypto.decrypt(encrypted)
    }

    override suspend fun clearTokens() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_ACCESS_TOKEN)
            prefs.remove(KEY_REFRESH_TOKEN)
            prefs.remove(KEY_REFRESH_EXPIRES_AT)
        }
    }

    private companion object {
        val KEY_ACCESS_TOKEN = stringPreferencesKey("enc_access_token")
        val KEY_REFRESH_TOKEN = stringPreferencesKey("enc_refresh_token")
        val KEY_REFRESH_EXPIRES_AT = stringPreferencesKey("enc_refresh_expires_at")
    }
}
