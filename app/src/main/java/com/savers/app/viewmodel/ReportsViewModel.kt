package com.savers.app.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.savers.app.data.local.LocalReportFile
import com.savers.app.data.repository.AuthUser
import com.savers.app.data.repository.ReportRepository
import com.savers.app.data.repository.ReportResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

data class ReportsUiState(
    val user: AuthUser,
    val fromDate: String = defaultFromDate(),
    val toDate: String = defaultToDate(),
    val selectedFormat: String = "csv",
    val dateError: String? = null,
    val isExporting: Boolean = false,
    val exportError: String? = null,
    val infoMessage: String? = null,
    val archives: List<LocalReportFile> = emptyList(),
    val isLoadingArchives: Boolean = false,
    val archiveError: String? = null,
    val previewFile: LocalReportFile? = null,
    val previewCsvText: String? = null,
    val previewPdfBitmaps: List<Bitmap> = emptyList(),
    val isLoadingPreview: Boolean = false,
    val previewError: String? = null,
    val deletingFile: LocalReportFile? = null,
    val isDeleting: Boolean = false,
    val deleteError: String? = null,
) {
    val isPro: Boolean get() = user.role == "PRO"
}

class ReportsViewModel(
    user: AuthUser,
    private val repository: ReportRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ReportsUiState(user = user))
    val uiState: StateFlow<ReportsUiState> = _uiState.asStateFlow()
    private var exportJob: Job? = null
    private var previewJob: Job? = null

    init {
        loadArchives()
    }

    fun syncUser(updatedUser: AuthUser) {
        val prev = _uiState.value.user
        if (updatedUser == prev) return
        _uiState.update { state ->
            val nextFormat = if (updatedUser.role != "PRO" && state.selectedFormat == "pdf") "csv" else state.selectedFormat
            state.copy(user = updatedUser, selectedFormat = nextFormat, exportError = null)
        }
    }

    fun loadArchives() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingArchives = true, archiveError = null) }
            when (val result = repository.listArchives()) {
                is ReportResult.Success -> _uiState.update {
                    it.copy(archives = result.data, isLoadingArchives = false, archiveError = null)
                }
                is ReportResult.Failure -> _uiState.update {
                    it.copy(isLoadingArchives = false, archiveError = result.error.message)
                }
            }
        }
    }

    fun onFromDateSelected(isoDate: String) {
        _uiState.update { it.copy(fromDate = isoDate, dateError = null, exportError = null) }
    }

    fun onToDateSelected(isoDate: String) {
        _uiState.update { it.copy(toDate = isoDate, dateError = null, exportError = null) }
    }

    fun onFormatSelected(format: String) {
        val normalized = format.lowercase()
        if (normalized == "pdf" && !_uiState.value.isPro) {
            _uiState.update {
                it.copy(exportError = "Ekspor PDF hanya tersedia untuk paket PRO. Anda tetap dapat mengekspor CSV.")
            }
            return
        }
        _uiState.update { it.copy(selectedFormat = normalized, exportError = null) }
    }

    fun onExportReport() {
        val state = _uiState.value
        if (state.isExporting) return

        val today = LocalDate.now(ZoneId.of("Asia/Jakarta"))
        val from = runCatching { LocalDate.parse(state.fromDate) }.getOrNull()
        val to = runCatching { LocalDate.parse(state.toDate) }.getOrNull()

        val dateError = when {
            from == null || to == null -> "Pilih tanggal mulai dan tanggal selesai yang valid."
            from.isAfter(to) -> "Tanggal mulai tidak boleh lebih besar dari tanggal selesai."
            to.isAfter(today) -> "Tanggal selesai tidak boleh melebihi hari ini (WIB)."
            ChronoUnit.DAYS.between(from, to) + 1 > 366 -> "Rentang laporan maksimal 366 hari. Persempit rentang tanggal."
            else -> null
        }

        if (dateError != null) {
            _uiState.update { it.copy(dateError = dateError) }
            return
        }

        if (state.selectedFormat == "pdf" && !state.isPro) {
            _uiState.update { it.copy(exportError = "Ekspor PDF hanya tersedia untuk pengguna paket PRO.") }
            return
        }

        exportJob?.cancel()
        exportJob = viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true, exportError = null, infoMessage = null) }
            try {
                when (val result = repository.exportReport(state.fromDate, state.toDate, state.selectedFormat)) {
                    is ReportResult.Success -> {
                        _uiState.update {
                            it.copy(
                                isExporting = false,
                                infoMessage = "Laporan tersimpan: ${result.data.fileName}",
                            )
                        }
                        loadArchives()
                    }
                    is ReportResult.Failure -> {
                        _uiState.update {
                            it.copy(
                                isExporting = false,
                                exportError = result.error.message,
                                dateError = result.error.fields["from"] ?: result.error.fields["to"] ?: it.dateError,
                            )
                        }
                    }
                }
            } catch (_: CancellationException) {
                _uiState.update { it.copy(isExporting = false, infoMessage = "Ekspor laporan dibatalkan.") }
            }
        }
    }

    fun onCancelExport() {
        exportJob?.cancel()
        _uiState.update { it.copy(isExporting = false, infoMessage = "Ekspor laporan dibatalkan.") }
    }

    fun onOpenArchive(file: LocalReportFile) {
        previewJob?.cancel()
        recyclePreviewBitmaps()
        _uiState.update {
            it.copy(
                previewFile = file,
                previewCsvText = null,
                previewPdfBitmaps = emptyList(),
                previewError = null,
                isLoadingPreview = true,
            )
        }
        previewJob = viewModelScope.launch {
            if (file.format.equals("PDF", ignoreCase = true)) {
                when (val result = repository.renderPdfArchive(file.fileName)) {
                    is ReportResult.Success -> _uiState.update {
                        it.copy(previewPdfBitmaps = result.data, isLoadingPreview = false)
                    }
                    is ReportResult.Failure -> _uiState.update {
                        it.copy(previewError = result.error.message, isLoadingPreview = false)
                    }
                }
            } else {
                when (val result = repository.readCsvArchive(file.fileName)) {
                    is ReportResult.Success -> _uiState.update {
                        it.copy(previewCsvText = result.data, isLoadingPreview = false)
                    }
                    is ReportResult.Failure -> _uiState.update {
                        it.copy(previewError = result.error.message, isLoadingPreview = false)
                    }
                }
            }
        }
    }

    fun onClosePreview() {
        previewJob?.cancel()
        recyclePreviewBitmaps()
        _uiState.update {
            it.copy(
                previewFile = null,
                previewCsvText = null,
                previewPdfBitmaps = emptyList(),
                previewError = null,
                isLoadingPreview = false,
            )
        }
    }

    fun onRequestDelete(file: LocalReportFile) {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(deletingFile = file, deleteError = null) }
    }

    fun onDismissDelete() {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(deletingFile = null, deleteError = null) }
    }

    fun onConfirmDelete() {
        val file = _uiState.value.deletingFile ?: return
        if (_uiState.value.isDeleting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, deleteError = null) }
            when (val result = repository.deleteArchive(file.fileName)) {
                is ReportResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            deletingFile = null,
                            infoMessage = "Arsip \"${file.fileName}\" dihapus dari perangkat.",
                        )
                    }
                    loadArchives()
                }
                is ReportResult.Failure -> {
                    _uiState.update { it.copy(isDeleting = false, deleteError = result.error.message) }
                }
            }
        }
    }

    private fun recyclePreviewBitmaps() {
        _uiState.value.previewPdfBitmaps.forEach { bmp ->
            if (!bmp.isRecycled) bmp.recycle()
        }
    }

    override fun onCleared() {
        recyclePreviewBitmaps()
        super.onCleared()
    }
}

private fun defaultToDate(): String = LocalDate.now(ZoneId.of("Asia/Jakarta")).toString()

private fun defaultFromDate(): String = LocalDate.now(ZoneId.of("Asia/Jakarta")).withDayOfMonth(1).toString()
