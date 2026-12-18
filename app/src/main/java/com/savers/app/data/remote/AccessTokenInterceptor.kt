package com.savers.app.data.remote

import com.savers.app.data.local.SecureTokenStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/** Menambahkan Bearer access token untuk endpoint terautentikasi tanpa memblokir thread UI. */
class AccessTokenInterceptor(
    private val tokenStorage: SecureTokenStorage,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.url.encodedPath.contains("/auth/")) return chain.proceed(request)

        val accessToken = runBlocking(Dispatchers.IO) { tokenStorage.readAccessToken() }
        val authenticatedRequest = if (accessToken.isNullOrBlank()) {
            request
        } else {
            request.newBuilder().header("Authorization", "Bearer $accessToken").build()
        }
        return chain.proceed(authenticatedRequest)
    }
}
