package com.savers.app.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.GET

@Serializable
data class DashboardDto(
    @SerialName("as_of") val asOf: String,
    @SerialName("timezone") val timezone: String,
    @SerialName("savings_total") val savingsTotal: String,
    @SerialName("monthly_deposit_total") val monthlyDepositTotal: String,
    @SerialName("monthly_income_total") val monthlyIncomeTotal: String,
    @SerialName("monthly_expense_total") val monthlyExpenseTotal: String,
    @SerialName("monthly_net_cash_flow") val monthlyNetCashFlow: String,
    @SerialName("priority_target") val priorityTarget: PriorityTargetDto? = null,
    @SerialName("budget_summary") val budgetSummary: DashboardBudgetSummaryDto? = null,
)

@Serializable
data class DashboardBudgetSummaryDto(
    @SerialName("period_month") val periodMonth: Int,
    @SerialName("period_year") val periodYear: Int,
    @SerialName("budget_count") val budgetCount: Int,
    @SerialName("total_limit") val totalLimit: String,
    @SerialName("total_spent") val totalSpent: String,
    @SerialName("total_remaining") val totalRemaining: String,
    @SerialName("usage_percent") val usagePercent: Double,
    @SerialName("warning_count") val warningCount: Int,
    @SerialName("critical_count") val criticalCount: Int,
    @SerialName("items") val items: List<DashboardBudgetItemDto> = emptyList(),
)

@Serializable
data class DashboardBudgetItemDto(
    @SerialName("id") val id: String,
    @SerialName("category_id") val categoryId: String,
    @SerialName("category_name") val categoryName: String,
    @SerialName("category_color_hex") val categoryColorHex: String? = null,
    @SerialName("limit_amount") val limitAmount: String,
    @SerialName("spent_amount") val spentAmount: String,
    @SerialName("remaining_amount") val remainingAmount: String,
    @SerialName("usage_percent") val usagePercent: Double,
    @SerialName("alert_status") val alertStatus: String,
)

@Serializable
data class PriorityTargetDto(
    @SerialName("id") val id: String,
    @SerialName("title") val title: String,
    @SerialName("current_amount") val currentAmount: String,
    @SerialName("target_amount") val targetAmount: String,
    @SerialName("progress_percentage") val progressPercentage: Double,
    @SerialName("deadline") val deadline: String,
    @SerialName("status") val status: String,
)

interface DashboardApi {
    @GET("dashboard")
    suspend fun getDashboard(): Response<ApiEnvelope<DashboardDto>>
}
