package com.savers.app.data.local

import android.content.Context
import com.savers.app.data.remote.DashboardDto
import com.savers.app.data.repository.AuthUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream

@Serializable
internal data class EncryptedDashboardEnvelope(
    @SerialName("schema_version") val schemaVersion: Int,
    @SerialName("user_id") val userId: String,
    @SerialName("user_name") val userName: String,
    @SerialName("user_email") val userEmail: String,
    @SerialName("user_role") val userRole: String,
    @SerialName("cached_at_millis") val cachedAtMillis: Long,
    @SerialName("dashboard") val dashboard: DashboardDto,
)

data class CachedDashboardSnapshot(
    val user: AuthUser,
    val dashboard: DashboardDto,
    val cachedAtMillis: Long,
)

interface DashboardCacheStorage {
    suspend fun save(user: AuthUser, dashboard: DashboardDto, cachedAtMillis: Long = System.currentTimeMillis())
    suspend fun readForUser(userId: String, activeRole: String): CachedDashboardSnapshot?
    suspend fun readAnyValidSnapshot(): CachedDashboardSnapshot?
    suspend fun clear()
}

/**
 * Menyimpan snapshot JSON Dashboard terakhir secara terenkripsi AES-256-GCM (Android Keystore)
 * di penyimpanan privat aplikasi dengan penulisan atomik (.tmp -> rename).
 */
class FileDashboardCacheStorage(
    private val cacheFile: File,
    private val crypto: TokenCrypto,
    private val json: Json,
) : DashboardCacheStorage {

    constructor(context: Context, crypto: TokenCrypto, json: Json) : this(
        cacheFile = File(File(context.filesDir, "cache"), CACHE_FILE_NAME),
        crypto = crypto,
        json = json,
    )

    override suspend fun save(user: AuthUser, dashboard: DashboardDto, cachedAtMillis: Long) {
        withContext(Dispatchers.IO) {
            val sanitizedDashboard = if (user.role == "PRO") {
                dashboard
            } else {
                dashboard.copy(budgetSummary = null)
            }
            val envelope = EncryptedDashboardEnvelope(
                schemaVersion = CURRENT_SCHEMA_VERSION,
                userId = user.id,
                userName = user.name,
                userEmail = user.email,
                userRole = user.role,
                cachedAtMillis = cachedAtMillis,
                dashboard = sanitizedDashboard,
            )
            val plainJson = json.encodeToString(envelope)
            val cipherText = crypto.encrypt(plainJson)

            val parent = cacheFile.parentFile
            if (parent != null && !parent.exists()) {
                parent.mkdirs()
            }
            val tempFile = File(parent ?: cacheFile.absoluteFile.parentFile, "${cacheFile.name}.tmp")
            try {
                FileOutputStream(tempFile).use { fos ->
                    fos.write(cipherText.toByteArray(Charsets.UTF_8))
                    fos.flush()
                    fos.fd.sync()
                }
                if (cacheFile.exists()) {
                    cacheFile.delete()
                }
                if (!tempFile.renameTo(cacheFile)) {
                    tempFile.delete()
                }
            } catch (_: Exception) {
                if (tempFile.exists()) tempFile.delete()
            }
        }
    }

    override suspend fun readForUser(userId: String, activeRole: String): CachedDashboardSnapshot? {
        val snapshot = readAnyValidSnapshot() ?: return null
        if (snapshot.user.id != userId) {
            return null
        }
        val effectiveDashboard = if (activeRole == "PRO") {
            snapshot.dashboard
        } else {
            snapshot.dashboard.copy(budgetSummary = null)
        }
        return snapshot.copy(
            user = snapshot.user.copy(role = activeRole),
            dashboard = effectiveDashboard,
        )
    }

    override suspend fun readAnyValidSnapshot(): CachedDashboardSnapshot? = withContext(Dispatchers.IO) {
        if (!cacheFile.exists() || !cacheFile.isFile || cacheFile.length() <= 0L) {
            return@withContext null
        }
        val decoded = runCatching {
            val cipherText = cacheFile.readText(Charsets.UTF_8)
            val plainJson = crypto.decrypt(cipherText) ?: return@runCatching null
            val envelope = json.decodeFromString<EncryptedDashboardEnvelope>(plainJson)
            if (envelope.schemaVersion != CURRENT_SCHEMA_VERSION) {
                return@runCatching null
            }
            val safeDashboard = if (envelope.userRole == "PRO") {
                envelope.dashboard
            } else {
                envelope.dashboard.copy(budgetSummary = null)
            }
            CachedDashboardSnapshot(
                user = AuthUser(
                    id = envelope.userId,
                    name = envelope.userName,
                    email = envelope.userEmail,
                    role = envelope.userRole,
                ),
                dashboard = safeDashboard,
                cachedAtMillis = envelope.cachedAtMillis,
            )
        }.getOrNull()

        if (decoded == null) {
            // Hapus cache yang rusak, gagal didekripsi, atau berbeda versi skema dengan aman
            runCatching { cacheFile.delete() }
        }
        decoded
    }

    override suspend fun clear() {
        withContext(Dispatchers.IO) {
            runCatching { if (cacheFile.exists()) cacheFile.delete() }
            val tempFile = File(cacheFile.parentFile, "${cacheFile.name}.tmp")
            runCatching { if (tempFile.exists()) tempFile.delete() }
        }
    }

    internal companion object {
        const val CURRENT_SCHEMA_VERSION = 1
        const val CACHE_FILE_NAME = "dashboard_snapshot.enc"
    }
}
