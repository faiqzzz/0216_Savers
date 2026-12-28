package com.savers.app.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.savers.app.data.repository.DashboardSummary
import com.savers.app.data.repository.PriorityTarget
import com.savers.app.ui.budgets.formatIndonesianPeriod
import com.savers.app.ui.components.ArrowDownLeftGlyphIcon
import com.savers.app.ui.components.ArrowUpRightGlyphIcon
import com.savers.app.ui.components.BudgetGlyphIcon
import com.savers.app.ui.components.CalendarGlyphIcon
import com.savers.app.ui.components.CategoryGlyphIcon
import com.savers.app.ui.components.DocumentGlyphIcon
import com.savers.app.ui.components.PlusGlyphIcon
import com.savers.app.ui.components.SaversAvatarCircle
import com.savers.app.ui.components.SaversCard
import com.savers.app.ui.components.SaversCircleIconButton
import com.savers.app.ui.components.SaversErrorBanner
import com.savers.app.ui.components.SaversFloatingBottomBar
import com.savers.app.ui.components.SaversNavTab
import com.savers.app.ui.components.TargetGlyphIcon
import com.savers.app.ui.components.botanicalHeroBrush
import com.savers.app.ui.theme.DeepForestInk
import com.savers.app.ui.theme.ForestEmerald
import com.savers.app.ui.theme.MintPillSurface
import com.savers.app.ui.theme.MintPillText
import com.savers.app.ui.theme.PureWhite
import com.savers.app.ui.theme.SaversFontFamily
import com.savers.app.ui.theme.SubtleDigitInk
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
    val onlineActionsEnabled = !state.isOfflineReadOnly

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Top bar: avatar kiri + sapaan pengguna
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SaversAvatarCircle(
                    name = state.user.name,
                    isPro = state.user.role == "PRO",
                    size = 44.dp,
                    onClick = onOpenProfile,
                )
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = "Halo, ${state.user.name.substringBefore(' ')}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = if (state.user.role == "PRO") "Paket PRO" else "Paket STANDARD",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (state.isLoading && state.summary == null) {
                SaversCard(contentPadding = PaddingValues(32.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 2.5.dp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Memuat ringkasan keuangan...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (state.isOfflineReadOnly && state.summary != null) {
                SaversCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Mode Offline · Baca Saja",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        state.cachedAtMillis?.let { ts ->
                            Text(
                                text = "Snapshot terakhir: ${formatSnapshotWib(ts)}. Perubahan finansial memerlukan koneksi internet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        OutlinedButton(
                            onClick = onRetry,
                            enabled = !state.isLoading,
                            shape = RoundedCornerShape(50),
                        ) {
                            Text("Muat ulang data terbaru")
                        }
                    }
                }
            }

            if (state.isOfflineEmpty) {
                SaversCard(contentPadding = PaddingValues(20.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Mode Offline · Belum Ada Data Tersimpan",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = state.errorMessage
                                ?: "Dashboard belum pernah dimuat saat online. Hubungkan internet lalu coba lagi.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = onRetry,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Coba lagi")
                        }
                        OutlinedButton(
                            onClick = onOpenReports,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Buka Arsip Laporan Lokal")
                        }
                    }
                }
            } else {
                state.errorMessage?.let { message ->
                    SaversErrorBanner(message = message, onRetry = onRetry)
                }
            }

            state.summary?.let { summary ->
                // Hero Balance di tengah layar (fokus utama Dashboard)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Total tabungan",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    HeroRupiahText(rawAmount = summary.savingsTotal)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MintPillSurface,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ArrowUpRightGlyphIcon(tint = MintPillText, size = 14.dp)
                            Text(
                                text = "Setoran bulan ini ${formatRupiah(summary.monthlyDepositTotal)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MintPillText,
                            )
                        }
                    }
                }

                // Baris aksi pil utama (Emerald + Deep Forest + Tombol '+' melingkar)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = onOpenTargets,
                        enabled = onlineActionsEnabled,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ForestEmerald,
                            contentColor = PureWhite,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                    ) {
                        ArrowUpRightGlyphIcon(tint = PureWhite, size = 15.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Target", style = MaterialTheme.typography.labelLarge)
                    }

                    Button(
                        onClick = onOpenTransactions,
                        enabled = onlineActionsEnabled,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.onBackground,
                            contentColor = MaterialTheme.colorScheme.background,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                    ) {
                        ArrowDownLeftGlyphIcon(tint = MaterialTheme.colorScheme.background, size = 15.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Transaksi", style = MaterialTheme.typography.labelLarge)
                    }

                    SaversCircleIconButton(
                        contentDescription = "Catat transaksi baru",
                        onClick = onOpenTransactions,
                        enabled = onlineActionsEnabled,
                        size = 52.dp,
                    ) { tint ->
                        PlusGlyphIcon(tint = tint, size = 20.dp)
                    }
                }

                // Kartu sorotan gradien botanikal emerald (satu-satunya kartu gradien di Dashboard)
                MonthlyInsightGradientCard(
                    summary = summary,
                    isPro = state.user.role == "PRO",
                    onlineActionsEnabled = onlineActionsEnabled,
                    onOpenBudgets = onOpenBudgets,
                    onOpenReports = onOpenReports,
                )

                // Target Prioritas
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Target prioritas",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        TextButton(
                            onClick = onOpenTargets,
                            enabled = onlineActionsEnabled,
                        ) {
                            Text("Lihat semua", color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    val target = summary.priorityTarget
                    if (target == null) {
                        SaversCard {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Belum ada target aktif", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Buat target tabungan pertama Anda agar progresnya tampil di sini.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        PriorityTargetCard(target = target, onClick = onOpenTargets, enabled = onlineActionsEnabled)
                    }
                }

                // Kelola Keuangan dalam grid kartu 2x2 yang bersih & mudah dicerna
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Kelola keuangan",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DashboardFeatureCard(
                            title = "Kategori",
                            subtitle = "Atur pos keuangan",
                            badge = null,
                            enabled = onlineActionsEnabled,
                            isProAccent = false,
                            onClick = onOpenCategories,
                            modifier = Modifier.weight(1f),
                        ) { tint ->
                            CategoryGlyphIcon(tint = tint, size = 18.dp)
                        }
                        DashboardFeatureCard(
                            title = "Rencana Berkala",
                            subtitle = "Pengingat rutin",
                            badge = if (state.user.role != "PRO") "PRO" else null,
                            enabled = onlineActionsEnabled,
                            isProAccent = state.user.role != "PRO",
                            onClick = onOpenRecurringPlans,
                            modifier = Modifier.weight(1f),
                        ) { tint ->
                            CalendarGlyphIcon(tint = tint, size = 18.dp)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DashboardFeatureCard(
                            title = "Anggaran",
                            subtitle = "Batas belanja bulanan",
                            badge = if (state.user.role != "PRO") "PRO" else null,
                            enabled = onlineActionsEnabled,
                            isProAccent = state.user.role != "PRO",
                            onClick = onOpenBudgets,
                            modifier = Modifier.weight(1f),
                        ) { tint ->
                            BudgetGlyphIcon(tint = tint, size = 18.dp)
                        }
                        DashboardFeatureCard(
                            title = "Laporan",
                            subtitle = "Ekspor CSV & PDF",
                            badge = null,
                            enabled = true,
                            isProAccent = false,
                            onClick = onOpenReports,
                            modifier = Modifier.weight(1f),
                        ) { tint ->
                            DocumentGlyphIcon(tint = tint, size = 18.dp)
                        }
                    }
                }

                Text(
                    text = "Data per ${summary.asOf} · ${summary.timezone}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }
        }

        // Floating pill bottom navigation bar
        SaversFloatingBottomBar(
            selectedTab = SaversNavTab.DASHBOARD,
            offlineReadOnly = state.isOfflineReadOnly,
            onSelectTab = { tab ->
                when (tab) {
                    SaversNavTab.DASHBOARD -> Unit
                    SaversNavTab.TARGETS -> onOpenTargets()
                    SaversNavTab.TRANSACTIONS -> onOpenTransactions()
                    SaversNavTab.PROFILE -> onOpenProfile()
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun HeroRupiahText(rawAmount: String) {
    val formatted = formatRupiah(rawAmount)
    val prefix = if (formatted.startsWith("Rp")) "Rp" else ""
    val body = formatted.removePrefix(prefix).trimStart()
    val commaIndex = body.lastIndexOf(',')
    val wholePart = if (commaIndex >= 0) body.substring(0, commaIndex) else body
    val decimalPart = if (commaIndex >= 0) body.substring(commaIndex) else ""

    Text(
        text = buildAnnotatedString {
            if (prefix.isNotEmpty()) {
                withStyle(
                    SpanStyle(
                        fontFamily = SaversFontFamily,
                        color = SubtleDigitInk,
                        fontWeight = FontWeight.Medium,
                        fontSize = 26.sp,
                    ),
                ) {
                    append("$prefix ")
                }
            }
            withStyle(
                SpanStyle(
                    fontFamily = SaversFontFamily,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                    fontSize = 38.sp,
                ),
            ) {
                append(wholePart)
            }
            if (decimalPart.isNotEmpty()) {
                withStyle(
                    SpanStyle(
                        fontFamily = SaversFontFamily,
                        color = SubtleDigitInk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 28.sp,
                    ),
                ) {
                    append(decimalPart)
                }
            }
        },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        letterSpacing = (-1.1).sp,
    )
}

@Composable
private fun MonthlyInsightGradientCard(
    summary: DashboardSummary,
    isPro: Boolean,
    onlineActionsEnabled: Boolean,
    onOpenBudgets: () -> Unit,
    onOpenReports: () -> Unit,
) {
    val activeBudget = if (isPro) summary.budgetSummary?.takeIf { it.budgetCount > 0 } else null

    val incomeVal = summary.monthlyIncomeTotal.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val expenseVal = summary.monthlyExpenseTotal.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val depositVal = summary.monthlyDepositTotal.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val maxFlow = maxOf(incomeVal, expenseVal, depositVal, BigDecimal.ONE)

    // Tab interaktif pada kartu hijau: 0 = Masuk, 1 = Keluar (default), 2 = Setor
    var selectedFlowIndex by remember { mutableStateOf(1) }

    val activeTitle = when {
        selectedFlowIndex == 0 -> "Pemasukan bulan ini"
        selectedFlowIndex == 2 -> "Setoran bulan ini"
        activeBudget != null -> "Pengeluaran ${formatIndonesianPeriod(activeBudget.periodMonth, activeBudget.periodYear)}"
        else -> "Pengeluaran bulan ini"
    }
    val activeAmount = when (selectedFlowIndex) {
        0 -> formatRupiah(summary.monthlyIncomeTotal)
        2 -> formatRupiah(summary.monthlyDepositTotal)
        else -> if (activeBudget != null) formatRupiah(activeBudget.totalSpent) else formatRupiah(summary.monthlyExpenseTotal)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(botanicalHeroBrush())
            .padding(22.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = activeTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.88f),
                    )
                    Text(
                        text = activeAmount,
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                    )
                }

                Surface(
                    onClick = if (isPro && onlineActionsEnabled) onOpenBudgets else onOpenReports,
                    shape = RoundedCornerShape(50),
                    color = PureWhite,
                ) {
                    Text(
                        text = if (isPro) "Anggaran" else "Laporan",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = DeepForestInk,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }

            // Visual batang interaktif data nyata: tap Masuk / Keluar / Setor untuk melihat nominalnya
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                val items = listOf(
                    "Masuk" to incomeVal,
                    "Keluar" to expenseVal,
                    "Setor" to depositVal,
                )
                items.forEachIndexed { index, (label, value) ->
                    val isSelected = index == selectedFlowIndex
                    val ratio = if (value > BigDecimal.ZERO) {
                        (value.toFloat() / maxFlow.toFloat()).coerceIn(0.28f, 1f)
                    } else {
                        0.16f
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Tab) { selectedFlowIndex = index }
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((46f * ratio).dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) DeepForestInk else PureWhite.copy(alpha = 0.34f),
                                ),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) PureWhite else PureWhite.copy(alpha = 0.85f),
                        )
                    }
                }
            }

            if (activeBudget != null) {
                val progress = (activeBudget.usagePercent / 100.0).toFloat().coerceIn(0f, 1f)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = DeepForestInk,
                        trackColor = PureWhite.copy(alpha = 0.28f),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "${activeBudget.usagePercent.toInt()}% dari ${formatRupiah(activeBudget.totalLimit)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.9f),
                        )
                        Text(
                            text = "Sisa ${formatRupiah(activeBudget.totalRemaining)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.9f),
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Pemasukan ${formatRupiah(summary.monthlyIncomeTotal)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite.copy(alpha = 0.92f),
                    )
                    Text(
                        text = "Bersih ${formatRupiah(summary.monthlyNetCashFlow)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = PureWhite,
                    )
                }
            }
        }
    }
}

