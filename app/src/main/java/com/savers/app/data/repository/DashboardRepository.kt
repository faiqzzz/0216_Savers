package com.savers.app.data.repository

import com.savers.app.data.remote.ApiEnvelope
import com.savers.app.data.remote.ApiErrorPayload
import com.savers.app.data.remote.DashboardApi
import com.savers.app.data.remote.DashboardDto
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import retrofit2.Response
import java.io.IOException

data class DashboardSummary(
    val asOf: String,
    val timezone: String,
    val savingsTotal: String,
    val monthlyDepositTotal: String,
    val monthlyIncomeTotal: String,
    val monthlyExpenseTotal: String,
    val monthlyNetCashFlow: String,
    val priorityTarget: PriorityTarget?,
    val budgetSummary: DashboardBudgetSummary? = null,
)

data class DashboardBudgetSummary(
    val periodMonth: Int,
    val periodYear: Int,
    val budgetCount: Int,
    val totalLimit: String,
    val totalSpent: String,
    val totalRemaining: String,
    val usagePercent: Double,
    val warningCount: Int,
    val criticalCount: Int,
    val items: List<DashboardBudgetItem>,
)

data class DashboardBudgetItem(
    val id: String,
    val categoryId: String,
    val categoryName: String,
    val categoryColorHex: String?,
    val limitAmount: String,
    val spentAmount: String,
    val remainingAmount: String,
    val usagePercent: Double,
    val alertStatus: String,
)

data class PriorityTarget(
    val id: String,
    val title: String,
    val currentAmount: String,
    val targetAmount: String,
    val progressPercentage: Float,
    val deadline: String,
    val status: String,
)

sealed interface DashboardResult {
    data class Success(val summary: DashboardSummary) : DashboardResult
    data class Failure(val error: AuthFailure, val requiresLogin: Boolean = false) : DashboardResult
}

class DashboardRepository(
    private val api: DashboardApi,
    private val json: Json,
) {
    suspend fun load(): DashboardResult {
        return try {
            val response = api.getDashboard()
            if (!response.isSuccessful) {
                val failure = parseFailure(response.code(), response.errorBody()?.string())
                return DashboardResult.Failure(failure, requiresLogin = response.code() == 401)
            }
            val dto = response.body()?.data
                ?: return DashboardResult.Failure(AuthFailure("INVALID_RESPONSE", "Respons dashboard tidak lengkap."))
            DashboardResult.Success(dto.toSummary())
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: IOException) {
            DashboardResult.Failure(
                AuthFailure("NETWORK_ERROR", "Dashboard gagal dimuat. Periksa koneksi dan coba lagi."),
            )
        } catch (_: SerializationException) {
            DashboardResult.Failure(
                AuthFailure("INVALID_RESPONSE", "Format data dashboard tidak dapat dibaca."),
            )
        } catch (_: Exception) {
            DashboardResult.Failure(AuthFailure("UNEXPECTED_ERROR", "Terjadi kesalahan saat memuat dashboard."))
        }
    }

    private fun parseFailure(statusCode: Int, rawBody: String?): AuthFailure {
        val apiError = rawBody?.let {
            runCatching { json.decodeFromString<ApiErrorPayload>(it).error }.getOrNull()
        }
        return AuthFailure(
            code = apiError?.code ?: "HTTP_$statusCode",
            message = apiError?.message ?: if (statusCode == 401) {
                "Sesi berakhir. Silakan masuk kembali."
            } else {
                "Dashboard gagal dimuat. Coba lagi nanti."
            },
            fields = apiError?.fields.orEmpty(),
        )
    }

    private fun DashboardDto.toSummary() = DashboardSummary(
        asOf = asOf,
        timezone = timezone,
        savingsTotal = savingsTotal,
        monthlyDepositTotal = monthlyDepositTotal,
        monthlyIncomeTotal = monthlyIncomeTotal,
        monthlyExpenseTotal = monthlyExpenseTotal,
        monthlyNetCashFlow = monthlyNetCashFlow,
        priorityTarget = priorityTarget?.let {
            PriorityTarget(
                id = it.id,
                title = it.title,
                currentAmount = it.currentAmount,
                targetAmount = it.targetAmount,
                progressPercentage = it.progressPercentage.toFloat().coerceIn(0f, 100f),
                deadline = it.deadline,
                status = it.status,
            )
        },
        budgetSummary = budgetSummary?.let { bs ->
            DashboardBudgetSummary(
                periodMonth = bs.periodMonth,
                periodYear = bs.periodYear,
                budgetCount = bs.budgetCount,
                totalLimit = bs.totalLimit,
                totalSpent = bs.totalSpent,
                totalRemaining = bs.totalRemaining,
                usagePercent = bs.usagePercent,
                warningCount = bs.warningCount,
                criticalCount = bs.criticalCount,
                items = bs.items.map { item ->
                    DashboardBudgetItem(
                        id = item.id,
                        categoryId = item.categoryId,
                        categoryName = item.categoryName,
                        categoryColorHex = item.categoryColorHex,
                        limitAmount = item.limitAmount,
                        spentAmount = item.spentAmount,
                        remainingAmount = item.remainingAmount,
                        usagePercent = item.usagePercent,
                        alertStatus = item.alertStatus,
                    )
                },
            )
        },
    )
}
