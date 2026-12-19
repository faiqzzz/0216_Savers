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
data class CategoryDetailDto(
    @SerialName("id") val id: String,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("name") val name: String,
    @SerialName("type") val type: String,
    @SerialName("icon") val icon: String? = null,
    @SerialName("color_hex") val colorHex: String? = null,
    @SerialName("metadata") val metadata: JsonObject = JsonObject(emptyMap()),
)

@Serializable
data class CategoryMutationRequest(
    @SerialName("name") val name: String,
    @SerialName("type") val type: String,
    @SerialName("icon") val icon: String? = null,
    @SerialName("color_hex") val colorHex: String? = null,
    @SerialName("metadata") val metadata: Map<String, String> = emptyMap(),
)

@Serializable
data class DeleteCategoryResponse(
    @SerialName("id") val id: String,
    @SerialName("deleted") val deleted: Boolean,
)

interface CategoryApi {
    @GET("categories")
    suspend fun getCategories(
        @Query("q") query: String? = null,
        @Query("type") type: String? = null,
        @Query("limit") limit: Int = 100,
    ): Response<ApiEnvelope<List<CategoryDetailDto>>>

    @POST("categories")
    suspend fun createCategory(
        @Body request: CategoryMutationRequest,
    ): Response<ApiEnvelope<CategoryDetailDto>>

    @PUT("categories/{id}")
    suspend fun updateCategory(
        @Path("id") id: String,
        @Body request: CategoryMutationRequest,
    ): Response<ApiEnvelope<CategoryDetailDto>>

    @DELETE("categories/{id}")
    suspend fun deleteCategory(
        @Path("id") id: String,
    ): Response<ApiEnvelope<DeleteCategoryResponse>>
}
