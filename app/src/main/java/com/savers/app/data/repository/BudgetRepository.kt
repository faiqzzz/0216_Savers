package com.savers.app.data.repository

import com.savers.app.data.remote.ApiErrorPayload
import com.savers.app.data.remote.BudgetApi
import com.savers.app.data.remote.BudgetDto
import com.savers.app.data.remote.BudgetMutationRequest
import com.savers.app.data.remote.CategoryDetailDto
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.io.IOException
import java.net.SocketTimeoutException

data class MonthlyBudgetItem(
    val id: String,
    val categoryId: String,
    val categoryName: String,
    val categoryColorHex: String?,
    val periodMonth: Int,
    val periodYear: Int,
    val limitAmount: String,
    val warningPercent: Double,
    val criticalPercent: Double,
    val spentAmount: String,
    val remainingAmount: String,
    val usagePercent: Double,
    val alertStatus: String,
)

sealed interface BudgetResult<out T> {
    data class Success<T>(val data: T) : BudgetResult<T>
    data class Failure(val error: AuthFailure) : BudgetResult<Nothing>
}

class BudgetRepository(
    private val api: BudgetApi,
    private val json: Json,
) {
    suspend fun loadExpenseCategories(): BudgetResult<List<CategoryItem>> = execute {
        val response = api.getCategories(type = "EXPENSE")
        if (!response.isSuccessful) return@execute BudgetResult.Failure(parseFailure(response.code(), response.errorBody()?.string()))
        val list = response.body()?.data.orEmpty().map(CategoryDetailDto::toDomain)
        BudgetResult.Success(list)
    }

    suspend fun loadBudgets(
        query: String? = null,
        periodMonth: Int? = null,
        periodYear: Int? = null,
    ): BudgetResult<List<MonthlyBudgetItem>> = execute {
        val response = api.getBudgets(
            query = query?.trim()?.takeIf { it.isNotEmpty() },
            periodMonth = periodMonth,
            periodYear = periodYear,
        )
        if (!response.isSuccessful) return@execute BudgetResult.Failure(parseFailure(response.code(), response.errorBody()?.string()))
        val list = response.body()?.data.orEmpty().map(BudgetDto::toDomain)
        BudgetResult.Success(list)
    }

    suspend fun createBudget(request: BudgetMutationRequest): BudgetResult<MonthlyBudgetItem> = execute {
        val response = api.createBudget(request)
        if (!response.isSuccessful) return@execute BudgetResult.Failure(parseFailure(response.code(), response.errorBody()?.string()))
        val created = response.body()?.data?.toDomain()
            ?: return@execute BudgetResult.Failure(AuthFailure("INVALID_RESPONSE", "Respons anggaran tidak lengkap."))
        BudgetResult.Success(created)
    }

    suspend fun updateBudget(id: String, request: BudgetMutationRequest): BudgetResult<MonthlyBudgetItem> = execute {
        val response = api.updateBudget(id, request)
        if (!response.isSuccessful) return@execute BudgetResult.Failure(parseFailure(response.code(), response.errorBody()?.string()))
        val updated = response.body()?.data?.toDomain()
            ?: return@execute BudgetResult.Failure(AuthFailure("INVALID_RESPONSE", "Respons pembaruan anggaran tidak lengkap."))
        BudgetResult.Success(updated)
    }

    suspend fun deleteBudget(id: String): BudgetResult<String> = execute {
        val response = api.deleteBudget(id)
        if (!response.isSuccessful) return@execute BudgetResult.Failure(parseFailure(response.code(), response.errorBody()?.string()))
        BudgetResult.Success(id)
    }

    private suspend fun <T> execute(block: suspend () -> BudgetResult<T>): BudgetResult<T> = try {
        block()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: SocketTimeoutException) {
        BudgetResult.Failure(AuthFailure("NETWORK_TIMEOUT", "Koneksi ke server membutuhkan waktu terlalu lama. Silakan coba lagi."))
    } catch (_: IOException) {
        BudgetResult.Failure(AuthFailure("NETWORK_ERROR", "Tidak dapat terhubung ke server. Periksa koneksi internet Anda lalu coba lagi."))
    } catch (_: SerializationException) {
        BudgetResult.Failure(AuthFailure("INVALID_RESPONSE", "Format respons anggaran tidak dapat dibaca."))
    } catch (_: Exception) {
        BudgetResult.Failure(AuthFailure("UNEXPECTED_ERROR", "Terjadi kesalahan tak terduga. Silakan coba lagi."))
    }

    private fun parseFailure(statusCode: Int, rawBody: String?): AuthFailure {
        val apiError = rawBody?.let { runCatching { json.decodeFromString<ApiErrorPayload>(it).error }.getOrNull() }
        return AuthFailure(
            code = apiError?.code ?: "HTTP_$statusCode",
            message = apiError?.message ?: when (statusCode) {
                401 -> "Sesi berakhir. Silakan masuk kembali."
                403 -> "Fitur ini hanya tersedia untuk pengguna paket PRO."
                409 -> "Anggaran untuk kategori dan periode tersebut sudah ada."
                else -> "Permintaan anggaran gagal diproses."
            },
            fields = apiError?.fields.orEmpty(),
        )
    }
}

private fun CategoryDetailDto.toDomain() = CategoryItem(
    id = id,
    name = name,
    type = type,
    icon = icon,
    colorHex = colorHex,
    isDefault = userId == null,
)

private fun BudgetDto.toDomain() = MonthlyBudgetItem(
    id = id,
    categoryId = categoryId,
    categoryName = categoryName,
    categoryColorHex = categoryColorHex,
    periodMonth = periodMonth,
    periodYear = periodYear,
    limitAmount = limitAmount,
    warningPercent = alertRules.warningPercent,
    criticalPercent = alertRules.criticalPercent,
    spentAmount = spentAmount,
    remainingAmount = remainingAmount,
    usagePercent = usagePercent,
    alertStatus = alertStatus,
)
