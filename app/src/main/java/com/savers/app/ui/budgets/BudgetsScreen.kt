package com.savers.app.ui.budgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.savers.app.data.repository.MonthlyBudgetItem
import com.savers.app.ui.components.PlusGlyphIcon
import com.savers.app.ui.components.SaversCard
import com.savers.app.ui.components.SaversCircleIconButton
import com.savers.app.ui.components.SaversDialogSelectField
import com.savers.app.ui.components.SaversDialogTextField
import com.savers.app.ui.components.SaversEmptyStateCard
import com.savers.app.ui.components.SaversErrorBanner
import com.savers.app.ui.components.SaversFilterPill
import com.savers.app.ui.components.SaversSearchBar
import com.savers.app.ui.components.SaversTopBar
import com.savers.app.ui.targets.RupiahInputVisualTransformation
import com.savers.app.ui.theme.ForestEmerald
import com.savers.app.ui.theme.PureWhite
import com.savers.app.viewmodel.BudgetsUiState
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

private val MONTH_NAMES_ID = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember",
)

fun formatIndonesianPeriod(month: Int, year: Int): String {
    val label = MONTH_NAMES_ID.getOrNull(month - 1) ?: "Bulan $month"
    return "$label $year"
}

@Composable
fun BudgetsScreen(
    state: BudgetsUiState,
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    onQueryChange: (String) -> Unit,
    onTogglePeriodFilter: (Boolean) -> Unit,
    onShiftFilterMonth: (Int) -> Unit,
    onRefresh: () -> Unit,
    onOpenCreate: () -> Unit,
    onOpenEdit: (MonthlyBudgetItem) -> Unit,
    onCloseForm: () -> Unit,
    onCategoryChange: (String) -> Unit,
    onFormMonthChange: (Int) -> Unit,
    onFormYearChange: (String) -> Unit,
    onLimitAmountChange: (String) -> Unit,
    onWarningPercentChange: (String) -> Unit,
    onCriticalPercentChange: (String) -> Unit,
    onSaveBudget: () -> Unit,
    onRequestDelete: (MonthlyBudgetItem) -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val layoutDirection = LocalLayoutDirection.current

    Scaffold(modifier = modifier.fillMaxSize(), containerColor = MaterialTheme.colorScheme.background) { inset ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = inset.calculateStartPadding(layoutDirection),
                    top = inset.calculateTopPadding(),
                    end = inset.calculateEndPadding(layoutDirection),
                )
                .imePadding()
                .padding(horizontal = 18.dp)
                .padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SaversTopBar(
                title = "Anggaran Bulanan",
                onBack = onBack,
                trailing = {
                    if (state.isPro) {
                        SaversCircleIconButton(
                            contentDescription = "Tambah anggaran",
                            onClick = onOpenCreate,
                            containerColor = ForestEmerald,
                            contentColor = PureWhite,
                        ) { tint ->
                            PlusGlyphIcon(tint = tint, size = 18.dp)
                        }
                    } else {
                        Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(50)) {
                            Text("PRO", Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                },
            )

            if (!state.isPro) {
                Card(
                    Modifier.fillMaxWidth().padding(top = 12.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                ) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Fitur Khusus Paket PRO", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Anggaran Bulanan membantu memantau batas pengeluaran per kategori setiap bulan dengan indikator status Normal, Peringatan, dan Kritis.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            "Data anggaran yang pernah dibuat tetap tersimpan aman dan dapat diakses kembali saat paket PRO aktif.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(onClick = onOpenProfile, modifier = Modifier.fillMaxWidth()) {
                            Text("Lihat paket di Profil")
                        }
                    }
                }
                return@Column
            }

            SaversSearchBar(
                value = state.query,
                onValueChange = onQueryChange,
                placeholder = "Cari kategori anggaran",
            )

            if (state.isLoading && state.budgets.isNotEmpty()) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50)))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SaversFilterPill("Per periode", state.filterByCurrentPeriod, { onTogglePeriodFilter(true) })
                SaversFilterPill("Semua", !state.filterByCurrentPeriod, { onTogglePeriodFilter(false) })
                if (state.filterByCurrentPeriod) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextButton(onClick = { onShiftFilterMonth(-1) }) { Text("‹") }
                        Text(
                            formatIndonesianPeriod(state.filterMonth, state.filterYear),
                            style = MaterialTheme.typography.labelLarge,
                        )
                        TextButton(onClick = { onShiftFilterMonth(1) }) { Text("›") }
                    }
                }
            }

            state.infoMessage?.let { message ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(message, Modifier.fillMaxWidth().padding(14.dp), color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.bodySmall)
                }
            }

            state.errorMessage?.let { message ->
                SaversErrorBanner(message = message, onRetry = onRefresh)
            }

            if (state.isLoading && state.budgets.isEmpty()) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (state.budgets.isEmpty() && state.errorMessage == null) {
                Box(
                    Modifier.fillMaxWidth().weight(1f).padding(bottom = inset.calculateBottomPadding() + 12.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    SaversEmptyStateCard(
                        title = "Belum ada anggaran bulanan",
                        description = "Tetapkan batas pengeluaran per kategori agar pengeluaran bulanan lebih terkendali.",
                        actionLabel = "Buat anggaran",
                        onAction = onOpenCreate,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(top = 2.dp, bottom = inset.calculateBottomPadding() + 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.budgets, key = { it.id }) { item ->
                        BudgetCard(
                            item = item,
                            onEdit = { onOpenEdit(item) },
                            onDelete = { onRequestDelete(item) },
                        )
                    }
                }
            }
        }
    }

    if (state.isFormDialogVisible) {
        BudgetFormDialog(
            state = state,
            onDismiss = onCloseForm,
            onCategoryChange = onCategoryChange,
            onFormMonthChange = onFormMonthChange,
            onFormYearChange = onFormYearChange,
            onLimitAmountChange = onLimitAmountChange,
            onWarningPercentChange = onWarningPercentChange,
            onCriticalPercentChange = onCriticalPercentChange,
            onSave = onSaveBudget,
        )
    }

    state.deletingBudget?.let { item ->
        AlertDialog(
            onDismissRequest = onDismissDelete,
            title = { Text("Hapus anggaran bulanan?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Anggaran kategori \"${item.categoryName}\" untuk periode ${formatIndonesianPeriod(item.periodMonth, item.periodYear)} akan dihapus. Transaksi pengeluaran tidak ikut terhapus.",
                    )
                    state.deleteErrorMessage?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onConfirmDelete,
                    enabled = !state.isDeleting,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) {
                    if (state.isDeleting) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Hapus")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDelete, enabled = !state.isDeleting) { Text("Batal") }
            },
        )
    }
}

