package com.savers.app.data.remote

import com.savers.app.data.local.SecureTokenStorage
import okhttp3.Call
import okhttp3.Connection
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit

class AccessTokenInterceptorTest {

    private val fakeStorage = object : SecureTokenStorage {
        override suspend fun saveTokens(accessToken: String, refreshToken: String, refreshTokenExpiresAt: String?) = Unit
        override suspend fun readAccessToken(): String = "sample-jwt-token"
        override suspend fun readRefreshToken(): String? = null
        override suspend fun clearTokens() = Unit
    }

    @Test
    fun publicAuthPathsAreExcludedAndSwitchPlanIsAuthenticated() {
        assertTrue(AccessTokenInterceptor.isPublicAuthPath("/api/auth/login"))
        assertTrue(AccessTokenInterceptor.isPublicAuthPath("/api/auth/register"))
        assertTrue(AccessTokenInterceptor.isPublicAuthPath("/api/auth/refresh"))
        assertTrue(AccessTokenInterceptor.isPublicAuthPath("/api/auth/logout"))
        assertFalse(AccessTokenInterceptor.isPublicAuthPath("/api/auth/switch-plan"))
        assertFalse(AccessTokenInterceptor.isPublicAuthPath("/api/profile"))
    }

    @Test
    fun switchPlanReceivesBearerHeaderWhilePublicAuthEndpointsDoNot() {
        val interceptor = AccessTokenInterceptor(fakeStorage)

        val switchPlanReq = proceedWith(interceptor, "http://10.0.2.2:3000/api/auth/switch-plan")
        assertEquals("Bearer sample-jwt-token", switchPlanReq.header("Authorization"))

        val profileReq = proceedWith(interceptor, "http://10.0.2.2:3000/api/profile")
        assertEquals("Bearer sample-jwt-token", profileReq.header("Authorization"))

        listOf("login", "register", "refresh", "logout").forEach { path ->
            val publicReq = proceedWith(interceptor, "http://10.0.2.2:3000/api/auth/$path")
            assertNull("Expected no Authorization header for /api/auth/$path", publicReq.header("Authorization"))
        }
    }

    private fun proceedWith(interceptor: AccessTokenInterceptor, url: String): Request {
        var captured: Request? = null
        val initial = Request.Builder().url(url).build()
        val chain = object : Interceptor.Chain {
            override fun request(): Request = initial
            override fun proceed(request: Request): Response {
                captured = request
                return Response.Builder()
                    .request(request)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("{}".toResponseBody())
                    .build()
            }
            override fun connection(): Connection? = null
            override fun call(): Call = throw UnsupportedOperationException()
            override fun connectTimeoutMillis(): Int = 1000
            override fun withConnectTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
            override fun readTimeoutMillis(): Int = 1000
            override fun withReadTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
            override fun writeTimeoutMillis(): Int = 1000
            override fun withWriteTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
        }
        interceptor.intercept(chain)
        return requireNotNull(captured)
    }
}
