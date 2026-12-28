package com.savers.app.ui.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.savers.app.data.repository.TransactionItem
import com.savers.app.ui.components.ArrowDownLeftGlyphIcon
import com.savers.app.ui.components.ArrowUpRightGlyphIcon
import com.savers.app.ui.components.PlusGlyphIcon
import com.savers.app.ui.components.SaversCard
import com.savers.app.ui.components.SaversCircleIconButton
import com.savers.app.ui.components.SaversDialogSelectField
import com.savers.app.ui.components.SaversDialogTextField
import com.savers.app.ui.components.SaversEmptyStateCard
import com.savers.app.ui.components.SaversErrorBanner
import com.savers.app.ui.components.SaversFilterPill
import com.savers.app.ui.components.SaversFloatingBottomBar
import com.savers.app.ui.components.SaversNavTab
import com.savers.app.ui.components.SaversSearchBar
import com.savers.app.ui.components.SaversTopBar
import com.savers.app.ui.components.TargetGlyphIcon
import com.savers.app.ui.targets.RupiahInputVisualTransformation
import com.savers.app.ui.theme.ForestEmerald
import com.savers.app.ui.theme.MintPillSurface
import com.savers.app.ui.theme.MintPillText
import com.savers.app.ui.theme.PureWhite
import com.savers.app.viewmodel.TransactionsUiState
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TransactionsScreen(
    state: TransactionsUiState,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onTypeFilterChange: (String?) -> Unit,
    onRefresh: () -> Unit,
    onOpenCreate: () -> Unit,
    onOpenEdit: (TransactionItem) -> Unit,
    onCloseForm: () -> Unit,
    onTypeChange: (String) -> Unit,
    onTargetChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSaveTransaction: () -> Unit,
    onRequestDelete: (TransactionItem) -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    onNavigateTab: (SaversNavTab) -> Unit = { tab -> if (tab == SaversNavTab.DASHBOARD) onBack() },
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SaversTopBar(
                title = "Transaksi",
                onBack = onBack,
                trailing = {
                    SaversCircleIconButton(
                        contentDescription = "Catat transaksi baru",
                        onClick = onOpenCreate,
                        containerColor = ForestEmerald,
                        contentColor = PureWhite,
                    ) { tint ->
                        PlusGlyphIcon(tint = tint, size = 18.dp)
                    }
                },
            )

            SaversSearchBar(
                value = state.query,
                onValueChange = onQueryChange,
                placeholder = "Cari catatan transaksi",
            )

            if (state.isLoading && state.transactions.isNotEmpty()) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50)),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SaversFilterPill("Semua", state.typeFilter == null, { onTypeFilterChange(null) })
                SaversFilterPill("Setoran", state.typeFilter == "DEPOSIT", { onTypeFilterChange("DEPOSIT") })
                SaversFilterPill("Pemasukan", state.typeFilter == "INCOME", { onTypeFilterChange("INCOME") })
                SaversFilterPill("Pengeluaran", state.typeFilter == "EXPENSE", { onTypeFilterChange("EXPENSE") })
            }

            state.errorMessage?.let { message ->
                SaversErrorBanner(message = message, onRetry = onRefresh)
            }

            if (state.isLoading && state.transactions.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(bottom = 100.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (state.transactions.isEmpty() && state.errorMessage == null) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(bottom = 100.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    SaversEmptyStateCard(
                        title = "Belum ada transaksi",
                        description = "Catat setoran target, pemasukan, atau pengeluaran pertama Anda.",
                        actionLabel = "Catat transaksi",
                        onAction = onOpenCreate,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(top = 2.dp, bottom = 112.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.transactions, key = { it.id }) { item ->
                        TransactionCard(
                            item = item,
                            onEdit = { onOpenEdit(item) },
                            onDelete = { onRequestDelete(item) },
                        )
                    }
                }
            }
        }

        SaversFloatingBottomBar(
            selectedTab = SaversNavTab.TRANSACTIONS,
            onSelectTab = onNavigateTab,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }

    if (state.isFormDialogVisible) {
        TransactionFormDialog(
            state = state,
            onDismiss = onCloseForm,
            onTypeChange = onTypeChange,
            onTargetChange = onTargetChange,
            onCategoryChange = onCategoryChange,
            onAmountChange = onAmountChange,
            onNoteChange = onNoteChange,
            onSave = onSaveTransaction,
        )
    }

    state.deletingTransaction?.let { item ->
        AlertDialog(
            onDismissRequest = onDismissDelete,
            title = { Text("Hapus transaksi?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val desc = item.note?.takeIf { it.isNotBlank() } ?: item.categoryName
                    val extra = if (item.type == "DEPOSIT") " Saldo target terkait akan disesuaikan otomatis." else ""
                    Text("${item.type.toUiType()} sebesar ${formatRupiah(item.amount)} ($desc) akan dihapus permanen.$extra")
                    state.deleteErrorMessage?.let { message ->
                        Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onConfirmDelete,
                    enabled = !state.isDeleting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    if (state.isDeleting) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onError)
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
private fun TransactionCard(item: TransactionItem, onEdit: () -> Unit, onDelete: () -> Unit) {
    val isPositive = item.type != "EXPENSE"
    val amountColor = if (isPositive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
    val prefix = if (isPositive) "+" else "-"
    val iconBg = if (isPositive) MintPillSurface else MaterialTheme.colorScheme.surfaceVariant
    val iconTint = if (isPositive) MintPillText else MaterialTheme.colorScheme.onSurfaceVariant

    SaversCard(
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(iconBg),
                    contentAlignment = Alignment.Center,
                ) {
                    when (item.type) {
                        "DEPOSIT" -> TargetGlyphIcon(tint = iconTint, size = 18.dp)
                        "INCOME" -> ArrowDownLeftGlyphIcon(tint = iconTint, size = 16.dp)
                        else -> ArrowUpRightGlyphIcon(tint = iconTint, size = 16.dp)
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = item.note?.takeIf { it.isNotBlank() } ?: item.categoryName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    val subtitle = buildList {
                        add(item.categoryName)
                        item.targetTitle?.let { add(it) }
                    }.joinToString(" · ")
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Text(
                    text = "$prefix${formatRupiah(item.amount)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = amountColor,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${item.type.toUiType()} · ${formatTimestampJakarta(item.transactionDate)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row {
                    TextButton(onClick = onEdit) {
                        Text("Edit", style = MaterialTheme.typography.labelMedium)
                    }
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) {
                        Text("Hapus", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionFormDialog(
    state: TransactionsUiState,
    onDismiss: () -> Unit,
    onTypeChange: (String) -> Unit,
    onTargetChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    val form = state.form
    var targetExpanded by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }
    val rupiahTransformation = remember { RupiahInputVisualTransformation() }

    val matchingCategories = state.categoriesForType(form.type)
    val selectedCategory = matchingCategories.firstOrNull { it.id == form.categoryId }
    val availableTargets = if (form.isEditMode) state.targets else state.activeTargets
    val selectedTarget = state.targets.firstOrNull { it.id == form.targetId }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = if (form.isEditMode) "Edit transaksi" else "Catat transaksi",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                state.formErrorMessage?.let { SaversErrorBanner(message = it) }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Tipe transaksi", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SaversFilterPill("Setoran", form.type == "DEPOSIT", { onTypeChange("DEPOSIT") })
                        SaversFilterPill("Pemasukan", form.type == "INCOME", { onTypeChange("INCOME") })
                        SaversFilterPill("Pengeluaran", form.type == "EXPENSE", { onTypeChange("EXPENSE") })
                    }
                }

                if (form.type == "DEPOSIT") {
                    Box {
                        SaversDialogSelectField(
                            label = "Target tabungan",
                            valueText = selectedTarget?.let { "${it.title} · Sisa ${formatRupiah(it.remainingAmount)}" }.orEmpty(),
                            placeholder = if (availableTargets.isEmpty()) "Belum ada target aktif" else "Pilih target tabungan",
                            errorMessage = form.targetError,
                            onClick = { targetExpanded = true },
                        )
                        DropdownMenu(expanded = targetExpanded, onDismissRequest = { targetExpanded = false }) {
                            availableTargets.forEach { target ->
                                DropdownMenuItem(
                                    text = { Text("${target.title} (${target.status.toTargetLabel()} · Sisa ${formatRupiah(target.remainingAmount)})") },
                                    onClick = {
                                        onTargetChange(target.id)
                                        targetExpanded = false
                                    },
                                )
                            }
                        }
                    }
                }

                if (form.type == "DEPOSIT") {
                    SaversDialogSelectField(
                        label = "Kategori (mengikuti target)",
                        valueText = selectedTarget?.categoryName ?: selectedCategory?.name.orEmpty(),
                        placeholder = "Otomatis mengikuti target",
                        errorMessage = form.categoryError,
                        enabled = false,
                        onClick = {},
                    )
                } else {
                    Box {
                        SaversDialogSelectField(
                            label = "Kategori",
                            valueText = selectedCategory?.name.orEmpty(),
                            placeholder = "Pilih kategori",
                            errorMessage = form.categoryError,
                            onClick = { categoryExpanded = true },
                        )
                        DropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                            matchingCategories.forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(category.name) },
                                    onClick = {
                                        onCategoryChange(category.id)
                                        categoryExpanded = false
                                    },
                                )
                            }
                        }
                    }
                }

                SaversDialogTextField(
                    label = "Nominal",
                    value = form.amount,
                    onValueChange = onAmountChange,
                    placeholder = "Contoh: Rp250.000",
                    visualTransformation = rupiahTransformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    errorMessage = form.amountError,
                )

                SaversDialogTextField(
                    label = "Catatan (opsional)",
                    value = form.note,
                    onValueChange = onNoteChange,
                    placeholder = "Tambahkan keterangan singkat",
                    singleLine = false,
                    maxLines = 3,
                    errorMessage = form.noteError,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onSave,
                enabled = !state.isSaving,
                shape = RoundedCornerShape(50),
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text(if (form.isEditMode) "Simpan" else "Simpan transaksi")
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

private fun String.toUiType(): String = when (this) {
    "DEPOSIT" -> "Setoran"
    "INCOME" -> "Pemasukan"
    "EXPENSE" -> "Pengeluaran"
    else -> this
}

private fun String.toTargetLabel(): String = when (this) {
    "ACTIVE" -> "Aktif"
    "COMPLETED" -> "Selesai"
    "PAUSED" -> "Dijeda"
    else -> this
}

private fun formatRupiah(raw: String): String {
    val amount = raw.toBigDecimalOrNull() ?: BigDecimal.ZERO
    return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 2
    }.format(amount)
}

private val JAKARTA_ZONE: ZoneId = ZoneId.of("Asia/Jakarta")
private val TIMESTAMP_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))

private fun formatTimestampJakarta(iso: String): String =
    runCatching { Instant.parse(iso).atZone(JAKARTA_ZONE).format(TIMESTAMP_FORMATTER) + " WIB" }
        .getOrElse { iso }
