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
        if (isPublicAuthPath(request.url.encodedPath)) return chain.proceed(request)

        val accessToken = runBlocking(Dispatchers.IO) { tokenStorage.readAccessToken() }
        val authenticatedRequest = if (accessToken.isNullOrBlank()) {
            request
        } else {
            request.newBuilder().header("Authorization", "Bearer $accessToken").build()
        }
        return chain.proceed(authenticatedRequest)
    }

    internal companion object {
        private val PUBLIC_AUTH_SUFFIXES = listOf(
            "/auth/login",
            "/auth/register",
            "/auth/refresh",
            "/auth/logout",
        )

        fun isPublicAuthPath(encodedPath: String): Boolean {
            val normalized = encodedPath.trimEnd('/')
            return PUBLIC_AUTH_SUFFIXES.any { normalized.endsWith(it) }
        }
    }
}
