package com.savers.app.ui.recurring

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.savers.app.data.repository.RecurringPlanItem
import com.savers.app.ui.components.CalendarGlyphIcon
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
import com.savers.app.ui.targets.formatDisplayDateIndonesian
import com.savers.app.ui.targets.localDateToUtcMillis
import com.savers.app.ui.targets.utcMillisToLocalDate
import com.savers.app.ui.theme.ForestEmerald
import com.savers.app.ui.theme.MintPillSurface
import com.savers.app.ui.theme.MintPillText
import com.savers.app.ui.theme.PureWhite
import com.savers.app.viewmodel.RecurringPlansUiState
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

@Composable
fun RecurringPlansScreen(
    state: RecurringPlansUiState,
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    onQueryChange: (String) -> Unit,
    onFrequencyFilterChange: (String?) -> Unit,
    onRefresh: () -> Unit,
    onOpenCreate: () -> Unit,
    onOpenEdit: (RecurringPlanItem) -> Unit,
    onCloseForm: () -> Unit,
    onTargetChange: (String) -> Unit,
    onTitleChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onFrequencyChange: (String) -> Unit,
    onDateSelected: (String) -> Unit,
    onRemindTimeChange: (String) -> Unit,
    onActiveChange: (Boolean) -> Unit,
    onSavePlan: () -> Unit,
    onRequestConfirmDeposit: (RecurringPlanItem) -> Unit,
    onDismissConfirmDeposit: () -> Unit,
    onConfirmDeposit: () -> Unit,
    onRequestDelete: (RecurringPlanItem) -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val layoutDirection = LocalLayoutDirection.current
    val context = LocalContext.current
    var hasNotificationPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED,
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasNotificationPermission = granted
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
                title = "Rencana Berkala",
                onBack = onBack,
                trailing = {
                    if (state.isPro) {
                        SaversCircleIconButton(
                            contentDescription = "Tambah rencana berkala",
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
                SaversCard(
                    modifier = Modifier.padding(top = 8.dp),
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentPadding = PaddingValues(20.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Fitur Khusus Paket PRO", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Rencana Setoran Berkala membantu menjadwalkan pengingat rutin (harian, mingguan, atau bulanan) menuju target tabungan Anda. Pengingat lokal bersifat non-otomatis sehingga setoran tetap dicatat setelah konfirmasi Anda.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            "Bila Anda pernah memiliki rencana berkala sebelumnya, data tetap tersimpan aman dan dapat diakses kembali saat paket PRO aktif.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(onClick = onOpenProfile, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth()) {
                            Text("Lihat paket di Profil")
                        }
                    }
                }
                return@Column
            }

            if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                SaversCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "Izin notifikasi belum aktif. Rencana tetap tersimpan dan pengingat tampil di aplikasi.",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        TextButton(onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                            Text("Izinkan")
                        }
                    }
                }
            }

            SaversSearchBar(
                value = state.query,
                onValueChange = onQueryChange,
                placeholder = "Cari rencana berkala",
            )
            if (state.isLoading && state.plans.isNotEmpty()) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50)))
            }

            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SaversFilterPill("Semua", state.frequencyFilter == null, { onFrequencyFilterChange(null) })
                SaversFilterPill("Harian", state.frequencyFilter == "DAILY", { onFrequencyFilterChange("DAILY") })
                SaversFilterPill("Mingguan", state.frequencyFilter == "WEEKLY", { onFrequencyFilterChange("WEEKLY") })
                SaversFilterPill("Bulanan", state.frequencyFilter == "MONTHLY", { onFrequencyFilterChange("MONTHLY") })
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

            if (state.isLoading && state.plans.isEmpty()) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (state.plans.isEmpty() && state.errorMessage == null) {
                Box(
                    Modifier.fillMaxWidth().weight(1f).padding(bottom = inset.calculateBottomPadding() + 12.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    SaversEmptyStateCard(
                        title = "Belum ada rencana berkala",
                        description = "Buat jadwal pengingat rutin untuk membantu mencapai target tabungan lebih konsisten.",
                        actionLabel = "Buat rencana",
                        onAction = onOpenCreate,
                    )
                }
            } else {
                val todayJakarta = remember { LocalDate.now(ZoneId.of("Asia/Jakarta")) }
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(top = 2.dp, bottom = inset.calculateBottomPadding() + 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.plans, key = { it.id }) { plan ->
                        RecurringPlanCard(
                            plan = plan,
                            isOverdue = runCatching { LocalDate.parse(plan.nextRunDate).isBefore(todayJakarta) }.getOrDefault(false),
                            onConfirmDeposit = { onRequestConfirmDeposit(plan) },
                            onEdit = { onOpenEdit(plan) },
                            onDelete = { onRequestDelete(plan) },
                        )
                    }
                }
            }
        }
    }

    if (state.isFormDialogVisible) {
        RecurringPlanFormDialog(
            state = state,
            onDismiss = onCloseForm,
            onTargetChange = onTargetChange,
            onTitleChange = onTitleChange,
            onAmountChange = onAmountChange,
            onFrequencyChange = onFrequencyChange,
            onDateSelected = onDateSelected,
            onRemindTimeChange = onRemindTimeChange,
            onActiveChange = onActiveChange,
            onSave = onSavePlan,
        )
    }

    state.confirmDepositPlan?.let { plan ->
        AlertDialog(
            onDismissRequest = onDismissConfirmDeposit,
            title = { Text("Konfirmasi catat setoran") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Catat setoran sebesar ${formatRupiah(plan.amount)} ke target \"${plan.targetTitle}\" untuk rencana \"${plan.title}\"? Jadwal berikutnya akan dimajukan otomatis setelah transaksi tercatat.",
                    )
                    state.depositErrorMessage?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = onConfirmDeposit, enabled = !state.isConfirmingDeposit) {
                    if (state.isConfirmingDeposit) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Catat setoran")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissConfirmDeposit, enabled = !state.isConfirmingDeposit) { Text("Batal") }
            },
        )
    }

    state.deletingPlan?.let { plan ->
        AlertDialog(
            onDismissRequest = onDismissDelete,
            title = { Text("Hapus rencana berkala?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Rencana \"${plan.title}\" akan dihapus permanen beserta pengingat lokalnya. Transaksi setoran yang sudah tercatat tidak terpengaruh.")
                    state.deleteErrorMessage?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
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
private fun RecurringPlanCard(
    plan: RecurringPlanItem,
    isOverdue: Boolean,
    onConfirmDeposit: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val canDeposit = plan.isActive && plan.targetStatus == "ACTIVE"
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
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (plan.isActive) MintPillSurface else MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center,
                    ) {
                        CalendarGlyphIcon(
                            tint = if (plan.isActive) MintPillText else MaterialTheme.colorScheme.onSurfaceVariant,
                            size = 18.dp,
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = plan.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = plan.targetTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                Surface(
                    color = if (plan.isActive) MintPillSurface else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = if (plan.isActive) plan.frequency.toUiFrequency() else "Nonaktif",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (plan.isActive) MintPillText else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Text(
                text = formatRupiah(plan.amount),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Jadwal berikutnya ${formatDisplayDateIndonesian(plan.nextRunDate)} · ${plan.remindTime} WIB",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (isOverdue && plan.isActive) {
                Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(12.dp)) {
                    Text(
                        text = "Jadwal terlewat · catat setoran atau perbarui tanggal jadwal.",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }

            if (plan.targetStatus != "ACTIVE") {
                Text(
                    text = "Pengingat ditangguhkan sementara karena target berstatus ${plan.targetStatus}.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onConfirmDeposit,
                    enabled = canDeposit,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text("Catat Setoran", style = MaterialTheme.typography.labelMedium)
                }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecurringPlanFormDialog(
    state: RecurringPlansUiState,
    onDismiss: () -> Unit,
    onTargetChange: (String) -> Unit,
    onTitleChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onFrequencyChange: (String) -> Unit,
    onDateSelected: (String) -> Unit,
    onRemindTimeChange: (String) -> Unit,
    onActiveChange: (Boolean) -> Unit,
    onSave: () -> Unit,
) {
    val form = state.form
    var targetExpanded by remember { mutableStateOf(false) }
    var isDatePickerOpen by remember { mutableStateOf(false) }
    val rupiahTransformation = remember { RupiahInputVisualTransformation() }
    val selectedTarget = state.targets.firstOrNull { it.id == form.targetId }

    if (isDatePickerOpen) {
        val todayJakarta = maxOf(LocalDate.now(ZoneId.of("Asia/Jakarta")), LocalDate.now())
        val initialDate = runCatching { LocalDate.parse(form.nextRunDate.trim()) }.getOrNull()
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
                            if (!picked.isBefore(todayJakarta)) onDateSelected(picked.toString())
                        }
                        isDatePickerOpen = false
                    },
                ) { Text("Pilih") }
            },
            dismissButton = { TextButton(onClick = { isDatePickerOpen = false }) { Text("Batal") } },
        ) { DatePicker(state = datePickerState) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = if (form.isEditMode) "Edit rencana berkala" else "Buat rencana berkala",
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

                Box {
                    SaversDialogSelectField(
                        label = "Target tabungan",
                        valueText = selectedTarget?.title.orEmpty(),
                        placeholder = "Pilih target tabungan",
                        errorMessage = form.targetError,
                        onClick = { targetExpanded = true },
                    )
                    DropdownMenu(expanded = targetExpanded, onDismissRequest = { targetExpanded = false }) {
                        state.targets.forEach { target ->
                            DropdownMenuItem(
                                text = { Text(target.title) },
                                onClick = {
                                    onTargetChange(target.id)
                                    targetExpanded = false
                                },
                            )
                        }
                    }
                }

                SaversDialogTextField(
                    label = "Judul rencana",
                    value = form.title,
                    onValueChange = onTitleChange,
                    placeholder = "Contoh: Setoran Mingguan",
                    errorMessage = form.titleError,
                )

                SaversDialogTextField(
                    label = "Nominal setoran",
                    value = form.amount,
                    onValueChange = onAmountChange,
                    placeholder = "Contoh: Rp500.000",
                    visualTransformation = rupiahTransformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    errorMessage = form.amountError,
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Frekuensi", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SaversFilterPill("Harian", form.frequency == "DAILY", { onFrequencyChange("DAILY") })
                        SaversFilterPill("Mingguan", form.frequency == "WEEKLY", { onFrequencyChange("WEEKLY") })
                        SaversFilterPill("Bulanan", form.frequency == "MONTHLY", { onFrequencyChange("MONTHLY") })
                    }
                }

                SaversDialogSelectField(
                    label = "Tanggal jadwal berikutnya",
                    valueText = if (form.nextRunDate.isNotBlank()) formatDisplayDateIndonesian(form.nextRunDate) else "",
                    placeholder = "Pilih tanggal jadwal",
                    errorMessage = form.dateError,
                    onClick = { isDatePickerOpen = true },
                )

                SaversDialogTextField(
                    label = "Jam pengingat (WIB)",
                    value = form.remindTime,
                    onValueChange = onRemindTimeChange,
                    placeholder = "08:00",
                    errorMessage = form.remindTimeError,
                )

                if (form.isEditMode) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Rencana aktif", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        Switch(checked = form.isActive, onCheckedChange = onActiveChange)
                    }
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
                    Text(if (form.isEditMode) "Simpan" else "Simpan rencana")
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

private fun String.toUiFrequency(): String = when (this) {
    "DAILY" -> "Harian"
    "WEEKLY" -> "Mingguan"
    "MONTHLY" -> "Bulanan"
    else -> this
}

private fun formatRupiah(raw: String): String {
    val amount = raw.toBigDecimalOrNull() ?: BigDecimal.ZERO
    return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 2
    }.format(amount)
}
