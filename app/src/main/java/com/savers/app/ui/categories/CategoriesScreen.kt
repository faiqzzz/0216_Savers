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
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.savers.app.data.repository.CategoryItem
import com.savers.app.ui.components.CategoryGlyphIcon
import com.savers.app.ui.components.PlusGlyphIcon
import com.savers.app.ui.components.SaversCard
import com.savers.app.ui.components.SaversCircleIconButton
import com.savers.app.ui.components.SaversDialogTextField
import com.savers.app.ui.components.SaversEmptyStateCard
import com.savers.app.ui.components.SaversErrorBanner
import com.savers.app.ui.components.SaversFilterPill
import com.savers.app.ui.components.SaversSearchBar
import com.savers.app.ui.components.SaversTopBar
import com.savers.app.ui.theme.ForestEmerald
import com.savers.app.ui.theme.MintPillSurface
import com.savers.app.ui.theme.MintPillText
import com.savers.app.ui.theme.PureWhite
import com.savers.app.ui.theme.WarmGoldContainerLight
import com.savers.app.ui.theme.WarmGoldOnContainerLight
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
            SaversTopBar(
                title = "Kategori",
                onBack = onBack,
                trailing = {
                    SaversCircleIconButton(
                        contentDescription = "Tambah kategori",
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
                placeholder = "Cari kategori",
            )
            if (state.isLoading && state.categories.isNotEmpty()) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50)))
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SaversFilterPill("Semua", state.typeFilter == null, { onTypeFilterChange(null) })
                SaversFilterPill("Tabungan", state.typeFilter == "SAVING", { onTypeFilterChange("SAVING") })
                SaversFilterPill("Pemasukan", state.typeFilter == "INCOME", { onTypeFilterChange("INCOME") })
                SaversFilterPill("Pengeluaran", state.typeFilter == "EXPENSE", { onTypeFilterChange("EXPENSE") })
            }
            state.errorMessage?.let { message ->
                SaversErrorBanner(message = message, onRetry = onRefresh)
            }
            if (state.isLoading && state.categories.isEmpty()) {
                Box(
                    Modifier.fillMaxWidth().weight(1f).padding(bottom = inset.calculateBottomPadding() + 12.dp),
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator() }
            } else if (state.categories.isEmpty() && state.errorMessage == null) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(bottom = inset.calculateBottomPadding() + 12.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    SaversEmptyStateCard(
                        title = "Kategori tidak ditemukan",
                        description = "Tambahkan kategori pribadi atau ubah filter pencarian.",
                        actionLabel = "Tambah kategori",
                        onAction = onOpenCreate,
                    )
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
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(28.dp),
            title = { Text("Hapus kategori?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Kategori pribadi \"${item.name}\" akan dihapus permanen. Kategori yang masih digunakan pada target, transaksi, atau anggaran tidak dapat dihapus.")
                    state.deleteErrorMessage?.let { message ->
                        SaversErrorBanner(message = message)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onConfirmDelete,
                    enabled = !state.isDeleting,
                    shape = RoundedCornerShape(50),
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
                TextButton(onClick = onDismissDelete, enabled = !state.isDeleting) {
                    Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
        )
    }
}

@Composable
private fun CategoryCard(item: CategoryItem, onEdit: () -> Unit, onDelete: () -> Unit) {
    val savedColor = parseRgbHexColor(item.colorHex)
    val (badgeBg, badgeFg) = when (item.type) {
        "SAVING" -> MintPillSurface to MintPillText
        "INCOME" -> MintPillSurface to MintPillText
        "EXPENSE" -> WarmGoldContainerLight to WarmGoldOnContainerLight
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    SaversCard(
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(savedColor?.copy(alpha = 0.14f) ?: MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (savedColor != null) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(savedColor),
                            )
                        } else {
                            CategoryGlyphIcon(tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 18.dp)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (item.isDefault) "Kategori bawaan" else "Kategori pribadi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = item.type.toCategoryUiType(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeFg,
                    )
                }
            }
            if (!item.isDefault) {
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
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = if (form.isEditMode) "Edit kategori pribadi" else "Tambah kategori pribadi",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                state.formErrorMessage?.let { SaversErrorBanner(message = it) }

                SaversDialogTextField(
                    label = "Nama kategori",
                    value = form.name,
                    onValueChange = onNameChange,
                    placeholder = "Contoh: Kopi & Nongkrong",
                    errorMessage = form.nameError,
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Tipe kategori",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SaversFilterPill("Tabungan", form.type == "SAVING", { onTypeChange("SAVING") })
                        SaversFilterPill("Pemasukan", form.type == "INCOME", { onTypeChange("INCOME") })
                        SaversFilterPill("Pengeluaran", form.type == "EXPENSE", { onTypeChange("EXPENSE") })
                    }
                    form.typeError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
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
            Button(
                onClick = onSave,
                enabled = !state.isSaving,
                shape = RoundedCornerShape(50),
                modifier = Modifier.height(46.dp),
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Text(if (form.isEditMode) "Simpan" else "Simpan kategori")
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

private fun String.toCategoryUiType(): String = when (this) {
    "SAVING" -> "Tabungan"
    "INCOME" -> "Pemasukan"
    "EXPENSE" -> "Pengeluaran"
    else -> this
}
