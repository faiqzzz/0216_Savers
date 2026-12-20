package com.savers.app.data.local

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.savers.app.MainActivity
import com.savers.app.data.repository.RecurringPlanItem
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

/**
 * Worker pengingat lokal non-otomatis (FR-REC-6).
 * Hanya menampilkan notifikasi ajakan mencatat setoran; tidak pernah membuat transaksi otomatis.
 */
class RecurringReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : Worker(appContext, params) {

    override fun doWork(): Result {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return Result.success()
        }

        val planId = inputData.getString(KEY_PLAN_ID) ?: return Result.success()
        val title = inputData.getString(KEY_TITLE) ?: "Jadwal setoran Savers"
        val targetTitle = inputData.getString(KEY_TARGET_TITLE) ?: "target tabungan"
        val amount = inputData.getString(KEY_AMOUNT) ?: ""

        ensureChannel(applicationContext)

        val openAppIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            planId.hashCode(),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Waktunya setor: $title")
            .setContentText("Buka Savers untuk konfirmasi setoran $amount ke $targetTitle.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(applicationContext).notify(planId.hashCode(), notification)
        }
        return Result.success()
    }

    companion object {
        const val CHANNEL_ID = "savers_recurring_reminders"
        const val KEY_PLAN_ID = "plan_id"
        const val KEY_TITLE = "title"
        const val KEY_TARGET_TITLE = "target_title"
        const val KEY_AMOUNT = "amount"

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(NotificationManager::class.java) ?: return
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Pengingat Setoran Berkala",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = "Pengingat jadwal setoran berkala Savers (tanpa transaksi otomatis)."
                }
                manager.createNotificationChannel(channel)
            }
        }
    }
}

interface ReminderScheduler {
    fun syncPlans(plans: List<RecurringPlanItem>, isPro: Boolean)
    fun cancelAll()
}

/**
 * Penjadwal pengingat lokal berbasis WorkManager (FR-REC-6).
 * - Membatalkan semua pengingat saat logout atau downgrade PRO -> STANDARD.
 * - Menangguhkan pengingat jika rencana nonaktif atau target tidak ACTIVE (PAUSED/COMPLETED).
 * - Tidak mengirim rentetan notifikasi untuk jadwal yang sudah terlewat (< hari ini WIB).
 */
class WorkManagerRecurringReminderScheduler(
    private val context: Context,
) : ReminderScheduler {

    override fun syncPlans(plans: List<RecurringPlanItem>, isPro: Boolean) {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelAllWorkByTag(TAG_RECURRING_REMINDER)
        if (!isPro) return

        val nowJakarta = ZonedDateTime.now(JAKARTA_ZONE)
        val todayJakarta = nowJakarta.toLocalDate()

        plans.forEach { plan ->
            if (!plan.isActive || plan.targetStatus != "ACTIVE") return@forEach
            val runDate = runCatching { LocalDate.parse(plan.nextRunDate) }.getOrNull() ?: return@forEach
            // FR-REC-6: jadwal terlewat tidak memicu rentetan notifikasi susulan (tampil sebagai badge in-app).
            if (runDate.isBefore(todayJakarta)) return@forEach

            val remindTime = runCatching { LocalTime.parse(plan.remindTime) }.getOrElse { LocalTime.of(8, 0) }
            val triggerAt = ZonedDateTime.of(runDate, remindTime, JAKARTA_ZONE)
            val delayMillis = Duration.between(nowJakarta, triggerAt).toMillis().coerceAtLeast(0L)

            val request = OneTimeWorkRequestBuilder<RecurringReminderWorker>()
                .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                .addTag(TAG_RECURRING_REMINDER)
                .setInputData(
                    workDataOf(
                        RecurringReminderWorker.KEY_PLAN_ID to plan.id,
                        RecurringReminderWorker.KEY_TITLE to plan.title,
                        RecurringReminderWorker.KEY_TARGET_TITLE to plan.targetTitle,
                        RecurringReminderWorker.KEY_AMOUNT to "Rp${plan.amount}",
                    ),
                )
                .build()

            workManager.enqueueUniqueWork(
                "savers_recurring_${plan.id}",
                ExistingWorkPolicy.REPLACE,
                request,
            )
        }
    }

    override fun cancelAll() {
        WorkManager.getInstance(context).cancelAllWorkByTag(TAG_RECURRING_REMINDER)
    }

    private companion object {
        const val TAG_RECURRING_REMINDER = "savers_recurring_reminder"
        val JAKARTA_ZONE: ZoneId = ZoneId.of("Asia/Jakarta")
    }
}
