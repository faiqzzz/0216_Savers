package com.savers.app.data.repository

import com.savers.app.data.remote.ApiEnvelope
import com.savers.app.data.remote.ApiErrorPayload
import com.savers.app.data.remote.CreateTransactionRequest
import com.savers.app.data.remote.SavingTargetDto
import com.savers.app.data.remote.TransactionApi
import com.savers.app.data.remote.TransactionDto
import com.savers.app.data.remote.UpdateTransactionRequest
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

data class TransactionCategory(
    val id: String,
    val name: String,
    val type: String,
    val isDefault: Boolean,
)

data class TransactionItem(
    val id: String,
    val targetId: String?,
    val targetTitle: String?,
    val categoryId: String,
    val categoryName: String,
    val categoryType: String,
    val type: String,
    val amount: String,
    val note: String?,
    val transactionDate: String,
    val extraAttributes: Map<String, String> = emptyMap(),
)

sealed interface TransactionResult<out T> {
    data class Success<T>(val data: T) : TransactionResult<T>
    data class Failure(val error: AuthFailure) : TransactionResult<Nothing>
}

class TransactionRepository(
    private val api: TransactionApi,
    private val json: Json,
) {
    suspend fun loadCategories(): TransactionResult<List<TransactionCategory>> =
        execute({ api.getAllCategories() }) { list ->
            list.map {
                TransactionCategory(
                    id = it.id,
                    name = it.name,
                    type = it.type,
                    isDefault = it.userId == null,
                )
            }
        }

    suspend fun loadTargets(): TransactionResult<List<SavingTarget>> =
        execute({ api.getTargets() }) { list -> list.map { it.toTargetModel() } }

    suspend fun loadTransactions(query: String, type: String?): TransactionResult<List<TransactionItem>> =
        execute({ api.getTransactions(query = query.ifBlank { null }, type = type) }) { list ->
            list.map { it.toModel() }
        }

    suspend fun createTransaction(request: CreateTransactionRequest): TransactionResult<TransactionItem> =
        execute({ api.createTransaction(request) }) { it.toModel() }

    suspend fun updateTransaction(id: String, request: UpdateTransactionRequest): TransactionResult<TransactionItem> =
        execute({ api.updateTransaction(id, request) }) { it.toModel() }

    suspend fun deleteTransaction(id: String): TransactionResult<Unit> =
        execute({ api.deleteTransaction(id) }) {}

    private suspend fun <Dto, Model> execute(
        request: suspend () -> Response<ApiEnvelope<Dto>>,
        transform: (Dto) -> Model,
    ): TransactionResult<Model> = try {
        val response = request()
        if (!response.isSuccessful) {
            TransactionResult.Failure(parseFailure(response.code(), response.errorBody()?.string()))
        } else {
            val body = response.body()?.data
                ?: return TransactionResult.Failure(AuthFailure("INVALID_RESPONSE", "Respons server tidak lengkap."))
            TransactionResult.Success(transform(body))
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: SocketTimeoutException) {
        TransactionResult.Failure(AuthFailure("NETWORK_TIMEOUT", "Koneksi ke server membutuhkan waktu terlalu lama. Silakan coba lagi."))
    } catch (_: IOException) {
        TransactionResult.Failure(AuthFailure("NETWORK_ERROR", "Tidak dapat terhubung ke server. Periksa koneksi internet Anda lalu coba lagi."))
    } catch (_: SerializationException) {
        TransactionResult.Failure(AuthFailure("INVALID_RESPONSE", "Format respons server tidak dapat dibaca."))
    } catch (_: Exception) {
        TransactionResult.Failure(AuthFailure("UNEXPECTED_ERROR", "Terjadi kesalahan tak terduga. Silakan coba lagi."))
    }

    private fun parseFailure(status: Int, raw: String?): AuthFailure {
        val error = raw?.let { runCatching { json.decodeFromString<ApiErrorPayload>(it).error }.getOrNull() }
        return AuthFailure(
            code = error?.code ?: "HTTP_$status",
            message = error?.message ?: "Permintaan gagal. Coba lagi.",
            fields = error?.fields.orEmpty(),
        )
    }

    private fun TransactionDto.toModel() = TransactionItem(
        id = id,
        targetId = targetId,
        targetTitle = targetTitle,
        categoryId = categoryId,
        categoryName = categoryName,
        categoryType = categoryType,
        type = type,
        amount = amount,
        note = note,
        transactionDate = transactionDate,
        extraAttributes = extraAttributes.entries.associate { (key, element) ->
            key to ((element as? JsonPrimitive)?.content ?: element.toString())
        },
    )

    private fun SavingTargetDto.toTargetModel() = SavingTarget(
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
