package com.savers.app.data.local

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.savers.app.SaversApplication
import com.savers.app.data.remote.LogoutRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

sealed interface LogoutRevocationResult {
    data object TerminalSuccess : LogoutRevocationResult
    data object TerminalInvalid : LogoutRevocationResult
    data object TransientFailure : LogoutRevocationResult
}

fun interface LogoutRevocationExecutor {
    suspend fun revoke(refreshToken: String): LogoutRevocationResult
}

class OkHttpLogoutRevocationExecutor(
    private val baseUrl: String,
    private val plainClient: OkHttpClient,
    private val json: Json,
) : LogoutRevocationExecutor {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    override suspend fun revoke(refreshToken: String): LogoutRevocationResult = withContext(Dispatchers.IO) {
        val normalizedBase = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        val body = json.encodeToString(LogoutRequest(refreshToken)).toRequestBody(jsonMediaType)
        val request = Request.Builder()
            .url("${normalizedBase}auth/logout")
            .post(body)
            .build()
        try {
            plainClient.newCall(request).execute().use { response ->
                when {
                    response.code == 200 -> LogoutRevocationResult.TerminalSuccess
                    response.code == 400 -> LogoutRevocationResult.TerminalInvalid
                    response.code == 429 || response.code >= 500 -> LogoutRevocationResult.TransientFailure
                    else -> LogoutRevocationResult.TransientFailure
                }
            }
        } catch (_: IOException) {
            LogoutRevocationResult.TransientFailure
        } catch (_: Exception) {
            LogoutRevocationResult.TransientFailure
        }
    }
}

enum class PendingRevocationOutcome {
    COMPLETE,
    RETRY_NEEDED,
}

/**
 * Memproses antrean pencabutan refresh token secara serial (anti-konkurensi) dan idempoten.
 * - Item yang sudah melewati expires_at langsung dihapus tanpa panggilan jaringan.
 * - Item yang dibalas 200 (atau 400 terminal) dihapus permanen.
 * - Item yang gagal sementara (IOException, 5xx, 429) dipertahankan untuk retry WorkManager.
 * - Tidak pernah menyentuh SecureTokenStorage milik sesi aktif yang baru.
 */
class PendingRevocationProcessor(
    private val storage: PendingRevocationStorage,
    private val executor: LogoutRevocationExecutor,
    private val clockMillis: () -> Long = { System.currentTimeMillis() },
) {
    private val processMutex = Mutex()

    suspend fun processPending(): PendingRevocationOutcome = processMutex.withLock {
        val items = storage.listAll()
        if (items.isEmpty()) return@withLock PendingRevocationOutcome.COMPLETE

        val now = clockMillis()
        val terminalIds = mutableSetOf<String>()
        var needsRetry = false

        for (item in items) {
            if (item.expiresAtMillis <= now) {
                terminalIds.add(item.id)
                continue
            }
            when (executor.revoke(item.refreshToken)) {
                LogoutRevocationResult.TerminalSuccess,
                LogoutRevocationResult.TerminalInvalid -> terminalIds.add(item.id)
                LogoutRevocationResult.TransientFailure -> needsRetry = true
            }
        }

        if (terminalIds.isNotEmpty()) {
            storage.removeByIds(terminalIds)
        }

        if (needsRetry || storage.listAll().isNotEmpty()) {
            PendingRevocationOutcome.RETRY_NEEDED
        } else {
            PendingRevocationOutcome.COMPLETE
        }
    }
}

fun interface PendingRevocationScheduler {
    fun schedule()
}

class WorkManagerPendingRevocationScheduler(
    private val context: Context,
) : PendingRevocationScheduler {
    override fun schedule() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = OneTimeWorkRequestBuilder<PendingRevocationWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .addTag(WORK_TAG)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            UNIQUE_WORK_NAME,
            ExistingWorkPolicy.KEEP,
            request,
        )
    }

    companion object {
        const val UNIQUE_WORK_NAME = "savers_pending_revocations_work"
        const val WORK_TAG = "savers_pending_revocations"
    }
}

/**
 * CoroutineWorker yang hanya membaca antrean terenkripsi dari PendingRevocationStorage.
 * Tidak pernah menyimpan atau menerima token melalui inputData/outputData WorkManager.
 */
class PendingRevocationWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as? SaversApplication ?: return Result.failure()
        return when (app.appContainer.pendingRevocationProcessor.processPending()) {
            PendingRevocationOutcome.COMPLETE -> Result.success()
            PendingRevocationOutcome.RETRY_NEEDED -> Result.retry()
        }
    }
}
