package com.savers.app.data.local

import com.savers.app.data.remote.ApiClientFactory
import com.savers.app.data.remote.ApiEnvelope
import com.savers.app.data.remote.AuthSessionDto
import com.savers.app.data.remote.DashboardDto
import com.savers.app.data.remote.LogoutRequest
import com.savers.app.data.remote.LogoutResponse
import com.savers.app.data.remote.ProfileApi
import com.savers.app.data.remote.ProfileDto
import com.savers.app.data.remote.SwitchPlanRequest
import com.savers.app.data.remote.UpdateProfileRequest
import com.savers.app.data.repository.AuthUser
import com.savers.app.data.repository.ProfileRepository
import com.savers.app.data.repository.RecurringPlanItem
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger

class PendingRevocationTest {

    private class InMemoryPendingStorage : PendingRevocationStorage {
        private val mutex = Mutex()
        private val items = mutableListOf<PendingRevocationItem>()

        override suspend fun enqueue(refreshToken: String, expiresAtMillis: Long, nowMillis: Long) {
            mutex.withLock {
                if (items.any { it.refreshToken == refreshToken }) return@withLock
                items.add(
                    PendingRevocationItem(
                        id = UUID.randomUUID().toString(),
                        refreshToken = refreshToken,
                        expiresAtMillis = expiresAtMillis,
                        enqueuedAtMillis = nowMillis,
                    ),
                )
            }
        }

        override suspend fun listAll(): List<PendingRevocationItem> = mutex.withLock { items.toList() }

        override suspend fun removeByIds(ids: Set<String>) {
            mutex.withLock { items.removeAll { it.id in ids } }
        }

        override suspend fun clearAll() {
            mutex.withLock { items.clear() }
        }
    }

    private class FakeTokenStorage(
        var access: String? = "acc-1",
        var refresh: String? = "ref-1",
        var expiresAt: String? = "2026-12-27T00:00:00Z",
    ) : SecureTokenStorage {
        override suspend fun saveTokens(accessToken: String, refreshToken: String, refreshTokenExpiresAt: String?) {
            access = accessToken
            refresh = refreshToken
            expiresAt = refreshTokenExpiresAt
        }

        override suspend fun readAccessToken(): String? = access
        override suspend fun readRefreshToken(): String? = refresh
        override suspend fun readRefreshTokenExpiresAt(): String? = expiresAt
        override suspend fun clearTokens() {
            access = null
            refresh = null
            expiresAt = null
        }
    }

    private class FakeDashboardCache : DashboardCacheStorage {
        val clearCalls = AtomicInteger(0)
        override suspend fun save(user: AuthUser, dashboard: DashboardDto, cachedAtMillis: Long) = Unit
        override suspend fun readForUser(userId: String, activeRole: String): CachedDashboardSnapshot? = null
        override suspend fun readAnyValidSnapshot(): CachedDashboardSnapshot? = null
        override suspend fun clear() { clearCalls.incrementAndGet() }
    }

    private class FakeReminderScheduler : ReminderScheduler {
        val cancelCalls = AtomicInteger(0)
        override fun syncPlans(plans: List<RecurringPlanItem>, isPro: Boolean) = Unit
        override fun cancelAll() { cancelCalls.incrementAndGet() }
    }

    private fun fakeProfileApi(logoutHandler: suspend (LogoutRequest) -> Response<ApiEnvelope<LogoutResponse>>): ProfileApi =
        object : ProfileApi {
            override suspend fun getProfile(): Response<ApiEnvelope<ProfileDto>> = throw UnsupportedOperationException()
            override suspend fun updateProfile(request: UpdateProfileRequest): Response<ApiEnvelope<ProfileDto>> = throw UnsupportedOperationException()
            override suspend fun logout(request: LogoutRequest): Response<ApiEnvelope<LogoutResponse>> = logoutHandler(request)
            override suspend fun switchPlan(request: SwitchPlanRequest): Response<ApiEnvelope<AuthSessionDto>> = throw UnsupportedOperationException()
        }

    @Test
    fun onlineLogout200ClearsSessionWithoutEnqueueing() = runBlocking {
        val tokens = FakeTokenStorage()
        val cache = FakeDashboardCache()
        val reminders = FakeReminderScheduler()
        val queue = InMemoryPendingStorage()
        val scheduleCalls = AtomicInteger(0)
        val repo = ProfileRepository(
            api = fakeProfileApi { Response.success(ApiEnvelope(LogoutResponse(true))) },
            tokenStorage = tokens,
            reminderScheduler = reminders,
            json = ApiClientFactory.createJson(),
            dashboardCacheStorage = cache,
            pendingRevocationStorage = queue,
            pendingRevocationScheduler = PendingRevocationScheduler { scheduleCalls.incrementAndGet() },
        )

        repo.logout()

        assertNull(tokens.access)
        assertNull(tokens.refresh)
        assertEquals(1, cache.clearCalls.get())
        assertEquals(1, reminders.cancelCalls.get())
        assertTrue(queue.listAll().isEmpty())
        assertEquals(0, scheduleCalls.get())
    }

