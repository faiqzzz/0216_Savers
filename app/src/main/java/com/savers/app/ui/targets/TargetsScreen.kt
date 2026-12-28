package com.savers.app.ui.targets

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import com.savers.app.data.repository.SavingTarget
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
import com.savers.app.ui.theme.ForestEmerald
import com.savers.app.ui.theme.MintPillSurface
import com.savers.app.ui.theme.MintPillText
import com.savers.app.ui.theme.PureWhite
import com.savers.app.ui.theme.WarmGoldContainerLight
import com.savers.app.ui.theme.WarmGoldOnContainerLight
import com.savers.app.viewmodel.TargetCustomFieldPresets
import com.savers.app.viewmodel.TargetsUiState
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

@Composable
fun TargetsScreen(
    state: TargetsUiState,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onStatusFilterChange: (String?) -> Unit,
    onRefresh: () -> Unit,
    onOpenCreate: () -> Unit,
    onOpenEdit: (SavingTarget) -> Unit,
    onRequestDelete: (SavingTarget) -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    onCloseCreate: () -> Unit,
    onTitleChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onDeadlineSelected: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onSelectPresetKey: (String) -> Unit,
    onManualCustomKeyChange: (String) -> Unit,
    onCustomValueChange: (String) -> Unit,
    onAddCustomField: () -> Unit,
    onRemoveCustomField: (String) -> Unit,
    onSaveTarget: () -> Unit,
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
                title = "Target tabungan",
                onBack = onBack,
                trailing = {
                    SaversCircleIconButton(
                        contentDescription = "Buat target baru",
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
                placeholder = "Cari target tabungan",
            )

            if (state.isLoading && state.targets.isNotEmpty()) {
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
                SaversFilterPill("Semua", state.statusFilter == null, { onStatusFilterChange(null) })
                SaversFilterPill("Aktif", state.statusFilter == "ACTIVE", { onStatusFilterChange("ACTIVE") })
                SaversFilterPill("Selesai", state.statusFilter == "COMPLETED", { onStatusFilterChange("COMPLETED") })
                SaversFilterPill("Dijeda", state.statusFilter == "PAUSED", { onStatusFilterChange("PAUSED") })
            }

            state.errorMessage?.let { message ->
                SaversErrorBanner(message = message, onRetry = onRefresh)
            }

            if (state.isLoading && state.targets.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(bottom = 100.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (state.targets.isEmpty() && state.errorMessage == null) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(bottom = 100.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    SaversEmptyStateCard(
                        title = "Belum ada target tabungan",
                        description = "Buat target pertama Anda untuk mulai merencanakan tabungan secara terukur.",
                        actionLabel = "Buat target",
                        onAction = onOpenCreate,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(top = 2.dp, bottom = 112.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.targets, key = { it.id }) { target ->
                        TargetCard(
                            target = target,
                            onEdit = { onOpenEdit(target) },
                            onDelete = { onRequestDelete(target) },
                        )
                    }
                }
            }
        }

        SaversFloatingBottomBar(
            selectedTab = SaversNavTab.TARGETS,
            onSelectTab = onNavigateTab,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
    if (state.isCreateDialogVisible) {
        TargetFormDialog(
            state = state,
            onDismiss = onCloseCreate,
            onTitleChange = onTitleChange,
            onCategoryChange = onCategoryChange,
            onAmountChange = onAmountChange,
            onDeadlineSelected = onDeadlineSelected,
            onStatusChange = onStatusChange,
            onSelectPresetKey = onSelectPresetKey,
            onManualCustomKeyChange = onManualCustomKeyChange,
            onCustomValueChange = onCustomValueChange,
            onAddCustomField = onAddCustomField,
            onRemoveCustomField = onRemoveCustomField,
            onSave = onSaveTarget,
        )
    }
    state.deletingTarget?.let { target ->
        AlertDialog(
            onDismissRequest = onDismissDelete,
            title = { Text("Hapus target tabungan?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Target \"${target.title}\" akan dihapus secara permanen. Target yang sudah memiliki riwayat setoran tidak dapat dihapus.")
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
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onError,
                        )
                    } else {
                        Text("Hapus")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDelete, enabled = !state.isDeleting) {
                    Text("Batal")
                }
            },
        )
    }
}

@Composable
private fun TargetCard(target: SavingTarget, onEdit: () -> Unit, onDelete: () -> Unit) {
    SaversCard(
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(18.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = target.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = target.categoryName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val (statusBg, statusFg) = when (target.status) {
                    "ACTIVE" -> MintPillSurface to MintPillText
                    "PAUSED" -> WarmGoldContainerLight to WarmGoldOnContainerLight
                    "COMPLETED" -> ForestEmerald to PureWhite
                    else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
                }
                Surface(
                    color = statusBg,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = target.status.toUiStatus(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = statusFg,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }

            Text(
                text = "${formatRupiah(target.currentAmount)} dari ${formatRupiah(target.targetAmount)}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )

            LinearProgressIndicator(
                progress = { (target.progressPercentage / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "${target.progressPercentage.toInt()}% · Sisa ${formatRupiah(target.remainingAmount)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Tenggat ${formatDisplayDateIndonesian(target.deadline)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (target.customFields.isNotEmpty()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    target.customFields.forEach { (key, value) ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = "$key: $value",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TargetFormDialog(
    state: TargetsUiState,
    onDismiss: () -> Unit,
    onTitleChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onDeadlineSelected: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onSelectPresetKey: (String) -> Unit,
    onManualCustomKeyChange: (String) -> Unit,
    onCustomValueChange: (String) -> Unit,
    onAddCustomField: () -> Unit,
    onRemoveCustomField: (String) -> Unit,
    onSave: () -> Unit,
) {
    val form = state.form
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    var customKeyMenuExpanded by remember { mutableStateOf(false) }
    var isDatePickerOpen by remember { mutableStateOf(false) }

    val rupiahTransformation = remember { RupiahInputVisualTransformation() }
    val selectedCategory = state.categories.firstOrNull { it.id == form.categoryId }

    if (isDatePickerOpen) {
        val todayJakarta = maxOf(LocalDate.now(ZoneId.of("Asia/Jakarta")), LocalDate.now())
        val initialDate = runCatching { LocalDate.parse(form.deadline.trim()) }.getOrNull()
            ?.takeUnless { it.isBefore(todayJakarta) }
            ?: todayJakarta
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = localDateToUtcMillis(initialDate),
            yearRange = todayJakarta.year..(todayJakarta.year + 50),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    !utcMillisToLocalDate(utcTimeMillis).isBefore(todayJakarta)
                override fun isSelectableYear(year: Int): Boolean = year >= todayJakarta.year
            },
        )
        val isSelectedDateValid = datePickerState.selectedDateMillis?.let {
            !utcMillisToLocalDate(it).isBefore(todayJakarta)
        } == true
        DatePickerDialog(
            onDismissRequest = { isDatePickerOpen = false },
            confirmButton = {
                TextButton(
                    enabled = isSelectedDateValid,
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = utcMillisToLocalDate(millis)
                            if (!picked.isBefore(todayJakarta)) {
                                onDeadlineSelected(picked.toString())
                            }
                        }
                        isDatePickerOpen = false
                    },
                ) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { isDatePickerOpen = false }) { Text("Batal") }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    AlertDialog(
        onDismissRequest = { if (!state.isCreating) onDismiss() },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = if (form.isEditMode) "Edit target tabungan" else "Buat target tabungan",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                SaversDialogTextField(
                    label = "Nama target",
                    value = form.title,
                    onValueChange = onTitleChange,
                    placeholder = "Contoh: Dana Darurat",
                    errorMessage = form.titleError,
                )

                Box {
                    SaversDialogSelectField(
                        label = "Kategori tabungan",
                        valueText = selectedCategory?.name.orEmpty(),
                        placeholder = "Pilih kategori tabungan",
                        errorMessage = form.categoryError,
                        onClick = { categoryMenuExpanded = true },
                    )
                    DropdownMenu(
                        expanded = categoryMenuExpanded,
                        onDismissRequest = { categoryMenuExpanded = false },
                    ) {
                        state.categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = {
                                    onCategoryChange(category.id)
                                    categoryMenuExpanded = false
                                },
                            )
                        }
                    }
                }

                SaversDialogTextField(
                    label = "Nominal target",
                    value = form.targetAmount,
                    onValueChange = onAmountChange,
                    placeholder = "Contoh: Rp3.000.000",
                    visualTransformation = rupiahTransformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    errorMessage = form.amountError,
                )

                SaversDialogSelectField(
                    label = "Tenggat waktu",
                    valueText = if (form.deadline.isBlank()) "" else formatDisplayDateIndonesian(form.deadline),
                    placeholder = "Pilih tanggal tenggat",
                    errorMessage = form.deadlineError,
                    onClick = { isDatePickerOpen = true },
                )

                if (form.isEditMode) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Status target",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (form.originalStatus == "COMPLETED") {
                            Text(
                                text = "Status Selesai ditetapkan otomatis saat saldo mencapai target. Naikkan nominal target jika ingin mengaktifkan kembali.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SaversFilterPill("Aktif", form.status == "ACTIVE", { onStatusChange("ACTIVE") })
                            SaversFilterPill("Dijeda", form.status == "PAUSED", { onStatusChange("PAUSED") })
                        }
                        form.statusError?.let {
                            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Informasi tambahan (opsional)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (form.customFields.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            form.customFields.forEach { (key, value) ->
                                Surface(
                                    color = MaterialTheme.colorScheme.background,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "$key: $value",
                                            modifier = Modifier.weight(1f),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        TextButton(onClick = { onRemoveCustomField(key) }) {
                                            Text("Hapus", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Box {
                        SaversDialogSelectField(
                            label = "",
                            valueText = form.selectedPresetKey,
                            placeholder = "Pilih jenis catatan",
                            onClick = { customKeyMenuExpanded = true },
                        )
                        DropdownMenu(
                            expanded = customKeyMenuExpanded,
                            onDismissRequest = { customKeyMenuExpanded = false },
                        ) {
                            TargetCustomFieldPresets.SUGGESTED_KEYS.forEach { preset ->
                                DropdownMenuItem(
                                    text = { Text(preset) },
                                    onClick = {
                                        onSelectPresetKey(preset)
                                        customKeyMenuExpanded = false
                                    },
                                )
                            }
                            DropdownMenuItem(
                                text = { Text(TargetCustomFieldPresets.MANUAL_OPTION) },
                                onClick = {
                                    onSelectPresetKey(TargetCustomFieldPresets.MANUAL_OPTION)
                                    customKeyMenuExpanded = false
                                },
                            )
                        }
                    }

                    if (form.isManualCustomKey) {
                        SaversDialogTextField(
                            label = "",
                            value = form.manualCustomKey,
                            onValueChange = onManualCustomKeyChange,
                            placeholder = "Nama kolom tambahan",
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SaversDialogTextField(
                            label = "",
                            value = form.customValue,
                            onValueChange = onCustomValueChange,
                            placeholder = "Isi keterangan",
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = onAddCustomField) {
                            Text("+ Tambah", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    form.customFieldError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }

                state.formErrorMessage?.let {
                    SaversErrorBanner(message = it)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSave,
                enabled = !state.isCreating && (state.categories.isNotEmpty() || form.categoryId != null),
                shape = RoundedCornerShape(50),
                modifier = Modifier.height(46.dp),
            ) {
                if (state.isCreating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Text(if (form.isEditMode) "Simpan" else "Simpan target")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !state.isCreating) {
                Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
    )
}

private fun String.toUiStatus() = when (this) { "ACTIVE" -> "Aktif"; "COMPLETED" -> "Selesai"; else -> "Dijeda" }
private fun formatRupiah(raw: String): String = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
    minimumFractionDigits = 0
    maximumFractionDigits = 2
}.format(raw.toBigDecimalOrNull() ?: BigDecimal.ZERO)
