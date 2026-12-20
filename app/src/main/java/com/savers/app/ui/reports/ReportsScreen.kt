package com.savers.app.ui.reports

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.savers.app.data.local.LocalReportFile
import com.savers.app.ui.targets.formatDisplayDateIndonesian
import com.savers.app.ui.targets.localDateToUtcMillis
import com.savers.app.ui.targets.utcMillisToLocalDate
import com.savers.app.viewmodel.ReportsUiState
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    state: ReportsUiState,
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    onFromDateSelected: (String) -> Unit,
    onToDateSelected: (String) -> Unit,
    onFormatSelected: (String) -> Unit,
    onExportReport: () -> Unit,
    onCancelExport: () -> Unit,
    onRefreshArchives: () -> Unit,
    onOpenArchive: (LocalReportFile) -> Unit,
    onClosePreview: () -> Unit,
    onRequestDelete: (LocalReportFile) -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val layoutDirection = LocalLayoutDirection.current
    var pickingField by remember { mutableStateOf<String?>(null) }

    Scaffold(modifier = modifier.fillMaxSize(), containerColor = MaterialTheme.colorScheme.background) { inset ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = inset.calculateStartPadding(layoutDirection),
                    top = inset.calculateTopPadding(),
                    end = inset.calculateEndPadding(layoutDirection),
                )
                .padding(horizontal = 18.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = inset.calculateBottomPadding() + 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = onBack) { Text("‹ Beranda") }
                    Text("Laporan & Arsip", style = MaterialTheme.typography.titleLarge)
                    Surface(
                        color = if (state.isPro) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(state.user.role, Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Ekspor Laporan Baru", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Snapshot laporan disimpan permanen di penyimpanan privat perangkat dan tidak berubah bila transaksi di server diubah.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { pickingField = "from" }, modifier = Modifier.weight(1f), enabled = !state.isExporting) {
                                Text("Dari: ${formatDisplayDateIndonesian(state.fromDate)}")
                            }
                            OutlinedButton(onClick = { pickingField = "to" }, modifier = Modifier.weight(1f), enabled = !state.isExporting) {
                                Text("Sampai: ${formatDisplayDateIndonesian(state.toDate)}")
                            }
                        }

                        state.dateError?.let {
                            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            FilterChip(
                                selected = state.selectedFormat == "csv",
                                onClick = { onFormatSelected("csv") },
                                enabled = !state.isExporting,
                                label = { Text("CSV") },
                            )
                            FilterChip(
                                selected = state.selectedFormat == "pdf",
                                onClick = { onFormatSelected("pdf") },
                                enabled = !state.isExporting,
                                label = { Text(if (state.isPro) "PDF" else "PDF (PRO)") },
                            )
                        }

                        if (!state.isPro) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    "Ekspor PDF khusus paket PRO. CSV tersedia untuk semua paket.",
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                TextButton(onClick = onOpenProfile) { Text("Profil") }
                            }
                        }

                        state.exportError?.let {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                                Text(it, Modifier.fillMaxWidth().padding(10.dp), color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onExportReport,
                                enabled = !state.isExporting,
                                modifier = Modifier.weight(1f),
                            ) {
                                if (state.isExporting) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                } else {
                                    Text("Ekspor & Simpan ${state.selectedFormat.uppercase(Locale.US)}")
                                }
                            }
                            if (state.isExporting) {
                                OutlinedButton(onClick = onCancelExport) { Text("Batal") }
                            }
                        }
                    }
                }
            }

            state.infoMessage?.let { message ->
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Text(message, Modifier.fillMaxWidth().padding(12.dp), color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Arsip Laporan Lokal (${state.archives.size})", style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = onRefreshArchives) { Text("Muat ulang") }
                }
            }

            state.archiveError?.let { message ->
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Text(message, Modifier.fillMaxWidth().padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            if (state.isLoadingArchives && state.archives.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else if (state.archives.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Belum ada arsip laporan lokal", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "File CSV/PDF yang diekspor akan tersimpan di perangkat dan dapat dibuka kembali kapan saja meski tanpa koneksi internet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(state.archives, key = { it.fileName }) { file ->
                    ArchiveCard(
                        file = file,
                        onOpen = { onOpenArchive(file) },
                        onDelete = { onRequestDelete(file) },
                    )
                }
            }
        }
    }

    pickingField?.let { field ->
        val today = remember { LocalDate.now(ZoneId.of("Asia/Jakarta")) }
        val todayMillis = remember(today) { localDateToUtcMillis(today) }
        val initialIso = if (field == "from") state.fromDate else state.toDate
        val initialDate = runCatching { LocalDate.parse(initialIso) }.getOrDefault(today)
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = localDateToUtcMillis(initialDate),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis <= todayMillis
            },
        )
        DatePickerDialog(
            onDismissRequest = { pickingField = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val picked = utcMillisToLocalDate(millis).toString()
                            if (field == "from") onFromDateSelected(picked) else onToDateSelected(picked)
                        }
                        pickingField = null
                    },
                ) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { pickingField = null }) { Text("Batal") }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }

    state.previewFile?.let { file ->
        AlertDialog(
            onDismissRequest = onClosePreview,
            title = { Text(file.fileName, style = MaterialTheme.typography.titleMedium) },
            text = {
                Box(Modifier.fillMaxWidth().heightIn(min = 120.dp, max = 420.dp)) {
                    when {
                        state.isLoadingPreview -> {
                            Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                        state.previewError != null -> {
                            Text(state.previewError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                        }
                        state.previewCsvText != null -> {
                            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).horizontalScroll(rememberScrollState())) {
                                Text(
                                    state.previewCsvText,
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                )
                            }
                        }
                        state.previewPdfBitmaps.isNotEmpty() -> {
                            Column(
                                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                state.previewPdfBitmaps.forEachIndexed { idx, bmp ->
                                    Text("Halaman ${idx + 1}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "Halaman ${idx + 1}",
                                        modifier = Modifier.fillMaxWidth(),
                                        contentScale = ContentScale.FillWidth,
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onClosePreview) { Text("Tutup") }
            },
        )
    }

    state.deletingFile?.let { file ->
        AlertDialog(
            onDismissRequest = onDismissDelete,
            title = { Text("Hapus arsip laporan?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("File \"${file.fileName}\" akan dihapus permanen dari penyimpanan lokal perangkat. Data transaksi di server tidak terpengaruh.")
                    state.deleteError?.let {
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
private fun ArchiveCard(
    file: LocalReportFile,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
) {
    val badgeBg = if (file.format == "PDF") MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(file.fileName, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Surface(color = badgeBg, shape = RoundedCornerShape(50)) {
                    Text(file.format, Modifier.padding(horizontal = 8.dp, vertical = 3.dp), style = MaterialTheme.typography.labelSmall)
                }
            }
            Text(
                "${formatBytes(file.sizeBytes)} · ${formatTimestampWib(file.lastModifiedMillis)}" +
                    if (file.isCorruptedOrEmpty) " · File kosong" else "",
                style = MaterialTheme.typography.bodySmall,
                color = if (file.isCorruptedOrEmpty) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onOpen) { Text("Buka") }
                TextButton(onClick = onDelete, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                    Text("Hapus")
                }
            }
        }
    }
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1024 * 1024 -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    bytes >= 1024 -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
    else -> "$bytes B"
}

private val ARCHIVE_TS_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm 'WIB'", Locale.forLanguageTag("id-ID"))
    .withZone(ZoneId.of("Asia/Jakarta"))

private fun formatTimestampWib(millis: Long): String =
    ARCHIVE_TS_FORMATTER.format(Instant.ofEpochMilli(millis))