    @Test
    fun offlineOr5xxOr429LogoutEnqueuesSchedulesAndClearsActiveSessionImmediately() = runBlocking {
        for (mode in listOf("IO", "500", "429")) {
            val tokens = FakeTokenStorage(refresh = "ref-$mode")
            val cache = FakeDashboardCache()
            val reminders = FakeReminderScheduler()
            val queue = InMemoryPendingStorage()
            val scheduleCalls = AtomicInteger(0)
            val repo = ProfileRepository(
                api = fakeProfileApi {
                    when (mode) {
                        "IO" -> throw IOException("Offline")
                        "500" -> Response.error(500, "{}".toResponseBody())
                        else -> Response.error(429, "{}".toResponseBody())
                    }
                },
                tokenStorage = tokens,
                reminderScheduler = reminders,
                json = ApiClientFactory.createJson(),
                dashboardCacheStorage = cache,
                pendingRevocationStorage = queue,
                pendingRevocationScheduler = PendingRevocationScheduler { scheduleCalls.incrementAndGet() },
            )

            repo.logout()

            assertNull(tokens.access)
            assertNull(tokens.refresh)
            assertEquals(1, cache.clearCalls.get())
            assertEquals(1, reminders.cancelCalls.get())
            assertEquals(1, scheduleCalls.get())
            assertEquals(listOf("ref-$mode"), queue.listAll().map { it.refreshToken })
        }
    }

    @Test
    fun processorHandles200ExpiredMultipleItemsRetryAndIsolatesNewSession() = runBlocking {
        val now = 1_700_000_000_000L
        val queue = InMemoryPendingStorage()
        val activeTokens = FakeTokenStorage(access = "new-acc", refresh = "new-session-refresh")

        queue.enqueue("expired-token", expiresAtMillis = now - 1000L, nowMillis = now - 5000L)
        queue.enqueue("ok-token", expiresAtMillis = now + 60_000L, nowMillis = now)
        queue.enqueue("retry-token", expiresAtMillis = now + 60_000L, nowMillis = now)
        // Idempotent duplicate enqueue must not duplicate item
        queue.enqueue("ok-token", expiresAtMillis = now + 60_000L, nowMillis = now)
        assertEquals(3, queue.listAll().size)

        val calledTokens = mutableListOf<String>()
        val processor = PendingRevocationProcessor(
            storage = queue,
            executor = LogoutRevocationExecutor { token ->
                calledTokens.add(token)
                if (token == "ok-token") LogoutRevocationResult.TerminalSuccess else LogoutRevocationResult.TransientFailure
            },
            clockMillis = { now },
        )

        val outcome1 = processor.processPending()
        assertEquals(PendingRevocationOutcome.RETRY_NEEDED, outcome1)
        assertEquals(listOf("ok-token", "retry-token"), calledTokens)
        assertEquals(listOf("retry-token"), queue.listAll().map { it.refreshToken })
        // Active new session token must NEVER be touched
        assertEquals("new-session-refresh", activeTokens.refresh)

        // Next attempt succeeds -> queue becomes empty and returns COMPLETE
        val processor2 = PendingRevocationProcessor(
            storage = queue,
            executor = LogoutRevocationExecutor { LogoutRevocationResult.TerminalSuccess },
            clockMillis = { now },
        )
        assertEquals(PendingRevocationOutcome.COMPLETE, processor2.processPending())
        assertTrue(queue.listAll().isEmpty())
    }

    @Test
    fun concurrentProcessorCallsSerializeWithoutDuplicateRevocation() = runBlocking {
        val now = 1_700_000_000_000L
        val queue = InMemoryPendingStorage()
        queue.enqueue("single-token", expiresAtMillis = now + 60_000L, nowMillis = now)

        val revokeCalls = AtomicInteger(0)
        val processor = PendingRevocationProcessor(
            storage = queue,
            executor = LogoutRevocationExecutor {
                delay(50)
                revokeCalls.incrementAndGet()
                LogoutRevocationResult.TerminalSuccess
            },
            clockMillis = { now },
        )

        val results = listOf(
            async { processor.processPending() },
            async { processor.processPending() },
            async { processor.processPending() },
        ).awaitAll()

        assertEquals(1, revokeCalls.get())
        assertTrue(results.all { it == PendingRevocationOutcome.COMPLETE })
        assertTrue(queue.listAll().isEmpty())
    }
}
