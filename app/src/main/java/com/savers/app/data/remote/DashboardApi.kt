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
