package com.savers.app.data.repository

import com.savers.app.data.local.SecureTokenStorage
import com.savers.app.data.remote.ApiErrorPayload
import com.savers.app.data.remote.AuthApi
import com.savers.app.data.remote.AuthEnvelope
import com.savers.app.data.remote.AuthSessionDto
import com.savers.app.data.remote.LoginRequest
import com.savers.app.data.remote.RegisterRequest
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import retrofit2.Response
import java.io.IOException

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

class AuthRepository(
    private val api: AuthApi,
    private val tokenStorage: SecureTokenStorage,
    private val json: Json,
) {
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
        request: suspend () -> Response<AuthEnvelope<AuthSessionDto>>,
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

            tokenStorage.saveTokens(session.accessToken, session.refreshToken)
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
        } catch (_: IOException) {
            AuthResult.Failure(
                AuthFailure(
                    code = "NETWORK_ERROR",
                    message = "Tidak dapat terhubung ke server. Periksa koneksi dan pastikan backend Savers berjalan.",
                ),
            )
        } catch (_: SerializationException) {
            AuthResult.Failure(
                AuthFailure("INVALID_RESPONSE", "Format respons server tidak dapat dibaca."),
            )
        } catch (_: Exception) {
            AuthResult.Failure(
                AuthFailure("UNEXPECTED_ERROR", "Terjadi kesalahan saat menyimpan sesi. Coba lagi."),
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
                401 -> "Email atau kata sandi tidak sesuai."
                409 -> "Email sudah terdaftar."
                422 -> "Periksa kembali data yang dimasukkan."
                429 -> "Terlalu banyak percobaan. Coba lagi beberapa saat."
                else -> "Permintaan gagal. Coba lagi nanti."
            },
            fields = apiError?.fields.orEmpty(),
        )
    }
}
