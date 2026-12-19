package com.savers.app.ui.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import com.savers.app.data.repository.CategoryItem
import com.savers.app.viewmodel.CategoriesUiState

@Composable
fun CategoriesScreen(
    state: CategoriesUiState,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onTypeFilterChange: (String?) -> Unit,
    onRefresh: () -> Unit,
    onOpenCreate: () -> Unit,
    onOpenEdit: (CategoryItem) -> Unit,
    onCloseForm: () -> Unit,
    onNameChange: (String) -> Unit,
    onTypeChange: (String) -> Unit,
    onColorChange: (String) -> Unit,
    onSaveCategory: () -> Unit,
    onRequestDelete: (CategoryItem) -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val layoutDirection = LocalLayoutDirection.current

    LaunchedEffect(state.typeFilter) {
        listState.scrollToItem(0)
    }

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
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = onBack) { Text("‹ Beranda") }
                Text("Kategori", style = MaterialTheme.typography.titleLarge)
                Button(onClick = onOpenCreate) { Text("+ Kategori") }
            }
            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Cari kategori") },
                trailingIcon = if (state.query.isNotEmpty()) {
                    { TextButton(onClick = { onQueryChange("") }) { Text("✕") } }
                } else {
                    null
                },
                singleLine = true,
            )
            if (state.isLoading && state.categories.isNotEmpty()) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = state.typeFilter == null, onClick = { onTypeFilterChange(null) }, label = { Text("Semua") })
                FilterChip(selected = state.typeFilter == "SAVING", onClick = { onTypeFilterChange("SAVING") }, label = { Text("Tabungan") })
                FilterChip(selected = state.typeFilter == "INCOME", onClick = { onTypeFilterChange("INCOME") }, label = { Text("Pemasukan") })
                FilterChip(selected = state.typeFilter == "EXPENSE", onClick = { onTypeFilterChange("EXPENSE") }, label = { Text("Pengeluaran") })
            }
            state.errorMessage?.let { message ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(message, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onErrorContainer)
                        TextButton(onClick = onRefresh) { Text("Ulangi") }
                    }
                }
            }
            if (state.isLoading && state.categories.isEmpty()) {
                Box(
                    Modifier.fillMaxWidth().weight(1f).padding(bottom = inset.calculateBottomPadding() + 12.dp),
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator() }
            } else if (state.categories.isEmpty() && state.errorMessage == null) {
                Card(
                    Modifier.fillMaxWidth().weight(1f).padding(bottom = inset.calculateBottomPadding() + 12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Kategori tidak ditemukan", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Tambahkan kategori pribadi atau ubah filter pencarian.",
                            modifier = Modifier.padding(top = 6.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(onClick = onOpenCreate, modifier = Modifier.padding(top = 16.dp)) { Text("Tambah kategori") }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(top = 2.dp, bottom = inset.calculateBottomPadding() + 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.categories, key = { it.id }) { item ->
                        CategoryCard(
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
        CategoryFormDialog(
            state = state,
            onDismiss = onCloseForm,
            onNameChange = onNameChange,
            onTypeChange = onTypeChange,
            onColorChange = onColorChange,
            onSave = onSaveCategory,
        )
    }

    state.deletingCategory?.let { item ->
        AlertDialog(
            onDismissRequest = onDismissDelete,
            title = { Text("Hapus kategori?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Kategori pribadi \"${item.name}\" akan dihapus permanen. Kategori yang masih digunakan pada target, transaksi, atau anggaran tidak dapat dihapus.")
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
private fun CategoryCard(item: CategoryItem, onEdit: () -> Unit, onDelete: () -> Unit) {
    val savedColor = parseRgbHexColor(item.colorHex)
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (savedColor != null) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(savedColor)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(item.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (item.isDefault) "Kategori bawaan (baca-saja)" else "Kategori pribadi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Surface(
                    color = if (item.isDefault) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(item.type.toCategoryUiType(), Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelSmall)
                }
            }
            if (!item.isDefault) {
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
}

@Composable
private fun CategoryFormDialog(
    state: CategoriesUiState,
    onDismiss: () -> Unit,
    onNameChange: (String) -> Unit,
    onTypeChange: (String) -> Unit,
    onColorChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    val form = state.form
    var isCustomPickerOpen by remember { mutableStateOf(false) }

    if (isCustomPickerOpen) {
        CustomHsvColorPickerDialog(
            initialHex = form.colorHex.ifBlank { null },
            onDismiss = { isCustomPickerOpen = false },
            onConfirmHex = { hex ->
                onColorChange(hex)
                isCustomPickerOpen = false
            },
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (form.isEditMode) "Edit kategori pribadi" else "Tambah kategori pribadi") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.formErrorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

                OutlinedTextField(
                    value = form.name,
                    onValueChange = onNameChange,
                    label = { Text("Nama kategori") },
                    isError = form.nameError != null,
                    supportingText = form.nameError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Tipe kategori", style = MaterialTheme.typography.labelMedium)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = form.type == "SAVING", onClick = { onTypeChange("SAVING") }, label = { Text("Tabungan") })
                        FilterChip(selected = form.type == "INCOME", onClick = { onTypeChange("INCOME") }, label = { Text("Pemasukan") })
                        FilterChip(selected = form.type == "EXPENSE", onClick = { onTypeChange("EXPENSE") }, label = { Text("Pengeluaran") })
                    }
                    form.typeError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                }

                CategoryColorSelector(
                    selectedHex = form.colorHex,
                    errorText = form.colorError,
                    onSelectHex = onColorChange,
                    onOpenCustomPicker = { isCustomPickerOpen = true },
                )
            }
        },
        confirmButton = {
            Button(onClick = onSave, enabled = !state.isSaving) {
                if (state.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Text(if (form.isEditMode) "Simpan perubahan" else "Simpan")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !state.isSaving) { Text("Batal") }
        },
    )
}

private fun String.toCategoryUiType(): String = when (this) {
    "SAVING" -> "Tabungan"
    "INCOME" -> "Pemasukan"
    "EXPENSE" -> "Pengeluaran"
    else -> this
}
