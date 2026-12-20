package com.savers.app.data.remote

import com.savers.app.data.local.ReminderScheduler
import com.savers.app.data.local.SecureTokenStorage
import com.savers.app.data.repository.RecurringPlanItem
import com.savers.app.data.repository.SessionManager
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

class TokenRefreshCoordinatorTest {

    private class InMemoryTokenStorage(
        @Volatile var access: String? = null,
        @Volatile var refresh: String? = null,
    ) : SecureTokenStorage {
        override suspend fun saveTokens(accessToken: String, refreshToken: String, refreshTokenExpiresAt: String?) {
            access = accessToken
            refresh = refreshToken
        }

        override suspend fun readAccessToken(): String? = access
        override suspend fun readRefreshToken(): String? = refresh
        override suspend fun clearTokens() {
            access = null
            refresh = null
        }
    }

    private class FakeReminderScheduler : ReminderScheduler {
        val cancelCalls = AtomicInteger(0)
        override fun syncPlans(plans: List<RecurringPlanItem>, isPro: Boolean) = Unit
        override fun cancelAll() {
            cancelCalls.incrementAndGet()
        }
    }

    private fun build401Response(
        url: String,
        bearerToken: String? = "expired-access",
        retryHeader: String? = null,
        prior: Response? = null,
    ): Response {
        val reqBuilder = Request.Builder().url(url)
        if (bearerToken != null) reqBuilder.header("Authorization", "Bearer $bearerToken")
        if (retryHeader != null) reqBuilder.header(TokenRefreshAuthenticator.RETRY_HEADER, retryHeader)
        val req = reqBuilder.build()
        return Response.Builder()
            .request(req)
            .protocol(Protocol.HTTP_1_1)
            .code(401)
            .message("Unauthorized")
            .priorResponse(prior)
            .body("{}".toResponseBody())
            .build()
    }

    @Test
    fun expiredAccessTokenRefreshesOnceSavesRotatedTokensAndUpdatesSessionRole() {
        val storage = InMemoryTokenStorage(access = "old-access", refresh = "old-refresh")
        val sessionManager = SessionManager()
        val refreshCalls = AtomicInteger(0)
        val executor = RefreshAuthExecutor { rt ->
            refreshCalls.incrementAndGet()
            assertEquals("old-refresh", rt)
            RefreshCallResult.Success(
                AuthSessionDto(
                    accessToken = "new-access",
                    accessTokenExpiresIn = 900,
                    refreshToken = "new-refresh",
                    refreshTokenExpiresAt = "2026-12-27T00:00:00Z",
                    user = AuthUserDto("u1", "Ridho", "ridho@example.com", "PRO"),
                ),
            )
        }
        val coordinator = TokenRefreshCoordinator(storage, executor, sessionManager)
        val authenticator = TokenRefreshAuthenticator(coordinator)

        val retried = authenticator.authenticate(null, build401Response("http://10.0.2.2:3000/api/dashboard", "old-access"))
        assertNotNull(retried)
        assertEquals("Bearer new-access", retried?.header("Authorization"))
        assertEquals("1", retried?.header(TokenRefreshAuthenticator.RETRY_HEADER))
        assertEquals(1, refreshCalls.get())
        assertEquals("new-access", storage.access)
        assertEquals("new-refresh", storage.refresh)
        assertEquals("PRO", sessionManager.currentUser.value?.role)
    }

