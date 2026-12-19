package com.savers.app.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST

@Serializable
data class ProfileDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("email") val email: String,
    @SerialName("role") val role: String,
    @SerialName("preferences") val preferences: JsonObject = JsonObject(emptyMap()),
)

@Serializable
data class UpdateProfileRequest(
    @SerialName("name") val name: String,
    @SerialName("preferences") val preferences: Map<String, String> = emptyMap(),
)

@Serializable
data class LogoutRequest(
    @SerialName("refresh_token") val refreshToken: String,
)

@Serializable
data class LogoutResponse(
    @SerialName("logged_out") val loggedOut: Boolean = true,
)

@Serializable
data class SwitchPlanRequest(
    @SerialName("target_role") val targetRole: String,
)

interface ProfileApi {
    @GET("profile")
    suspend fun getProfile(): Response<ApiEnvelope<ProfileDto>>

    @PATCH("profile")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequest,
    ): Response<ApiEnvelope<ProfileDto>>

    @POST("auth/logout")
    suspend fun logout(
        @Body request: LogoutRequest,
    ): Response<ApiEnvelope<LogoutResponse>>

    @POST("auth/switch-plan")
    suspend fun switchPlan(
        @Body request: SwitchPlanRequest,
    ): Response<ApiEnvelope<AuthSessionDto>>
}
