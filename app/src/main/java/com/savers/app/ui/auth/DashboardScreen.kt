package com.savers.app.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.savers.app.data.repository.DashboardBudgetSummary
import com.savers.app.data.repository.PriorityTarget
import com.savers.app.ui.budgets.formatIndonesianPeriod
import com.savers.app.viewmodel.DashboardUiState
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onRetry: () -> Unit,
    onOpenTargets: () -> Unit,
    onOpenTransactions: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenRecurringPlans: () -> Unit,
    onOpenBudgets: () -> Unit,
    onOpenReports: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier.fillMaxSize(), containerColor = MaterialTheme.colorScheme.background) { inset ->
        Column(
            modifier = Modifier.fillMaxSize().padding(inset).verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Halo, ${state.user.name.substringBefore(' ')}", style = MaterialTheme.typography.headlineSmall)
                    Text("Ringkasan keuanganmu", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(
                    color = if (state.user.role == "PRO") MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(state.user.role, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), style = MaterialTheme.typography.labelLarge)
                }
            }

            if (state.isLoading && state.summary == null) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator()
                        Text("Memuat ringkasan...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            if (state.isOfflineReadOnly && state.summary != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                ) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Mode Offline — Baca Saja",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        state.cachedAtMillis?.let { ts ->
                            Text(
                                "Snapshot terakhir: ${formatSnapshotWib(ts)}. Perubahan finansial memerlukan koneksi internet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                        OutlinedButton(onClick = onRetry, enabled = !state.isLoading) {
                            Text("Muat ulang data terbaru")
                        }
                    }
                }
            }

            if (state.isOfflineEmpty) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Mode Offline — Belum Ada Data Tersimpan", style = MaterialTheme.typography.titleMedium)
                        Text(
                            state.errorMessage ?: "Dashboard belum pernah dimuat saat online. Hubungkan internet lalu coba lagi.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(onClick = onRetry) { Text("Coba lagi") }
                        OutlinedButton(onClick = onOpenReports) { Text("Buka Arsip Laporan Lokal") }
                    }
                }
            } else {
                state.errorMessage?.let { message ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(message, color = MaterialTheme.colorScheme.onErrorContainer)
                            Button(onClick = onRetry) { Text("Coba lagi") }
                        }
                    }
                }
            }

            state.summary?.let { summary ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                ) {
                    Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("TOTAL TABUNGAN TERKUMPUL", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                        Text(formatRupiah(summary.savingsTotal), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimary)
                        Text("Setoran bulan ini ${formatRupiah(summary.monthlyDepositTotal)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimary)
                    }
                }

                val onlineActionsEnabled = !state.isOfflineReadOnly
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = onOpenTargets, enabled = onlineActionsEnabled, modifier = Modifier.weight(1f)) { Text("Target tabungan") }
                    OutlinedButton(onClick = onOpenTransactions, enabled = onlineActionsEnabled, modifier = Modifier.weight(1f)) { Text("Transaksi") }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onOpenCategories, enabled = onlineActionsEnabled, modifier = Modifier.weight(1f)) { Text("Kategori") }
                    OutlinedButton(onClick = onOpenProfile, modifier = Modifier.weight(1f)) { Text("Profil") }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onOpenRecurringPlans, enabled = onlineActionsEnabled, modifier = Modifier.weight(1f)) {
                        Text(if (state.user.role == "PRO") "Rencana Berkala" else "Rencana (PRO)")
                    }
                    OutlinedButton(onClick = onOpenBudgets, enabled = onlineActionsEnabled, modifier = Modifier.weight(1f)) {
                        Text(if (state.user.role == "PRO") "Anggaran" else "Anggaran (PRO)")
                    }
                }
                OutlinedButton(onClick = onOpenReports, modifier = Modifier.fillMaxWidth()) {
                    Text("Laporan & Arsip Lokal")
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricCard("Pemasukan bulan ini", summary.monthlyIncomeTotal, MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
                    MetricCard("Pengeluaran bulan ini", summary.monthlyExpenseTotal, MaterialTheme.colorScheme.error, Modifier.weight(1f))
                }

                Text("Target prioritas", style = MaterialTheme.typography.titleLarge)
                val target = summary.priorityTarget
                if (target == null) {
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Belum ada target aktif", style = MaterialTheme.typography.titleMedium)
                            Text("Target tabungan aktif akan tampil di sini.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    PriorityTargetCard(target)
                }

                if (state.user.role == "PRO") {
                    Text("Ringkasan anggaran bulan ini", style = MaterialTheme.typography.titleLarge)
                    val budgetSummary = summary.budgetSummary
                    if (budgetSummary == null || budgetSummary.budgetCount == 0) {
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Belum ada anggaran bulan ini", style = MaterialTheme.typography.titleMedium)
                                Text("Atur batas pengeluaran kategori agar pemakaian bulan ini terpantau di sini.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                OutlinedButton(onClick = onOpenBudgets) { Text("Kelola Anggaran") }
                            }
                        }
                    } else {
                        ProBudgetSummaryCard(budgetSummary = budgetSummary, onOpenBudgets = onOpenBudgets)
                    }
                } else {
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Anggaran & analitik lanjutan", style = MaterialTheme.typography.titleMedium)
                            Text("Fitur ini tersedia untuk paket PRO.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                Text("Data per ${summary.asOf} · ${summary.timezone}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun MetricCard(title: String, amount: String, tint: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(formatRupiah(amount), style = MaterialTheme.typography.titleMedium, color = tint)
        }
    }
}

@Composable
private fun PriorityTargetCard(target: PriorityTarget) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(target.title, style = MaterialTheme.typography.titleMedium)
            Text("${formatRupiah(target.currentAmount)} / ${formatRupiah(target.targetAmount)}", style = MaterialTheme.typography.bodyMedium)
            LinearProgressIndicator(progress = { target.progressPercentage / 100f }, modifier = Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${target.progressPercentage.toInt()}%", style = MaterialTheme.typography.labelMedium)
                Text("Tenggat ${target.deadline}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ProBudgetSummaryCard(budgetSummary: DashboardBudgetSummary, onOpenBudgets: () -> Unit) {
    val barColor = when {
        budgetSummary.criticalCount > 0 -> MaterialTheme.colorScheme.error
        budgetSummary.warningCount > 0 -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    formatIndonesianPeriod(budgetSummary.periodMonth, budgetSummary.periodYear),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text("${budgetSummary.budgetCount} anggaran", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                "Terpakai ${formatRupiah(budgetSummary.totalSpent)} / ${formatRupiah(budgetSummary.totalLimit)}",
                style = MaterialTheme.typography.bodyMedium,
            )
            LinearProgressIndicator(
                progress = { (budgetSummary.usagePercent / 100.0).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
                color = barColor,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${budgetSummary.usagePercent.toInt()}% terpakai", style = MaterialTheme.typography.labelMedium, color = barColor)
                val alertNote = buildList {
                    if (budgetSummary.criticalCount > 0) add("${budgetSummary.criticalCount} kritis")
                    if (budgetSummary.warningCount > 0) add("${budgetSummary.warningCount} peringatan")
                }.joinToString(" · ").ifEmpty { "Semua normal" }
                Text(alertNote, style = MaterialTheme.typography.labelMedium, color = barColor)
            }
            budgetSummary.items.take(3).forEach { item ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(item.categoryName, style = MaterialTheme.typography.bodySmall)
                    Text(
                        "${formatRupiah(item.spentAmount)} / ${formatRupiah(item.limitAmount)} (${item.usagePercent.toInt()}%)",
                        style = MaterialTheme.typography.labelSmall,
                        color = when (item.alertStatus) {
                            "CRITICAL" -> MaterialTheme.colorScheme.error
                            "WARNING" -> MaterialTheme.colorScheme.tertiary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
            OutlinedButton(onClick = onOpenBudgets, modifier = Modifier.fillMaxWidth()) {
                Text("Lihat semua anggaran")
            }
        }
    }
}

private val SNAPSHOT_WIB_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm 'WIB'", Locale.forLanguageTag("id-ID"))
    .withZone(ZoneId.of("Asia/Jakarta"))

private fun formatSnapshotWib(millis: Long): String =
    SNAPSHOT_WIB_FORMATTER.format(Instant.ofEpochMilli(millis))

private fun formatRupiah(raw: String): String {
    val amount = raw.toBigDecimalOrNull() ?: BigDecimal.ZERO
    return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 2
    }.format(amount)
}
