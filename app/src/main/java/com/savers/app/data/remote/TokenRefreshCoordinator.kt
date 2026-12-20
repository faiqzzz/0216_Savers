package com.savers.app.data.remote

import com.savers.app.data.local.DashboardCacheStorage
import com.savers.app.data.local.ReminderScheduler
import com.savers.app.data.local.SecureTokenStorage
import com.savers.app.data.repository.AuthUser
import com.savers.app.data.repository.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

@Serializable
data class RefreshTokenRequest(
    @SerialName("refresh_token") val refreshToken: String,
)

sealed interface RefreshCallResult {
    data class Success(val session: AuthSessionDto) : RefreshCallResult
    data class Unauthorized(val code: String, val message: String) : RefreshCallResult
    data class TemporaryError(val message: String) : RefreshCallResult
}

fun interface RefreshAuthExecutor {
    fun executeRefresh(refreshToken: String): RefreshCallResult
}

class OkHttpRefreshAuthExecutor(
    private val baseUrl: String,
    private val refreshClient: OkHttpClient,
    private val json: Json,
) : RefreshAuthExecutor {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    override fun executeRefresh(refreshToken: String): RefreshCallResult {
        val normalizedBase = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        val body = json.encodeToString(RefreshTokenRequest(refreshToken)).toRequestBody(jsonMediaType)
        val request = Request.Builder()
            .url("${normalizedBase}auth/refresh")
            .post(body)
            .build()

        return try {
            refreshClient.newCall(request).execute().use { response ->
                val rawBody = response.body?.string()
                if (response.isSuccessful && !rawBody.isNullOrBlank()) {
                    val envelope = json.decodeFromString<ApiEnvelope<AuthSessionDto>>(rawBody)
                    RefreshCallResult.Success(envelope.data)
                } else if (response.code == 401) {
                    val apiErr = rawBody?.let {
                        runCatching { json.decodeFromString<ApiErrorPayload>(it).error }.getOrNull()
                    }
                    RefreshCallResult.Unauthorized(
                        code = apiErr?.code ?: "REFRESH_TOKEN_INVALID",
                        message = apiErr?.message ?: "Sesi Anda telah berakhir. Silakan masuk kembali.",
                    )
                } else {
                    RefreshCallResult.TemporaryError("Gagal memperbarui sesi (HTTP ${response.code}).")
                }
            }
        } catch (_: IOException) {
            RefreshCallResult.TemporaryError("Tidak dapat terhubung ke server untuk memperbarui sesi.")
        } catch (_: Exception) {
            RefreshCallResult.TemporaryError("Respons pembaruan sesi tidak dapat diproses.")
        }
    }
}

sealed interface RefreshOutcome {
    data class Refreshed(val accessToken: String, val user: AuthUser?) : RefreshOutcome
    data class Expired(val message: String) : RefreshOutcome
    data class TemporaryFailure(val message: String) : RefreshOutcome
}

/**
 * Mengoordinasikan rotasi refresh token secara single-flight agar request paralel
 * tidak memicu pemakaian ulang refresh token (replay detection) di backend.
 */
class TokenRefreshCoordinator(
    private val tokenStorage: SecureTokenStorage,
    private val refreshExecutor: RefreshAuthExecutor,
    private val sessionManager: SessionManager? = null,
    private val reminderScheduler: ReminderScheduler? = null,
    private val dashboardCacheStorage: DashboardCacheStorage? = null,
) {
    private val lock = Any()
    @Volatile
    private var lastRefreshedUser: AuthUser? = null

    fun refreshIfNeeded(failedAccessToken: String?): RefreshOutcome = synchronized(lock) {
        val currentAccess = runBlocking(Dispatchers.IO) { tokenStorage.readAccessToken() }
        if (!currentAccess.isNullOrBlank() && currentAccess != failedAccessToken) {
            return@synchronized RefreshOutcome.Refreshed(currentAccess, lastRefreshedUser)
        }

        val currentRefresh = runBlocking(Dispatchers.IO) { tokenStorage.readRefreshToken() }
        if (currentRefresh.isNullOrBlank()) {
            clearLocalSession("Sesi Anda telah berakhir. Silakan masuk kembali.")
            return@synchronized RefreshOutcome.Expired("Sesi Anda telah berakhir. Silakan masuk kembali.")
        }

        when (val result = refreshExecutor.executeRefresh(currentRefresh)) {
            is RefreshCallResult.Success -> {
                val session = result.session
                runBlocking(Dispatchers.IO) {
                    tokenStorage.saveTokens(session.accessToken, session.refreshToken, session.refreshTokenExpiresAt)
                }
                val updatedUser = AuthUser(
                    id = session.user.id,
                    name = session.user.name,
                    email = session.user.email,
                    role = session.user.role,
                )
                lastRefreshedUser = updatedUser
                sessionManager?.setAuthenticatedUser(updatedUser)
                RefreshOutcome.Refreshed(session.accessToken, updatedUser)
            }
            is RefreshCallResult.Unauthorized -> {
                val msg = when (result.code) {
                    "REFRESH_TOKEN_INVALID" -> "Sesi Anda tidak lagi valid atau telah kedaluwarsa. Silakan masuk kembali."
                    else -> result.message
                }
                clearLocalSession(msg)
                RefreshOutcome.Expired(msg)
            }
            is RefreshCallResult.TemporaryError -> {
                RefreshOutcome.TemporaryFailure(result.message)
            }
        }
    }

    private fun clearLocalSession(message: String) {
        lastRefreshedUser = null
        runBlocking(Dispatchers.IO) {
            tokenStorage.clearTokens()
            runCatching { dashboardCacheStorage?.clear() }
        }
        reminderScheduler?.cancelAll()
        sessionManager?.clearSession(message)
    }
}

/**
 * OkHttp Authenticator yang menjalankan maksimal 1 kali retry setelah refresh token berhasil.
 * Endpoint publik (login, register, refresh, logout) dikecualikan.
 */
class TokenRefreshAuthenticator(
    private val coordinator: TokenRefreshCoordinator,
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        val request = response.request
        if (AccessTokenInterceptor.isPublicAuthPath(request.url.encodedPath)) {
            return null
        }
        if (request.header(RETRY_HEADER) != null || responseCount(response) >= 2) {
            return null
        }

        val failedToken = request.header("Authorization")
            ?.takeIf { it.startsWith("Bearer ", ignoreCase = true) }
            ?.substring(7)
            ?.trim()

        return when (val outcome = coordinator.refreshIfNeeded(failedToken)) {
            is RefreshOutcome.Refreshed -> {
                request.newBuilder()
                    .header("Authorization", "Bearer ${outcome.accessToken}")
                    .header(RETRY_HEADER, "1")
                    .build()
            }
            is RefreshOutcome.Expired,
            is RefreshOutcome.TemporaryFailure -> null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count += 1
            prior = prior.priorResponse
        }
        return count
    }

    internal companion object {
        const val RETRY_HEADER = "X-Savers-Auth-Retry"
    }
}
