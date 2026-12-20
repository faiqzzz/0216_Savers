package com.savers.app.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

@Serializable
data class BudgetAlertRulesDto(
    @SerialName("warning_percent") val warningPercent: Double = 80.0,
    @SerialName("critical_percent") val criticalPercent: Double = 100.0,
)

@Serializable
data class BudgetAlertRulesInputDto(
    @SerialName("warning_percent") val warningPercent: Double,
    @SerialName("critical_percent") val criticalPercent: Double,
)

@Serializable
data class BudgetDto(
    @SerialName("id") val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("category_id") val categoryId: String,
    @SerialName("category_name") val categoryName: String = "",
    @SerialName("category_color_hex") val categoryColorHex: String? = null,
    @SerialName("period_month") val periodMonth: Int,
    @SerialName("period_year") val periodYear: Int,
    @SerialName("limit_amount") val limitAmount: String,
    @SerialName("alert_rules") val alertRules: BudgetAlertRulesDto = BudgetAlertRulesDto(),
    @SerialName("created_at") val createdAt: String,
    @SerialName("spent_amount") val spentAmount: String = "0.00",
    @SerialName("remaining_amount") val remainingAmount: String = "0.00",
    @SerialName("usage_percent") val usagePercent: Double = 0.0,
    @SerialName("alert_status") val alertStatus: String = "NORMAL",
)

@Serializable
data class BudgetMutationRequest(
    @SerialName("category_id") val categoryId: String,
    @SerialName("period_month") val periodMonth: Int,
    @SerialName("period_year") val periodYear: Int,
    @SerialName("limit_amount") val limitAmount: String,
    @SerialName("alert_rules") val alertRules: BudgetAlertRulesInputDto,
)

@Serializable
data class BudgetDeleteResponse(
    @SerialName("id") val id: String,
    @SerialName("deleted") val deleted: Boolean,
)

interface BudgetApi {
    @GET("categories")
    suspend fun getCategories(
        @Query("type") type: String = "EXPENSE",
        @Query("limit") limit: Int = 100,
    ): Response<ApiEnvelope<List<CategoryDetailDto>>>

    @GET("budgets")
    suspend fun getBudgets(
        @Query("q") query: String? = null,
        @Query("category_id") categoryId: String? = null,
        @Query("period_month") periodMonth: Int? = null,
        @Query("period_year") periodYear: Int? = null,
        @Query("limit") limit: Int = 100,
        @Query("offset") offset: Int = 0,
    ): Response<ApiEnvelope<List<BudgetDto>>>

    @POST("budgets")
    suspend fun createBudget(
        @Body request: BudgetMutationRequest,
    ): Response<ApiEnvelope<BudgetDto>>

    @PUT("budgets/{id}")
    suspend fun updateBudget(
        @Path("id") id: String,
        @Body request: BudgetMutationRequest,
    ): Response<ApiEnvelope<BudgetDto>>

    @DELETE("budgets/{id}")
    suspend fun deleteBudget(
        @Path("id") id: String,
    ): Response<ApiEnvelope<BudgetDeleteResponse>>
}
