package com.savers.app.ui.recurring

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.savers.app.data.repository.RecurringPlanItem
import com.savers.app.ui.components.PlusGlyphIcon
import com.savers.app.ui.components.SaversCircleIconButton
import com.savers.app.ui.components.SaversSearchBar
import com.savers.app.ui.components.SaversTopBar
import com.savers.app.ui.targets.RupiahInputVisualTransformation
import com.savers.app.ui.targets.formatDisplayDateIndonesian
import com.savers.app.ui.targets.localDateToUtcMillis
import com.savers.app.ui.targets.utcMillisToLocalDate
import com.savers.app.ui.theme.ForestEmerald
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
                Card(
                    Modifier.fillMaxWidth().padding(top = 12.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                ) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                        Button(onClick = onOpenProfile, modifier = Modifier.fillMaxWidth()) {
                            Text("Lihat paket di Profil")
                        }
                    }
                }
                return@Column
            }

            if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "Izin notifikasi belum aktif. Rencana tetap tersimpan dan pengingat tampil di dalam aplikasi.",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall,
                        )
                        TextButton(onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                            Text("Izinkan")
                        }
                    }
                }
            }

            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Cari rencana berkala") },
                trailingIcon = if (state.query.isNotEmpty()) {
                    { TextButton(onClick = { onQueryChange("") }) { Text("✕") } }
                } else {
                    null
                },
                singleLine = true,
            )
            if (state.isLoading && state.plans.isNotEmpty()) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = state.frequencyFilter == null, onClick = { onFrequencyFilterChange(null) }, label = { Text("Semua") })
                FilterChip(selected = state.frequencyFilter == "DAILY", onClick = { onFrequencyFilterChange("DAILY") }, label = { Text("Harian") })
                FilterChip(selected = state.frequencyFilter == "WEEKLY", onClick = { onFrequencyFilterChange("WEEKLY") }, label = { Text("Mingguan") })
                FilterChip(selected = state.frequencyFilter == "MONTHLY", onClick = { onFrequencyFilterChange("MONTHLY") }, label = { Text("Bulanan") })
            }

            state.infoMessage?.let { message ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Text(message, Modifier.fillMaxWidth().padding(12.dp), color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.bodySmall)
                }
            }

            state.errorMessage?.let { message ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(message, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onErrorContainer)
                        TextButton(onClick = onRefresh) { Text("Ulangi") }
                    }
                }
            }

            if (state.isLoading && state.plans.isEmpty()) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else if (state.plans.isEmpty() && state.errorMessage == null) {
                Card(
                    Modifier.fillMaxWidth().weight(1f).padding(bottom = inset.calculateBottomPadding() + 12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Belum ada rencana setoran berkala", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Buat jadwal pengingat rutin untuk membantu mencapai target tabungan lebih konsisten.",
                            modifier = Modifier.padding(top = 6.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(onClick = onOpenCreate, modifier = Modifier.padding(top = 16.dp)) { Text("Buat rencana") }
                    }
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
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(plan.title, style = MaterialTheme.typography.titleMedium)
                    Text("Target: ${plan.targetTitle}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Surface(
                    color = if (plan.isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        if (plan.isActive) plan.frequency.toUiFrequency() else "Nonaktif",
                        Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            Text(formatRupiah(plan.amount), style = MaterialTheme.typography.titleMedium)
            Text(
                "Jadwal berikutnya: ${formatDisplayDateIndonesian(plan.nextRunDate)} · ${plan.remindTime} WIB",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (isOverdue && plan.isActive) {
                Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        "Jadwal Terlewat — catat setoran atau perbarui tanggal jadwal.",
                        Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }

            if (plan.targetStatus != "ACTIVE") {
                Text(
                    "Pengingat ditangguhkan sementara karena target berstatus ${plan.targetStatus}.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = onConfirmDeposit, enabled = canDeposit) {
                    Text("Catat Setoran")
                }
                Row {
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
        val todayJakarta = LocalDate.now(ZoneId.of("Asia/Jakarta"))
        val minSelectableMillis = localDateToUtcMillis(todayJakarta)
        val initialDate = runCatching { LocalDate.parse(form.nextRunDate.trim()) }.getOrNull()
            ?.takeUnless { it.isBefore(todayJakarta) }
            ?: todayJakarta
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = localDateToUtcMillis(initialDate),
            yearRange = todayJakarta.year..(todayJakarta.year + 50),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    !utcMillisToLocalDate(utcTimeMillis).isBefore(maxOf(todayJakarta, LocalDate.now()))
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
                            if (millis >= minSelectableMillis) onDateSelected(utcMillisToLocalDate(millis).toString())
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
        title = { Text(if (form.isEditMode) "Edit rencana berkala" else "Buat rencana berkala") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.formErrorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

                Box {
                    OutlinedButton(onClick = { targetExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(selectedTarget?.title ?: "Pilih target tabungan")
                    }
                    DropdownMenu(expanded = targetExpanded, onDismissRequest = { targetExpanded = false }) {
                        state.targets.forEach { target ->
                            DropdownMenuItem(
                                text = { Text("${target.title} (${target.status})") },
                                onClick = {
                                    onTargetChange(target.id)
                                    targetExpanded = false
                                },
                            )
                        }
                    }
                }
                form.targetError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

                OutlinedTextField(
                    value = form.title,
                    onValueChange = onTitleChange,
                    label = { Text("Judul rencana") },
                    isError = form.titleError != null,
                    supportingText = form.titleError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = form.amount,
                    onValueChange = onAmountChange,
                    label = { Text("Nominal rencana setoran") },
                    visualTransformation = rupiahTransformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = form.amountError != null,
                    supportingText = form.amountError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Frekuensi", style = MaterialTheme.typography.labelMedium)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = form.frequency == "DAILY", onClick = { onFrequencyChange("DAILY") }, label = { Text("Harian") })
                        FilterChip(selected = form.frequency == "WEEKLY", onClick = { onFrequencyChange("WEEKLY") }, label = { Text("Mingguan") })
                        FilterChip(selected = form.frequency == "MONTHLY", onClick = { onFrequencyChange("MONTHLY") }, label = { Text("Bulanan") })
                    }
                }

                OutlinedButton(onClick = { isDatePickerOpen = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        if (form.nextRunDate.isNotBlank()) "Jadwal berikutnya: ${formatDisplayDateIndonesian(form.nextRunDate)}"
                        else "Pilih tanggal jadwal berikutnya",
                    )
                }
                form.dateError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

                OutlinedTextField(
                    value = form.remindTime,
                    onValueChange = onRemindTimeChange,
                    label = { Text("Jam pengingat (HH:mm WIB)") },
                    placeholder = { Text("08:00") },
                    isError = form.remindTimeError != null,
                    supportingText = form.remindTimeError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (form.isEditMode) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Rencana aktif", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = form.isActive, onCheckedChange = onActiveChange)
                    }
                }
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