@Composable
private fun BudgetCard(
    item: MonthlyBudgetItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val (statusLabel, statusBg, statusFg, barColor) = when (item.alertStatus) {
        "CRITICAL" -> Quadruple(
            "Kritis",
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            MaterialTheme.colorScheme.error,
        )
        "WARNING" -> Quadruple(
            "Peringatan",
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
            MaterialTheme.colorScheme.tertiary,
        )
        else -> Quadruple(
            "Normal",
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            MaterialTheme.colorScheme.primary,
        )
    }

    val remainingValue = item.remainingAmount.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val dotColor = parseHexColor(item.categoryColorHex) ?: MaterialTheme.colorScheme.primary

    SaversCard(
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(18.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(dotColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(Modifier.size(14.dp).clip(CircleShape).background(dotColor))
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(item.categoryName, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text(formatIndonesianPeriod(item.periodMonth, item.periodYear), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(color = statusBg, shape = RoundedCornerShape(50)) {
                    Text(
                        text = statusLabel,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = statusFg,
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (item.usagePercent / 100.0).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = barColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "Terpakai ${formatRupiah(item.spentAmount)} / ${formatRupiah(item.limitAmount)}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${formatPercent(item.usagePercent)}%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = barColor,
                )
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                val remText = if (remainingValue < BigDecimal.ZERO) {
                    "Melebihi ${formatRupiah(remainingValue.abs().toPlainString())}"
                } else {
                    "Sisa ${formatRupiah(item.remainingAmount)}"
                }
                Text(
                    text = remText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (remainingValue < BigDecimal.ZERO) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Ambang ${formatPercent(item.warningPercent)}% / ${formatPercent(item.criticalPercent)}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onEdit) {
                    Text("Edit", style = MaterialTheme.typography.labelMedium)
                }
                TextButton(onClick = onDelete, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                    Text("Hapus", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun BudgetFormDialog(
    state: BudgetsUiState,
    onDismiss: () -> Unit,
    onCategoryChange: (String) -> Unit,
    onFormMonthChange: (Int) -> Unit,
    onFormYearChange: (String) -> Unit,
    onLimitAmountChange: (String) -> Unit,
    onWarningPercentChange: (String) -> Unit,
    onCriticalPercentChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    val form = state.form
    var catMenuExpanded by remember { mutableStateOf(false) }
    var monthMenuExpanded by remember { mutableStateOf(false) }
    val selectedCategoryName = state.expenseCategories.firstOrNull { it.id == form.categoryId }?.name.orEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = if (form.isEditMode) "Edit anggaran bulanan" else "Tambah anggaran bulanan",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                state.formErrorMessage?.let { SaversErrorBanner(message = it) }

                Box {
                    SaversDialogSelectField(
                        label = "Kategori pengeluaran",
                        valueText = selectedCategoryName,
                        placeholder = "Pilih kategori pengeluaran",
                        errorMessage = form.categoryError,
                        onClick = { catMenuExpanded = true },
                    )
                    DropdownMenu(expanded = catMenuExpanded, onDismissRequest = { catMenuExpanded = false }) {
                        state.expenseCategories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.name) },
                                onClick = {
                                    onCategoryChange(cat.id)
                                    catMenuExpanded = false
                                },
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(Modifier.weight(1.1f)) {
                        SaversDialogSelectField(
                            label = "Bulan",
                            valueText = MONTH_NAMES_ID.getOrNull(form.periodMonth - 1).orEmpty(),
                            placeholder = "Bulan",
                            onClick = { monthMenuExpanded = true },
                        )
                        DropdownMenu(expanded = monthMenuExpanded, onDismissRequest = { monthMenuExpanded = false }) {
                            MONTH_NAMES_ID.forEachIndexed { idx, name ->
                                DropdownMenuItem(
                                    text = { Text(name) },
                                    onClick = {
                                        onFormMonthChange(idx + 1)
                                        monthMenuExpanded = false
                                    },
                                )
                            }
                        }
                    }
                    SaversDialogTextField(
                        label = "Tahun",
                        value = form.periodYear,
                        onValueChange = onFormYearChange,
                        placeholder = "2026",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.9f),
                    )
                }
                form.periodError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                SaversDialogTextField(
                    label = "Batas anggaran",
                    value = form.limitAmount,
                    onValueChange = onLimitAmountChange,
                    placeholder = "Contoh: Rp2.000.000",
                    visualTransformation = RupiahInputVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    errorMessage = form.amountError,
                )

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SaversDialogTextField(
                        label = "Peringatan (%)",
                        value = form.warningPercent,
                        onValueChange = onWarningPercentChange,
                        placeholder = "80",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    SaversDialogTextField(
                        label = "Kritis (%)",
                        value = form.criticalPercent,
                        onValueChange = onCriticalPercentChange,
                        placeholder = "100",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                }
                form.alertRulesError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSave,
                enabled = !state.isSaving,
                shape = RoundedCornerShape(50),
                modifier = Modifier.height(46.dp),
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text(if (form.isEditMode) "Simpan" else "Simpan anggaran")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !state.isSaving) {
                Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
    )
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

private fun parseHexColor(hex: String?): Color? {
    if (hex.isNullOrBlank()) return null
    return runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrNull()
}

private fun formatRupiah(raw: String): String {
    val amount = raw.toBigDecimalOrNull() ?: BigDecimal.ZERO
    return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 2
    }.format(amount)
}

private fun formatPercent(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else String.format(Locale.US, "%.1f", value)
