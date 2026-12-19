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
data class TransactionDto(
    @SerialName("id") val id: String,
    @SerialName("target_id") val targetId: String? = null,
    @SerialName("target_title") val targetTitle: String? = null,
    @SerialName("category_id") val categoryId: String,
    @SerialName("category_name") val categoryName: String,
    @SerialName("category_type") val categoryType: String,
    @SerialName("type") val type: String,
    @SerialName("amount") val amount: String,
    @SerialName("note") val note: String? = null,
    @SerialName("transaction_date") val transactionDate: String,
    @SerialName("extra_attributes") val extraAttributes: JsonObject = JsonObject(emptyMap()),
)

@Serializable
data class CreateTransactionRequest(
    @SerialName("id") val id: String? = null,
    @SerialName("type") val type: String,
    @SerialName("target_id") val targetId: String? = null,
    @SerialName("category_id") val categoryId: String,
    @SerialName("amount") val amount: String,
    @SerialName("note") val note: String? = null,
    @SerialName("transaction_date") val transactionDate: String? = null,
    @SerialName("extra_attributes") val extraAttributes: Map<String, String> = emptyMap(),
)

@Serializable
data class UpdateTransactionRequest(
    @SerialName("type") val type: String,
    @SerialName("target_id") val targetId: String? = null,
    @SerialName("category_id") val categoryId: String,
    @SerialName("amount") val amount: String,
    @SerialName("note") val note: String? = null,
    @SerialName("transaction_date") val transactionDate: String? = null,
    @SerialName("extra_attributes") val extraAttributes: Map<String, String> = emptyMap(),
)

@Serializable
data class DeleteTransactionResponse(
    @SerialName("id") val id: String,
    @SerialName("deleted") val deleted: Boolean,
)

interface TransactionApi {
    @GET("categories")
    suspend fun getAllCategories(
        @Query("limit") limit: Int = 100,
    ): Response<ApiEnvelope<List<CategoryDto>>>

    @GET("targets")
    suspend fun getTargets(
        @Query("limit") limit: Int = 100,
    ): Response<ApiEnvelope<List<SavingTargetDto>>>

    @GET("transactions")
    suspend fun getTransactions(
        @Query("q") query: String? = null,
        @Query("type") type: String? = null,
        @Query("limit") limit: Int = 100,
    ): Response<ApiEnvelope<List<TransactionDto>>>

    @POST("transactions")
    suspend fun createTransaction(
        @Body request: CreateTransactionRequest,
    ): Response<ApiEnvelope<TransactionDto>>

    @PUT("transactions/{id}")
    suspend fun updateTransaction(
        @Path("id") id: String,
        @Body request: UpdateTransactionRequest,
    ): Response<ApiEnvelope<TransactionDto>>

    @DELETE("transactions/{id}")
    suspend fun deleteTransaction(
        @Path("id") id: String,
    ): Response<ApiEnvelope<DeleteTransactionResponse>>
}
