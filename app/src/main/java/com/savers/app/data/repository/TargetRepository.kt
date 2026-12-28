package com.savers.app.data.repository

import com.savers.app.data.remote.ApiEnvelope
import com.savers.app.data.remote.ApiErrorPayload
import com.savers.app.data.remote.CategoryDto
import com.savers.app.data.remote.CreateTargetRequest
import com.savers.app.data.remote.SavingTargetDto
import com.savers.app.data.remote.TargetApi
import com.savers.app.data.remote.UpdateTargetRequest
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

data class SavingCategory(
    val id: String,
    val name: String,
    val isDefault: Boolean = true,
)
data class SavingTarget(
    val id: String,
    val categoryId: String,
    val categoryName: String,
    val title: String,
    val targetAmount: String,
    val currentAmount: String,
    val remainingAmount: String,
    val progressPercentage: Float,
    val deadline: String,
    val status: String,
    val customFields: Map<String, String> = emptyMap(),
)

sealed interface TargetResult<out T> {
    data class Success<T>(val data: T) : TargetResult<T>
    data class Failure(val error: AuthFailure) : TargetResult<Nothing>
}

class TargetRepository(
    private val api: TargetApi,
    private val json: Json,
) {
    suspend fun loadCategories(): TargetResult<List<SavingCategory>> = execute({ api.getCategories() }) { list ->
        list.map { SavingCategory(id = it.id, name = it.name, isDefault = it.userId == null) }
    }

    suspend fun loadTargets(query: String, status: String?): TargetResult<List<SavingTarget>> =
        execute({ api.getTargets(query = query.ifBlank { null }, status = status) }) { list ->
            list.map { it.toModel() }
        }

    suspend fun createTarget(request: CreateTargetRequest): TargetResult<SavingTarget> =
        execute({ api.createTarget(request) }) { it.toModel() }

    suspend fun updateTarget(id: String, request: UpdateTargetRequest): TargetResult<SavingTarget> =
        execute({ api.updateTarget(id, request) }) { it.toModel() }

    suspend fun deleteTarget(id: String): TargetResult<Unit> =
        execute({ api.deleteTarget(id) }) { Unit }

    private suspend fun <Dto, Model> execute(
        request: suspend () -> Response<ApiEnvelope<Dto>>,
        transform: (Dto) -> Model,
    ): TargetResult<Model> = try {
        val response = request()
        if (!response.isSuccessful) {
            TargetResult.Failure(parseFailure(response.code(), response.errorBody()?.string()))
        } else {
            val body = response.body()?.data
                ?: return TargetResult.Failure(AuthFailure("INVALID_RESPONSE", "Respons server tidak lengkap."))
            TargetResult.Success(transform(body))
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: SocketTimeoutException) {
        TargetResult.Failure(AuthFailure("NETWORK_TIMEOUT", "Koneksi ke server membutuhkan waktu terlalu lama. Silakan coba lagi."))
    } catch (_: IOException) {
        TargetResult.Failure(AuthFailure("NETWORK_ERROR", "Tidak dapat terhubung ke server. Periksa koneksi internet Anda lalu coba lagi."))
    } catch (_: SerializationException) {
        TargetResult.Failure(AuthFailure("INVALID_RESPONSE", "Format respons server tidak dapat dibaca."))
    } catch (_: Exception) {
        TargetResult.Failure(AuthFailure("UNEXPECTED_ERROR", "Terjadi kesalahan tak terduga. Silakan coba lagi."))
    }

    private fun parseFailure(status: Int, raw: String?): AuthFailure {
        val error = raw?.let { runCatching { json.decodeFromString<ApiErrorPayload>(it).error }.getOrNull() }
        return AuthFailure(error?.code ?: "HTTP_$status", error?.message ?: "Permintaan gagal. Coba lagi.", error?.fields.orEmpty())
    }

    private fun SavingTargetDto.toModel() = SavingTarget(
        id = id,
        categoryId = categoryId,
        categoryName = categoryName,
        title = title,
        targetAmount = targetAmount,
        currentAmount = currentAmount,
        remainingAmount = remainingAmount,
        progressPercentage = progressPercentage.toFloat().coerceIn(0f, 100f),
        deadline = deadline,
        status = status,
        customFields = customFields.entries.associate { (key, element) ->
            key to ((element as? JsonPrimitive)?.content ?: element.toString())
        },
    )
}