@Composable
private fun PriorityTargetCard(
    target: PriorityTarget,
    onClick: () -> Unit,
    enabled: Boolean,
) {
    val currentVal = target.currentAmount.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val targetVal = target.targetAmount.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val remaining = (targetVal - currentVal).coerceAtLeast(BigDecimal.ZERO)

    SaversCard(
        modifier = Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(18.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MintPillSurface),
                    contentAlignment = Alignment.Center,
                ) {
                    TargetGlyphIcon(tint = MintPillText, size = 19.dp)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = target.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Tenggat ${target.deadline}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MintPillSurface,
                ) {
                    Text(
                        text = "${target.progressPercentage.toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MintPillText,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (target.progressPercentage / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Terkumpul",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = formatRupiah(target.currentAmount),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Sisa dari ${formatRupiah(target.targetAmount)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = formatRupiah(remaining.toPlainString()),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardFeatureCard(
    title: String,
    subtitle: String,
    badge: String?,
    enabled: Boolean,
    isProAccent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable (Color) -> Unit,
) {
    val iconBg = if (isProAccent) MaterialTheme.colorScheme.tertiaryContainer else MintPillSurface
    val iconTint = if (isProAccent) MaterialTheme.colorScheme.onTertiaryContainer else MintPillText

    SaversCard(
        modifier = modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(iconBg),
                    contentAlignment = Alignment.Center,
                ) {
                    icon(if (enabled) iconTint else iconTint.copy(alpha = 0.4f))
                }
                if (badge != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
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
