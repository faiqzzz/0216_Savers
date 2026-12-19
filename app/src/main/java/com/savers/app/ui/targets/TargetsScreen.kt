package com.savers.app.ui.targets

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.savers.app.data.repository.SavingTarget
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
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier.fillMaxSize(), containerColor = MaterialTheme.colorScheme.background) { inset ->
        Column(Modifier.fillMaxSize().padding(inset).padding(horizontal = 18.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = onBack) { Text("‹ Beranda") }
                Text("Target tabungan", style = MaterialTheme.typography.titleLarge)
                Button(onClick = onOpenCreate) { Text("+ Target") }
            }
            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Cari target") },
                trailingIcon = if (state.query.isNotEmpty()) {
                    { TextButton(onClick = { onQueryChange("") }) { Text("✕") } }
                } else {
                    null
                },
                singleLine = true,
            )
            if (state.isLoading && state.targets.isNotEmpty()) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = state.statusFilter == null, onClick = { onStatusFilterChange(null) }, label = { Text("Semua") })
                FilterChip(selected = state.statusFilter == "ACTIVE", onClick = { onStatusFilterChange("ACTIVE") }, label = { Text("Aktif") })
                FilterChip(selected = state.statusFilter == "COMPLETED", onClick = { onStatusFilterChange("COMPLETED") }, label = { Text("Selesai") })
                FilterChip(selected = state.statusFilter == "PAUSED", onClick = { onStatusFilterChange("PAUSED") }, label = { Text("Dijeda") })
            }
            state.errorMessage?.let { message ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(message, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onErrorContainer)
                        TextButton(onClick = onRefresh) { Text("Ulangi") }
                    }
                }
            }
            if (state.isLoading && state.targets.isEmpty()) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else if (state.targets.isEmpty() && state.errorMessage == null) {
                Card(Modifier.fillMaxWidth().weight(1f), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Belum ada target tabungan", style = MaterialTheme.typography.titleMedium)
                        Text("Buat target pertama untuk mulai merencanakan tabungan.", modifier = Modifier.padding(top = 6.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(onClick = onOpenCreate, modifier = Modifier.padding(top = 16.dp)) { Text("Buat target") }
                    }
                }
            } else {
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(target.title, style = MaterialTheme.typography.titleMedium)
                    Text(target.categoryName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(color = if (target.status == "ACTIVE") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(50)) {
                    Text(target.status.toUiStatus(), Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelSmall)
                }
            }
            Text("${formatRupiah(target.currentAmount)} dari ${formatRupiah(target.targetAmount)}", style = MaterialTheme.typography.bodyMedium)
            LinearProgressIndicator(progress = { target.progressPercentage / 100f }, modifier = Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${target.progressPercentage.toInt()}% · Sisa ${formatRupiah(target.remainingAmount)}", style = MaterialTheme.typography.labelSmall)
                Text("Tenggat ${formatDisplayDateIndonesian(target.deadline)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (target.customFields.isNotEmpty()) {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    target.customFields.forEach { (key, value) ->
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                            Text("$key: $value", Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onEdit) { Text("Edit") }
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text("Hapus") }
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
        val todayJakarta = LocalDate.now(ZoneId.of("Asia/Jakarta"))
        val minSelectableMillis = localDateToUtcMillis(todayJakarta)
        val initialDate = runCatching { LocalDate.parse(form.deadline.trim()) }.getOrNull()
            ?.takeUnless { it.isBefore(todayJakarta) }
            ?: todayJakarta
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = localDateToUtcMillis(initialDate),
            yearRange = todayJakarta.year..(todayJakarta.year + 50),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= minSelectableMillis
                override fun isSelectableYear(year: Int): Boolean = year >= todayJakarta.year
            },
        )
        val isSelectedDateValid = datePickerState.selectedDateMillis?.let { it >= minSelectableMillis } == true
        DatePickerDialog(
            onDismissRequest = { isDatePickerOpen = false },
            confirmButton = {
                TextButton(
                    enabled = isSelectedDateValid,
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            if (millis >= minSelectableMillis) {
                                onDeadlineSelected(utcMillisToLocalDate(millis).toString())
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
        title = { Text(if (form.isEditMode) "Edit target tabungan" else "Buat target tabungan") },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = form.title,
                    onValueChange = onTitleChange,
                    label = { Text("Nama target") },
                    singleLine = true,
                    isError = form.titleError != null,
                    supportingText = form.titleError?.let { { Text(it) } },
                    modifier = Modifier.fillMaxWidth(),
                )

                Text("Kategori tabungan", style = MaterialTheme.typography.labelLarge)
                Box {
                    OutlinedButton(onClick = { categoryMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            selectedCategory?.let { cat ->
                                val tag = if (cat.isDefault) "Bawaan" else "Pribadi"
                                "${cat.name} ($tag)"
                            } ?: "Pilih kategori tabungan",
                        )
                    }
                    DropdownMenu(expanded = categoryMenuExpanded, onDismissRequest = { categoryMenuExpanded = false }) {
                        state.categories.forEach { category ->
                            val tag = if (category.isDefault) "Bawaan" else "Pribadi"
                            DropdownMenuItem(
                                text = { Text("${category.name} ($tag)") },
                                onClick = { onCategoryChange(category.id); categoryMenuExpanded = false },
                            )
                        }
                    }
                }
                form.categoryError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

                OutlinedTextField(
                    value = form.targetAmount,
                    onValueChange = onAmountChange,
                    label = { Text("Nominal target") },
                    placeholder = { Text("Rp3.000.000") },
                    visualTransformation = rupiahTransformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    isError = form.amountError != null,
                    supportingText = {
                        Text(form.amountError ?: "Masukkan angka; gunakan koma untuk desimal (maks. 2 digit).")
                    },
                    modifier = Modifier.fillMaxWidth(),
                )

                Text("Tenggat waktu", style = MaterialTheme.typography.labelLarge)
                OutlinedButton(onClick = { isDatePickerOpen = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        if (form.deadline.isBlank()) "Pilih tanggal tenggat"
                        else formatDisplayDateIndonesian(form.deadline),
                    )
                }
                form.deadlineError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

                if (form.isEditMode) {
                    Text("Status target", style = MaterialTheme.typography.labelLarge)
                    if (form.originalStatus == "COMPLETED") {
                        Text(
                            "Target ini berstatus Selesai secara otomatis saat saldo mencapai nominal target. Anda dapat mengubah status ke Aktif/Dijeda jika menaikkan nominal target.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = form.status == "ACTIVE", onClick = { onStatusChange("ACTIVE") }, label = { Text("Aktif") })
                        FilterChip(selected = form.status == "PAUSED", onClick = { onStatusChange("PAUSED") }, label = { Text("Dijeda") })
                    }
                    form.statusError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                }

                Text("Field dinamis (opsional)", style = MaterialTheme.typography.labelLarge)
                if (form.customFields.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        form.customFields.forEach { (key, value) ->
                            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("$key: $value", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                                    TextButton(onClick = { onRemoveCustomField(key) }) { Text("Hapus") }
                                }
                            }
                        }
                    }
                }

                Box {
                    OutlinedButton(onClick = { customKeyMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Nama field: ${form.selectedPresetKey}")
                    }
                    DropdownMenu(expanded = customKeyMenuExpanded, onDismissRequest = { customKeyMenuExpanded = false }) {
                        TargetCustomFieldPresets.SUGGESTED_KEYS.forEach { preset ->
                            DropdownMenuItem(
                                text = { Text(preset) },
                                onClick = { onSelectPresetKey(preset); customKeyMenuExpanded = false },
                            )
                        }
                        DropdownMenuItem(
                            text = { Text(TargetCustomFieldPresets.MANUAL_OPTION) },
                            onClick = { onSelectPresetKey(TargetCustomFieldPresets.MANUAL_OPTION); customKeyMenuExpanded = false },
                        )
                    }
                }

                if (form.isManualCustomKey) {
                    OutlinedTextField(
                        value = form.manualCustomKey,
                        onValueChange = onManualCustomKeyChange,
                        label = { Text("Nama field manual") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = form.customValue,
                        onValueChange = onCustomValueChange,
                        label = { Text("Nilai field") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onAddCustomField) { Text("+ Tambah") }
                }

                form.customFieldError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                state.formErrorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
            }
        },
        confirmButton = {
            Button(onClick = onSave, enabled = !state.isCreating && (state.categories.isNotEmpty() || form.categoryId != null)) {
                if (state.isCreating) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text(if (form.isEditMode) "Simpan perubahan" else "Simpan target")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !state.isCreating) { Text("Batal") } },
    )
}

private fun String.toUiStatus() = when (this) { "ACTIVE" -> "Aktif"; "COMPLETED" -> "Selesai"; else -> "Dijeda" }
private fun formatRupiah(raw: String): String = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
    minimumFractionDigits = 0
    maximumFractionDigits = 2
}.format(raw.toBigDecimalOrNull() ?: BigDecimal.ZERO)
