package com.savers.app.data.local

import com.savers.app.data.remote.ApiClientFactory
import com.savers.app.data.remote.ApiEnvelope
import com.savers.app.data.remote.DashboardApi
import com.savers.app.data.remote.DashboardBudgetItemDto
import com.savers.app.data.remote.DashboardBudgetSummaryDto
import com.savers.app.data.remote.DashboardDto
import com.savers.app.data.remote.PriorityTargetDto
import com.savers.app.data.repository.AuthUser
import com.savers.app.data.repository.DashboardRepository
import com.savers.app.data.repository.DashboardResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import retrofit2.Response
import java.io.File
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Unit test JVM untuk [FileDashboardCacheStorage] dan fallback offline [DashboardRepository].
 * Catatan batas pengujian: memakai implementasi AES-256-GCM JVM in-memory sebagai fake [TokenCrypto],
 * bukan Android Keystore perangkat asli (pengujian Keystore asli dilakukan di emulator/perangkat).
 */
class DashboardOfflineCacheTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val json = ApiClientFactory.createJson()

    private class JvmAesGcmTestCrypto(
        private val key: SecretKey = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey(),
        var failDecrypt: Boolean = false,
    ) : TokenCrypto {
        private val rng = SecureRandom()

        override fun encrypt(plainText: String): String {
            val iv = ByteArray(12).also { rng.nextBytes(it) }
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
            val encrypted = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
            val combined = ByteArray(iv.size + encrypted.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(encrypted, 0, combined, iv.size, encrypted.size)
            return Base64.getEncoder().encodeToString(combined)
        }

        override fun decrypt(cipherTextBase64: String): String? {
            if (failDecrypt) return null
            return runCatching {
                val combined = Base64.getDecoder().decode(cipherTextBase64)
                if (combined.size <= 12) return null
                val iv = combined.copyOfRange(0, 12)
                val body = combined.copyOfRange(12, combined.size)
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
                String(cipher.doFinal(body), StandardCharsets.UTF_8)
            }.getOrNull()
        }
    }

    private fun sampleProDashboard(savingsTotal: String = "1500000.00") = DashboardDto(
        asOf = "2026-12-20",
        timezone = "Asia/Jakarta",
        savingsTotal = savingsTotal,
        monthlyDepositTotal = "250000.00",
        monthlyIncomeTotal = "5000000.00",
        monthlyExpenseTotal = "800000.00",
        monthlyNetCashFlow = "4200000.00",
        priorityTarget = PriorityTargetDto(
            id = "t-1",
            title = "Dana Darurat",
            currentAmount = savingsTotal,
            targetAmount = "5000000.00",
            progressPercentage = 30.0,
            deadline = "2027-12-31",
            status = "ACTIVE",
        ),
        budgetSummary = DashboardBudgetSummaryDto(
            periodMonth = 12,
            periodYear = 2026,
            budgetCount = 1,
            totalLimit = "1000000.00",
            totalSpent = "800000.00",
            totalRemaining = "200000.00",
            usagePercent = 80.0,
            warningCount = 1,
            criticalCount = 0,
            items = listOf(
                DashboardBudgetItemDto(
                    id = "b-1",
                    categoryId = "c-1",
                    categoryName = "Makanan",
                    limitAmount = "1000000.00",
                    spentAmount = "800000.00",
                    remainingAmount = "200000.00",
                    usagePercent = 80.0,
                    alertStatus = "WARNING",
                ),
            ),
        ),
    )

    @Test
    fun encryptedRoundTripStoresOnlyCiphertextAndIsolatesUsersAndRoles() = runBlocking {
        val file = File(tempFolder.root, "cache/dashboard_snapshot.enc")
        val crypto = JvmAesGcmTestCrypto()
        val storage = FileDashboardCacheStorage(file, crypto, json)

        val userA = AuthUser("user-a", "Akun A", "a@example.com", "PRO")
        val userB = AuthUser("user-b", "Akun B", "b@example.com", "PRO")
        storage.save(userA, sampleProDashboard(), cachedAtMillis = 1_700_000_000_000L)

        assertTrue(file.exists())
        val rawOnDisk = file.readText(Charsets.UTF_8)
        assertFalse(rawOnDisk.contains("Dana Darurat"))
        assertFalse(rawOnDisk.contains("a@example.com"))
        assertFalse(rawOnDisk.contains("1500000.00"))

        // User A (PRO) gets full snapshot including PRO budgetSummary
        val readA = storage.readForUser(userA.id, "PRO")
        assertNotNull(readA)
        assertEquals("1500000.00", readA?.dashboard?.savingsTotal)
        assertNotNull(readA?.dashboard?.budgetSummary)
        assertEquals(1_700_000_000_000L, readA?.cachedAtMillis)

        // User B must NEVER see User A's cache
        assertNull(storage.readForUser(userB.id, "PRO"))

        // Downgrade PRO -> STANDARD strips PRO budgetSummary
        val downgradedA = storage.readForUser(userA.id, "STANDARD")
        assertNotNull(downgradedA)
        assertNull(downgradedA?.dashboard?.budgetSummary)

        // Clear (logout) removes cache completely
        storage.clear()
        assertFalse(file.exists())
        assertNull(storage.readForUser(userA.id, "PRO"))
    }

    @Test
    fun tamperedOrUndecryptableOrVersionMismatchCacheIsSafelyClearedWithoutCrash() = runBlocking {
        val file = File(tempFolder.root, "cache/dashboard_snapshot.enc")
        val crypto = JvmAesGcmTestCrypto()
        val storage = FileDashboardCacheStorage(file, crypto, json)
        val user = AuthUser("user-a", "Akun A", "a@example.com", "STANDARD")

        // 1. Tampered ciphertext
        storage.save(user, sampleProDashboard())
        file.writeText("tampered-not-valid-gcm-payload")
        assertNull(storage.readForUser(user.id, "STANDARD"))
        assertFalse(file.exists())

        // 2. Keystore unavailable / decrypt failure
        storage.save(user, sampleProDashboard())
        crypto.failDecrypt = true
        assertNull(storage.readForUser(user.id, "STANDARD"))
        assertFalse(file.exists())
        crypto.failDecrypt = false

        // 3. Incompatible schema version
        val oldVersionJson = """{"schema_version":999,"user_id":"user-a","user_name":"A","user_email":"a@e.com","user_role":"STANDARD","cached_at_millis":1,"dashboard":{"as_of":"2026-12-20","timezone":"Asia/Jakarta","savings_total":"0.00","monthly_deposit_total":"0.00","monthly_income_total":"0.00","monthly_expense_total":"0.00","monthly_net_cash_flow":"0.00"}}"""
        file.parentFile?.mkdirs()
        file.writeText(crypto.encrypt(oldVersionJson))
        assertNull(storage.readForUser(user.id, "STANDARD"))
        assertFalse(file.exists())
    }

    @Test
    fun repositoryOnlineCachesOfflineFallsBackAndEmptyOfflineHandledCleanly() = runBlocking {
        val file = File(tempFolder.root, "cache/dashboard_snapshot.enc")
        val storage = FileDashboardCacheStorage(file, JvmAesGcmTestCrypto(), json)
        val user = AuthUser("user-a", "Akun A", "a@example.com", "PRO")

        var offline = true
        var serverSavings = "1500000.00"
        val fakeApi = object : DashboardApi {
            override suspend fun getDashboard(): Response<ApiEnvelope<DashboardDto>> {
                if (offline) throw IOException("No network")
                return Response.success(ApiEnvelope(sampleProDashboard(serverSavings)))
            }
        }
        val repo = DashboardRepository(fakeApi, json, storage)

        // 1. Offline with no cache -> OfflineEmpty
        val emptyRes = repo.load(user)
        assertTrue(emptyRes is DashboardResult.OfflineEmpty)

        // 2. Online -> Success & saved to encrypted cache
        offline = false
        val onlineRes = repo.load(user)
        assertTrue(onlineRes is DashboardResult.Success)
        assertEquals("1500000.00", (onlineRes as DashboardResult.Success).summary.savingsTotal)

        // 3. Offline after online -> OfflineCached
        offline = true
        val cachedRes = repo.load(user)
        assertTrue(cachedRes is DashboardResult.OfflineCached)
        assertEquals("1500000.00", (cachedRes as DashboardResult.OfflineCached).summary.savingsTotal)

        // 4. Online again with updated server data -> refreshes and overwrites cache
        offline = false
        serverSavings = "2250000.00"
        val refreshedRes = repo.load(user)
        assertTrue(refreshedRes is DashboardResult.Success)
        assertEquals("2250000.00", (refreshedRes as DashboardResult.Success).summary.savingsTotal)
    }
}
