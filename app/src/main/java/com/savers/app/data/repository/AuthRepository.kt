package com.savers.app.data.repository

import com.savers.app.data.local.DashboardCacheStorage
import com.savers.app.data.local.SecureTokenStorage
import com.savers.app.data.remote.ApiErrorPayload
import com.savers.app.data.remote.AuthApi
import com.savers.app.data.remote.ApiEnvelope
import com.savers.app.data.remote.AuthSessionDto
import com.savers.app.data.remote.LoginRequest
import com.savers.app.data.remote.ProfileApi
import com.savers.app.data.remote.RegisterRequest
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

data class AuthUser(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
)

data class AuthFailure(
    val code: String,
    val message: String,
    val fields: Map<String, String> = emptyMap(),
)

sealed interface AuthResult {
    data class Success(val user: AuthUser) : AuthResult
    data class Failure(val error: AuthFailure) : AuthResult
}

sealed interface SessionRestoreResult {
    data class Restored(val user: AuthUser) : SessionRestoreResult
    data class NoSession(val notice: String? = null) : SessionRestoreResult
    data class NetworkError(val message: String) : SessionRestoreResult
}

class AuthRepository(
    private val api: AuthApi,
    private val tokenStorage: SecureTokenStorage,
    private val json: Json,
    private val profileApi: ProfileApi? = null,
    private val dashboardCacheStorage: DashboardCacheStorage? = null,
) {
    suspend fun restoreSession(): SessionRestoreResult {
        val accessToken = runCatching { tokenStorage.readAccessToken() }.getOrNull()
        val refreshToken = runCatching { tokenStorage.readRefreshToken() }.getOrNull()
        if (accessToken.isNullOrBlank() && refreshToken.isNullOrBlank()) {
            return SessionRestoreResult.NoSession(notice = null)
        }
        val apiClient = profileApi ?: return SessionRestoreResult.NoSession(notice = null)
        return try {
            val response = apiClient.getProfile()
            if (response.isSuccessful) {
                val dto = response.body()?.data
                if (dto != null) {
                    SessionRestoreResult.Restored(
                        AuthUser(
                            id = dto.id,
                            name = dto.name,
                            email = dto.email,
                            role = dto.role,
                        ),
                    )
                } else {
                    SessionRestoreResult.NetworkError("Respons profil tidak lengkap saat memulihkan sesi.")
                }
            } else if (response.code() == 401) {
                tokenStorage.clearTokens()
                runCatching { dashboardCacheStorage?.clear() }
                SessionRestoreResult.NoSession(
                    notice = "Sesi Anda telah berakhir. Silakan masuk kembali.",
                )
            } else {
                SessionRestoreResult.NetworkError("Gagal memverifikasi sesi (HTTP ${response.code()}). Coba lagi.")
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: IOException) {
            val cached = runCatching { dashboardCacheStorage?.readAnyValidSnapshot() }.getOrNull()
            if (cached != null) {
                SessionRestoreResult.Restored(cached.user)
            } else {
                SessionRestoreResult.NetworkError("Tidak dapat terhubung ke server untuk memulihkan sesi. Periksa koneksi Anda.")
            }
        } catch (_: Exception) {
            SessionRestoreResult.NetworkError("Terjadi kesalahan saat memulihkan sesi. Coba lagi.")
        }
    }
    suspend fun register(
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
    ): AuthResult = execute {
        api.register(RegisterRequest(name, email, password, confirmPassword))
    }

    suspend fun login(email: String, password: String): AuthResult = execute {
        api.login(LoginRequest(email, password))
    }

    private suspend fun execute(
        request: suspend () -> Response<ApiEnvelope<AuthSessionDto>>,
    ): AuthResult {
        return try {
            val response = request()
            if (!response.isSuccessful) {
                return AuthResult.Failure(parseFailure(response.code(), response.errorBody()?.string()))
            }

            val session = response.body()?.data
                ?: return AuthResult.Failure(
                    AuthFailure("INVALID_RESPONSE", "Server mengirim respons yang tidak lengkap."),
                )

            runCatching { dashboardCacheStorage?.clear() }
            tokenStorage.saveTokens(session.accessToken, session.refreshToken, session.refreshTokenExpiresAt)
            AuthResult.Success(
                AuthUser(
                    id = session.user.id,
                    name = session.user.name,
                    email = session.user.email,
                    role = session.user.role,
                ),
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: SocketTimeoutException) {
            AuthResult.Failure(
                AuthFailure(
                    code = "NETWORK_TIMEOUT",
                    message = "Koneksi ke server membutuhkan waktu terlalu lama. Server mungkin sedang aktif kembali, silakan coba lagi.",
                ),
            )
        } catch (_: IOException) {
            AuthResult.Failure(
                AuthFailure(
                    code = "NETWORK_ERROR",
                    message = "Tidak dapat terhubung ke server. Periksa koneksi internet Anda lalu coba lagi.",
                ),
            )
        } catch (_: SerializationException) {
            AuthResult.Failure(
                AuthFailure("INVALID_RESPONSE", "Format respons server tidak dapat dibaca."),
            )
        } catch (_: Exception) {
            AuthResult.Failure(
                AuthFailure("UNEXPECTED_ERROR", "Terjadi kesalahan saat menyimpan sesi. Silakan coba lagi."),
            )
        }
    }

    private fun parseFailure(statusCode: Int, rawBody: String?): AuthFailure {
        val apiError = rawBody?.let {
            runCatching { json.decodeFromString<ApiErrorPayload>(it).error }.getOrNull()
        }
        return AuthFailure(
            code = apiError?.code ?: "HTTP_$statusCode",
            message = apiError?.message ?: when (statusCode) {
                401 -> "Autentikasi gagal. Periksa kembali email dan kata sandi Anda."
                409 -> "Alamat email ini sudah terdaftar. Silakan masuk atau gunakan email lain."
                422 -> "Beberapa data yang Anda masukkan belum valid. Silakan periksa kembali."
                429 -> "Terlalu banyak percobaan. Silakan tunggu beberapa saat sebelum mencoba kembali."
                in 500..599 -> "Server sedang mengalami kendala. Silakan coba beberapa saat lagi."
                else -> "Permintaan gagal diproses. Silakan coba lagi nanti."
            },
            fields = apiError?.fields.orEmpty(),
        )
    }
}
