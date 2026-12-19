package com.savers.app.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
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
data class CategoryDto(
    @SerialName("id") val id: String,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("name") val name: String,
    @SerialName("type") val type: String,
    @SerialName("icon") val icon: String? = null,
    @SerialName("color_hex") val colorHex: String? = null,
)

@Serializable
data class SavingTargetDto(
    @SerialName("id") val id: String,
    @SerialName("category_id") val categoryId: String,
    @SerialName("category_name") val categoryName: String,
    @SerialName("title") val title: String,
    @SerialName("target_amount") val targetAmount: String,
    @SerialName("current_amount") val currentAmount: String,
    @SerialName("remaining_amount") val remainingAmount: String,
    @SerialName("progress_percentage") val progressPercentage: Double,
    @SerialName("deadline") val deadline: String,
    @SerialName("status") val status: String,
    @SerialName("custom_fields") val customFields: JsonObject = JsonObject(emptyMap()),
)

@Serializable
data class CreateTargetRequest(
    @SerialName("category_id") val categoryId: String,
    @SerialName("title") val title: String,
    @SerialName("target_amount") val targetAmount: String,
    @SerialName("deadline") val deadline: String,
    @SerialName("custom_fields") val customFields: Map<String, String> = emptyMap(),
)

@Serializable
data class UpdateTargetRequest(
    @SerialName("category_id") val categoryId: String,
    @SerialName("title") val title: String,
    @SerialName("target_amount") val targetAmount: String,
    @SerialName("deadline") val deadline: String,
    @SerialName("status") val status: String,
    @SerialName("custom_fields") val customFields: Map<String, String> = emptyMap(),
)

@Serializable
data class DeleteTargetResponse(
    @SerialName("id") val id: String,
    @SerialName("deleted") val deleted: Boolean,
)

interface TargetApi {
    @GET("categories")
    suspend fun getCategories(
        @Query("type") type: String = "SAVING",
        @Query("limit") limit: Int = 100,
    ): Response<ApiEnvelope<List<CategoryDto>>>

    @GET("targets")
    suspend fun getTargets(
        @Query("q") query: String? = null,
        @Query("status") status: String? = null,
        @Query("limit") limit: Int = 100,
    ): Response<ApiEnvelope<List<SavingTargetDto>>>

    @POST("targets")
    suspend fun createTarget(@Body request: CreateTargetRequest): Response<ApiEnvelope<SavingTargetDto>>

    @PUT("targets/{id}")
    suspend fun updateTarget(
        @Path("id") id: String,
        @Body request: UpdateTargetRequest,
    ): Response<ApiEnvelope<SavingTargetDto>>

    @DELETE("targets/{id}")
    suspend fun deleteTarget(@Path("id") id: String): Response<ApiEnvelope<DeleteTargetResponse>>
}
