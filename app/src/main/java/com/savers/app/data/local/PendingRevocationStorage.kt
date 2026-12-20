package com.savers.app.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

@Serializable
data class PendingRevocationItem(
    @SerialName("id") val id: String,
    @SerialName("refresh_token") val refreshToken: String,
    @SerialName("expires_at_millis") val expiresAtMillis: Long,
    @SerialName("enqueued_at_millis") val enqueuedAtMillis: Long,
)

interface PendingRevocationStorage {
    suspend fun enqueue(refreshToken: String, expiresAtMillis: Long, nowMillis: Long = System.currentTimeMillis())
    suspend fun listAll(): List<PendingRevocationItem>
    suspend fun removeByIds(ids: Set<String>)
    suspend fun clearAll()
}

/**
 * Antrean pencabutan refresh token saat logout offline (FR-AUTH-4 / pending_revocations).
 * Seluruh daftar disimpan terenkripsi AES-256-GCM (Android Keystore) di DataStore privat.
 */
class DataStorePendingRevocationStorage(
    private val dataStore: DataStore<Preferences>,
    private val crypto: TokenCrypto,
    private val json: Json,
) : PendingRevocationStorage {
    private val mutex = Mutex()

    override suspend fun enqueue(refreshToken: String, expiresAtMillis: Long, nowMillis: Long) {
        if (refreshToken.isBlank()) return
        mutex.withLock {
            val current = readLocked()
            if (current.any { it.refreshToken == refreshToken }) {
                return@withLock
            }
            val updated = current + PendingRevocationItem(
                id = UUID.randomUUID().toString(),
                refreshToken = refreshToken,
                expiresAtMillis = expiresAtMillis,
                enqueuedAtMillis = nowMillis,
            )
            writeLocked(updated)
        }
    }

    override suspend fun listAll(): List<PendingRevocationItem> = mutex.withLock {
        readLocked()
    }

    override suspend fun removeByIds(ids: Set<String>) {
        if (ids.isEmpty()) return
        mutex.withLock {
            val remaining = readLocked().filterNot { it.id in ids }
            if (remaining.isEmpty()) {
                dataStore.edit { it.remove(KEY_PENDING_REVOCATIONS) }
            } else {
                writeLocked(remaining)
            }
        }
    }

    override suspend fun clearAll() {
        mutex.withLock {
            dataStore.edit { it.remove(KEY_PENDING_REVOCATIONS) }
        }
    }

    private suspend fun readLocked(): List<PendingRevocationItem> {
        val encrypted = dataStore.data.first()[KEY_PENDING_REVOCATIONS] ?: return emptyList()
        val decoded = runCatching {
            val plain = crypto.decrypt(encrypted) ?: return@runCatching null
            json.decodeFromString<List<PendingRevocationItem>>(plain)
        }.getOrNull()
        if (decoded == null) {
            dataStore.edit { it.remove(KEY_PENDING_REVOCATIONS) }
            return emptyList()
        }
        return decoded
    }

    private suspend fun writeLocked(items: List<PendingRevocationItem>) {
        val plain = json.encodeToString(items)
        val encrypted = crypto.encrypt(plain)
        dataStore.edit { prefs ->
            prefs[KEY_PENDING_REVOCATIONS] = encrypted
        }
    }

    private companion object {
        val KEY_PENDING_REVOCATIONS = stringPreferencesKey("enc_pending_revocations")
    }
}
