package com.savers.app.data.remote

import com.savers.app.data.local.SecureTokenStorage
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

object ApiClientFactory {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    @OptIn(ExperimentalSerializationApi::class)
    fun createJson(): Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = false
    }

    fun createPlainOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    fun createOkHttpClient(
        tokenStorage: SecureTokenStorage? = null,
        authenticator: Authenticator? = null,
    ): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
        if (tokenStorage != null) builder.addInterceptor(AccessTokenInterceptor(tokenStorage))
        if (authenticator != null) builder.authenticator(authenticator)
        return builder.build()
    }

    fun createRetrofit(baseUrl: String, okHttpClient: OkHttpClient, json: Json): Retrofit {
        val normalizedBaseUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        return Retrofit.Builder()
            .baseUrl(normalizedBaseUrl)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(jsonMediaType))
            .build()
    }
}
