package com.savers.app.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ApiEnvelope<T>(
    @SerialName("data") val data: T,
)

@Serializable
data class ApiErrorPayload(
    @SerialName("error") val error: ApiErrorBody,
)

@Serializable
data class ApiErrorBody(
    @SerialName("code") val code: String,
    @SerialName("message") val message: String,
    @SerialName("fields") val fields: Map<String, String> = emptyMap(),
)

@Serializable
data class PaginationMeta(
    @SerialName("count") val count: Int,
    @SerialName("limit") val limit: Int,
    @SerialName("offset") val offset: Int,
    @SerialName("total_count") val totalCount: Int,
)
