package com.savers.app.ui.targets

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.savers.app.data.repository.SavingTarget
import com.savers.app.viewmodel.TargetsUiState
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

@Composable
fun TargetsScreen(
    state: TargetsUiState,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onStatusFilterChange: (String?) -> Unit,
    onRefresh: () -> Unit,
    onOpenCreate: () -> Unit,
    onOpenEdit: (SavingTarget) -> Unit,
    onCloseCreate: () -> Unit,
    onTitleChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onDeadlineChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onCustomKeyChange: (String) -> Unit,
    onCustomValueChange: (String) -> Unit,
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
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = state.query, onValueChange = onQueryChange, modifier = Modifier.weight(1f), label = { Text("Cari target") }, singleLine = true)
                Button(onClick = onSearch) { Text("Cari") }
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
                    items(state.targets, key = { it.id }) { target -> TargetCard(target = target, onEdit = { onOpenEdit(target) }) }
                }
            }
        }
    }
    if (state.isCreateDialogVisible) {
        TargetFormDialog(state, onCloseCreate, onTitleChange, onCategoryChange, onAmountChange, onDeadlineChange, onStatusChange, onCustomKeyChange, onCustomValueChange, onSaveTarget)
    }
}

@Composable
private fun TargetCard(target: SavingTarget, onEdit: () -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(target.title, style = MaterialTheme.typography.titleMedium)
                    Text(target.categoryName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = if (target.status == "ACTIVE") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(50)) {
                        Text(target.status.toUiStatus(), Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelSmall)
                    }
                    TextButton(onClick = onEdit) { Text("Edit") }
                }
            }
            Text("${formatRupiah(target.currentAmount)} dari ${formatRupiah(target.targetAmount)}", style = MaterialTheme.typography.bodyMedium)
            LinearProgressIndicator(progress = { target.progressPercentage / 100f }, modifier = Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${target.progressPercentage.toInt()}% · Sisa ${formatRupiah(target.remainingAmount)}", style = MaterialTheme.typography.labelSmall)
                Text("Tenggat ${target.deadline}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun TargetFormDialog(
    state: TargetsUiState,
    onDismiss: () -> Unit,
    onTitleChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onDeadlineChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onCustomKeyChange: (String) -> Unit,
    onCustomValueChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    val selectedCategory = state.categories.firstOrNull { it.id == state.form.categoryId }
    AlertDialog(
        onDismissRequest = { if (!state.isCreating) onDismiss() },
        title = { Text(if (state.form.isEditMode) "Edit target tabungan" else "Buat target tabungan") },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = state.form.title, onValueChange = onTitleChange, label = { Text("Nama target") }, singleLine = true, isError = state.form.titleError != null, supportingText = state.form.titleError?.let { { Text(it) } })
                Box {
                    Button(onClick = { categoryMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) { Text(selectedCategory?.name ?: "Pilih kategori tabungan") }
                    DropdownMenu(expanded = categoryMenuExpanded, onDismissRequest = { categoryMenuExpanded = false }) {
                        state.categories.forEach { category -> DropdownMenuItem(text = { Text(category.name) }, onClick = { onCategoryChange(category.id); categoryMenuExpanded = false }) }
                    }
                }
                state.form.categoryError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                OutlinedTextField(value = state.form.targetAmount, onValueChange = onAmountChange, label = { Text("Nominal target (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, isError = state.form.amountError != null, supportingText = state.form.amountError?.let { { Text(it) } })
                OutlinedTextField(value = state.form.deadline, onValueChange = onDeadlineChange, label = { Text("Tenggat (YYYY-MM-DD)") }, singleLine = true, isError = state.form.deadlineError != null, supportingText = state.form.deadlineError?.let { { Text(it) } })
                if (state.form.isEditMode) {
                    Text("Status target", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = state.form.status == "ACTIVE", onClick = { onStatusChange("ACTIVE") }, label = { Text("Aktif") })
                        FilterChip(selected = state.form.status == "PAUSED", onClick = { onStatusChange("PAUSED") }, label = { Text("Dijeda") })
                    }
                    state.form.statusError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                }
                Text("Field dinamis (opsional)", style = MaterialTheme.typography.labelLarge)
                OutlinedTextField(value = state.form.customKey, onValueChange = onCustomKeyChange, label = { Text("Nama field, mis. Prioritas") }, singleLine = true)
                OutlinedTextField(value = state.form.customValue, onValueChange = onCustomValueChange, label = { Text("Nilai field, mis. Tinggi") }, singleLine = true)
                state.form.customFieldError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                state.formErrorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
            }
        },
        confirmButton = {
            Button(onClick = onSave, enabled = !state.isCreating && (state.categories.isNotEmpty() || state.form.categoryId != null)) {
                if (state.isCreating) CircularProgressIndicator()
                else Text(if (state.form.isEditMode) "Simpan perubahan" else "Simpan target")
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