    @Test
    fun concurrentRequestsWithSameExpiredTokenTriggerOnlyOneRefreshCall() {
        val storage = InMemoryTokenStorage(access = "expired-token", refresh = "refresh-1")
        val refreshCalls = AtomicInteger(0)
        val executor = RefreshAuthExecutor {
            Thread.sleep(60)
            refreshCalls.incrementAndGet()
            RefreshCallResult.Success(
                AuthSessionDto(
                    accessToken = "fresh-token",
                    accessTokenExpiresIn = 900,
                    refreshToken = "refresh-2",
                    refreshTokenExpiresAt = "2026-12-27T00:00:00Z",
                    user = AuthUserDto("u1", "Ridho", "ridho@example.com", "STANDARD"),
                ),
            )
        }
        val coordinator = TokenRefreshCoordinator(storage, executor)
        val threadCount = 6
        val pool = Executors.newFixedThreadPool(threadCount)
        val startGate = CountDownLatch(1)
        val doneGate = CountDownLatch(threadCount)
        val outcomes = mutableListOf<RefreshOutcome>()

        repeat(threadCount) {
            pool.execute {
                startGate.await()
                val res = coordinator.refreshIfNeeded("expired-token")
                synchronized(outcomes) { outcomes.add(res) }
                doneGate.countDown()
            }
        }
        startGate.countDown()
        doneGate.await()
        pool.shutdown()

        assertEquals(1, refreshCalls.get())
        assertEquals(threadCount, outcomes.size)
        assertTrue(outcomes.all { it is RefreshOutcome.Refreshed && it.accessToken == "fresh-token" })
    }

    @Test
    fun failedOrReplayRefreshClearsTokensCancelsRemindersAndNotifiesSessionManager() {
        val storage = InMemoryTokenStorage(access = "expired-token", refresh = "replayed-refresh")
        val sessionManager = SessionManager()
        val reminders = FakeReminderScheduler()
        val executor = RefreshAuthExecutor {
            RefreshCallResult.Unauthorized("REFRESH_TOKEN_INVALID", "Refresh token tidak valid.")
        }
        val coordinator = TokenRefreshCoordinator(storage, executor, sessionManager, reminders)
        val authenticator = TokenRefreshAuthenticator(coordinator)

        val retried = authenticator.authenticate(null, build401Response("http://10.0.2.2:3000/api/profile", "expired-token"))
        assertNull(retried)
        assertNull(storage.access)
        assertNull(storage.refresh)
        assertEquals(1, reminders.cancelCalls.get())
        assertNull(sessionManager.currentUser.value)
        assertNotNull(sessionManager.sessionNotice.value)
    }

    @Test
    fun retryIsCappedAtOneAttemptAndPublicAuthEndpointsAreExcluded() {
        val storage = InMemoryTokenStorage(access = "expired-token", refresh = "refresh-1")
        val refreshCalls = AtomicInteger(0)
        val executor = RefreshAuthExecutor {
            refreshCalls.incrementAndGet()
            RefreshCallResult.Success(
                AuthSessionDto(
                    accessToken = "new-access",
                    accessTokenExpiresIn = 900,
                    refreshToken = "refresh-2",
                    refreshTokenExpiresAt = "2026-12-27T00:00:00Z",
                    user = AuthUserDto("u1", "Ridho", "ridho@example.com", "STANDARD"),
                ),
            )
        }
        val authenticator = TokenRefreshAuthenticator(TokenRefreshCoordinator(storage, executor))

        // Public endpoints must NEVER trigger refresh
        listOf("login", "register", "refresh", "logout").forEach { path ->
            val res = authenticator.authenticate(null, build401Response("http://10.0.2.2:3000/api/auth/$path"))
            assertNull(res)
        }
        assertEquals(0, refreshCalls.get())

        // Already retried request must NOT trigger a second retry
        val alreadyRetried = build401Response(
            url = "http://10.0.2.2:3000/api/dashboard",
            bearerToken = "new-access",
            retryHeader = "1",
        )
        assertNull(authenticator.authenticate(null, alreadyRetried))
        assertEquals(0, refreshCalls.get())

        // switch-plan IS authenticated and eligible for refresh
        val switchPlanRetry = authenticator.authenticate(
            null,
            build401Response("http://10.0.2.2:3000/api/auth/switch-plan", "expired-token"),
        )
        assertNotNull(switchPlanRetry)
        assertEquals("Bearer new-access", switchPlanRetry?.header("Authorization"))
        assertEquals(1, refreshCalls.get())
    }
}
