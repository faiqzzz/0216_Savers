package com.savers.app.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

@Serializable
data class ReportSummaryMetricsDto(
    @SerialName("income_total") val incomeTotal: String,
    @SerialName("expense_total") val expenseTotal: String,
    @SerialName("net_cash_flow") val netCashFlow: String,
    @SerialName("deposit_total") val depositTotal: String,
)

@Serializable
data class ReportTransactionDto(
    @SerialName("id") val id: String,
    @SerialName("type") val type: String,
    @SerialName("amount") val amount: String,
    @SerialName("category_id") val categoryId: String,
    @SerialName("category_name") val categoryName: String = "",
    @SerialName("target_id") val targetId: String? = null,
    @SerialName("target_title") val targetTitle: String? = null,
    @SerialName("note") val note: String? = null,
    @SerialName("transaction_date") val transactionDate: String,
    @SerialName("created_at") val createdAt: String,
)

@Serializable
data class ReportTargetBalanceDto(
    @SerialName("target_id") val targetId: String,
    @SerialName("title") val title: String,
    @SerialName("balance") val balance: String,
    @SerialName("target_amount") val targetAmount: String,
    @SerialName("status") val status: String,
)

@Serializable
data class ReportSummaryDto(
    @SerialName("from") val from: String,
    @SerialName("to") val to: String,
    @SerialName("timezone") val timezone: String,
    @SerialName("summary") val summary: ReportSummaryMetricsDto,
    @SerialName("transactions") val transactions: List<ReportTransactionDto> = emptyList(),
    @SerialName("target_balances_as_of_to") val targetBalancesAsOfTo: List<ReportTargetBalanceDto> = emptyList(),
)

interface ReportApi {
    @GET("reports/summary")
    suspend fun getReportSummary(
        @Query("from") from: String,
        @Query("to") to: String,
        @Query("format") format: String,
    ): Response<ApiEnvelope<ReportSummaryDto>>
}
