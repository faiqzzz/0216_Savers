package com.savers.app.data.repository

import com.savers.app.data.local.DashboardCacheStorage
import com.savers.app.data.local.PendingRevocationScheduler
import com.savers.app.data.local.PendingRevocationStorage
import com.savers.app.data.local.ReminderScheduler
import com.savers.app.data.local.SecureTokenStorage
import com.savers.app.data.remote.ApiEnvelope
import com.savers.app.data.remote.ApiErrorPayload
import com.savers.app.data.remote.LogoutRequest
import com.savers.app.data.remote.ProfileApi
import com.savers.app.data.remote.ProfileDto
import com.savers.app.data.remote.SwitchPlanRequest
import com.savers.app.data.remote.UpdateProfileRequest
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.time.Instant

data class UserProfile(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    val preferences: Map<String, String> = emptyMap(),
)

sealed interface ProfileResult<out T> {
    data class Success<T>(val data: T) : ProfileResult<T>
    data class Failure(val error: AuthFailure) : ProfileResult<Nothing>
}

class ProfileRepository(
    private val api: ProfileApi,
    private val tokenStorage: SecureTokenStorage,
    private val reminderScheduler: ReminderScheduler,
    private val json: Json,
    private val dashboardCacheStorage: DashboardCacheStorage? = null,
    private val pendingRevocationStorage: PendingRevocationStorage? = null,
    private val pendingRevocationScheduler: PendingRevocationScheduler? = null,
) {
    suspend fun loadProfile(): ProfileResult<UserProfile> =
        execute({ api.getProfile() }) { it.toModel() }

    suspend fun updateProfile(name: String, preferences: Map<String, String>): ProfileResult<UserProfile> =
        execute({ api.updateProfile(UpdateProfileRequest(name = name, preferences = preferences)) }) { it.toModel() }

    /**
     * Mencabut refresh token di server saat online. Jika offline atau gagal sementara (5xx/429/IO),
     * token dipindahkan ke antrean terenkripsi pending_revocations dan dijadwalkan via WorkManager.
     * Sesi aktif, cache Dashboard, dan pengingat lokal selalu dihapus segera.
     */
    suspend fun logout() {
        val refreshToken = runCatching { tokenStorage.readRefreshToken() }.getOrNull()
        val expiresAtIso = runCatching { tokenStorage.readRefreshTokenExpiresAt() }.getOrNull()
        val expiresAtMillis = expiresAtIso?.let { runCatching { Instant.parse(it).toEpochMilli() }.getOrNull() }
            ?: (System.currentTimeMillis() + DEFAULT_REFRESH_TTL_MILLIS)

        var shouldEnqueue = false
        try {
            if (!refreshToken.isNullOrBlank()) {
                try {
                    val response = api.logout(LogoutRequest(refreshToken = refreshToken))
                    if (!response.isSuccessful && response.code() != 400) {
                        shouldEnqueue = true
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    shouldEnqueue = true
                }
            }
            if (shouldEnqueue && !refreshToken.isNullOrBlank()) {
                runCatching {
                    pendingRevocationStorage?.enqueue(refreshToken, expiresAtMillis)
                    pendingRevocationScheduler?.schedule()
                }
            }
        } finally {
            tokenStorage.clearTokens()
            runCatching { dashboardCacheStorage?.clear() }
            reminderScheduler.cancelAll()
        }
    }

    suspend fun switchPlan(targetRole: String): ProfileResult<AuthUser> = try {
        val response = api.switchPlan(SwitchPlanRequest(targetRole = targetRole))
        if (!response.isSuccessful) {
            ProfileResult.Failure(parseFailure(response.code(), response.errorBody()?.string()))
        } else {
            val session = response.body()?.data
                ?: return ProfileResult.Failure(AuthFailure("INVALID_RESPONSE", "Respons server tidak lengkap."))
            tokenStorage.saveTokens(session.accessToken, session.refreshToken, session.refreshTokenExpiresAt)
            runCatching { dashboardCacheStorage?.clear() }
            if (session.user.role != "PRO") {
                reminderScheduler.cancelAll()
            }
            ProfileResult.Success(
                AuthUser(
                    id = session.user.id,
                    name = session.user.name,
                    email = session.user.email,
                    role = session.user.role,
                ),
            )
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: SocketTimeoutException) {
        ProfileResult.Failure(AuthFailure("NETWORK_TIMEOUT", "Koneksi ke server membutuhkan waktu terlalu lama. Silakan coba lagi."))
    } catch (_: IOException) {
        ProfileResult.Failure(AuthFailure("NETWORK_ERROR", "Tidak dapat terhubung ke server. Periksa koneksi internet Anda lalu coba lagi."))
    } catch (_: SerializationException) {
        ProfileResult.Failure(AuthFailure("INVALID_RESPONSE", "Format respons server tidak dapat dibaca."))
    } catch (_: Exception) {
        ProfileResult.Failure(AuthFailure("UNEXPECTED_ERROR", "Terjadi kesalahan tak terduga. Silakan coba lagi."))
    }

    private suspend fun <Dto, Model> execute(
        request: suspend () -> Response<ApiEnvelope<Dto>>,
        transform: (Dto) -> Model,
    ): ProfileResult<Model> = try {
        val response = request()
        if (!response.isSuccessful) {
            ProfileResult.Failure(parseFailure(response.code(), response.errorBody()?.string()))
        } else {
            val body = response.body()?.data
                ?: return ProfileResult.Failure(AuthFailure("INVALID_RESPONSE", "Respons server tidak lengkap."))
            ProfileResult.Success(transform(body))
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: SocketTimeoutException) {
        ProfileResult.Failure(AuthFailure("NETWORK_TIMEOUT", "Koneksi ke server membutuhkan waktu terlalu lama. Silakan coba lagi."))
    } catch (_: IOException) {
        ProfileResult.Failure(AuthFailure("NETWORK_ERROR", "Tidak dapat terhubung ke server. Periksa koneksi internet Anda lalu coba lagi."))
    } catch (_: SerializationException) {
        ProfileResult.Failure(AuthFailure("INVALID_RESPONSE", "Format respons server tidak dapat dibaca."))
    } catch (_: Exception) {
        ProfileResult.Failure(AuthFailure("UNEXPECTED_ERROR", "Terjadi kesalahan tak terduga. Silakan coba lagi."))
    }

    private fun parseFailure(status: Int, raw: String?): AuthFailure {
        val error = raw?.let { runCatching { json.decodeFromString<ApiErrorPayload>(it).error }.getOrNull() }
        return AuthFailure(
            code = error?.code ?: "HTTP_$status",
            message = error?.message ?: "Permintaan gagal. Coba lagi.",
            fields = error?.fields.orEmpty(),
        )
    }

    private fun ProfileDto.toModel() = UserProfile(
        id = id,
        name = name,
        email = email,
        role = role,
        preferences = preferences.entries.associate { (key, element) ->
            key to ((element as? JsonPrimitive)?.content ?: element.toString())
        },
    )

    private companion object {
        const val DEFAULT_REFRESH_TTL_MILLIS = 7L * 24L * 60L * 60L * 1000L
    }
}
