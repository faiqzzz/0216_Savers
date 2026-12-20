package com.savers.app.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

@Serializable
data class RecurringPlanDto(
    @SerialName("id") val id: String,
    @SerialName("target_id") val targetId: String,
    @SerialName("target_title") val targetTitle: String,
    @SerialName("target_status") val targetStatus: String,
    @SerialName("target_category_id") val targetCategoryId: String,
    @SerialName("title") val title: String,
    @SerialName("amount") val amount: String,
    @SerialName("frequency") val frequency: String,
    @SerialName("next_run_date") val nextRunDate: String,
    @SerialName("is_active") val isActive: Boolean,
    @SerialName("schedule_config") val scheduleConfig: JsonObject = JsonObject(emptyMap()),
)

@Serializable
data class RecurringPlanMutationRequest(
    @SerialName("target_id") val targetId: String,
    @SerialName("title") val title: String,
    @SerialName("amount") val amount: String,
    @SerialName("frequency") val frequency: String,
    @SerialName("next_run_date") val nextRunDate: String,
    @SerialName("is_active") val isActive: Boolean,
    @SerialName("schedule_config") val scheduleConfig: Map<String, JsonElement> = emptyMap(),
)

@Serializable
data class DeleteRecurringPlanResponse(
    @SerialName("id") val id: String,
    @SerialName("deleted") val deleted: Boolean,
)

@Serializable
data class ConfirmRecurringDepositRequest(
    @SerialName("id") val id: String,
    @SerialName("type") val type: String,
    @SerialName("target_id") val targetId: String,
    @SerialName("category_id") val categoryId: String,
    @SerialName("recurring_plan_id") val recurringPlanId: String,
    @SerialName("amount") val amount: String,
    @SerialName("transaction_date") val transactionDate: String,
    @SerialName("note") val note: String,
)

interface RecurringPlanApi {
    @GET("recurring-plans")
    suspend fun getRecurringPlans(
        @Query("q") query: String? = null,
        @Query("frequency") frequency: String? = null,
        @Query("is_active") isActive: Boolean? = null,
        @Query("limit") limit: Int = 100,
    ): Response<ApiEnvelope<List<RecurringPlanDto>>>

    @POST("recurring-plans")
    suspend fun createRecurringPlan(
        @Body request: RecurringPlanMutationRequest,
    ): Response<ApiEnvelope<RecurringPlanDto>>

    @PUT("recurring-plans/{id}")
    suspend fun updateRecurringPlan(
        @Path("id") id: String,
        @Body request: RecurringPlanMutationRequest,
    ): Response<ApiEnvelope<RecurringPlanDto>>

    @DELETE("recurring-plans/{id}")
    suspend fun deleteRecurringPlan(
        @Path("id") id: String,
    ): Response<ApiEnvelope<DeleteRecurringPlanResponse>>

    @GET("targets")
    suspend fun getTargets(
        @Query("limit") limit: Int = 100,
    ): Response<ApiEnvelope<List<SavingTargetDto>>>

    @POST("transactions")
    suspend fun confirmRecurringDeposit(
        @Body request: ConfirmRecurringDepositRequest,
    ): Response<ApiEnvelope<TransactionDto>>
}
