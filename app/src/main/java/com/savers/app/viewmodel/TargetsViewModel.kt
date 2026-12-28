package com.savers.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.savers.app.data.remote.CreateTargetRequest
import com.savers.app.data.remote.UpdateTargetRequest
import com.savers.app.data.repository.AuthUser
import com.savers.app.data.repository.SavingCategory
import com.savers.app.data.repository.SavingTarget
import com.savers.app.data.repository.TargetRepository
import com.savers.app.data.repository.TargetResult
import com.savers.app.ui.targets.apiDecimalToInputText
import com.savers.app.ui.targets.sanitizeRupiahInput
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.math.BigDecimal
import java.time.LocalDate
import java.time.ZoneId

/**
 * Nama field dinamis terarah berdasarkan contoh ilustratif di SRS Tabel 6.4.1 & brief desain.
 * Bukan daftar baku tertutup: pengguna selalu dapat memilih "Isi manual..." untuk key lain.
 */
object TargetCustomFieldPresets {
    const val MANUAL_OPTION = "Isi manual…"
    val SUGGESTED_KEYS = listOf("Prioritas", "Motivasi", "Catatan Khusus")
}

data class TargetFormUiState(
    val editingTargetId: String? = null,
    val title: String = "",
    val categoryId: String? = null,
    val targetAmount: String = "",
    val deadline: String = "",
    val originalStatus: String? = null,
    val status: String = "ACTIVE",
    val customFields: Map<String, String> = emptyMap(),
    val selectedPresetKey: String = TargetCustomFieldPresets.SUGGESTED_KEYS.first(),
    val manualCustomKey: String = "",
    val customValue: String = "",
    val titleError: String? = null,
    val categoryError: String? = null,
    val amountError: String? = null,
    val deadlineError: String? = null,
    val statusError: String? = null,
    val customFieldError: String? = null,
) {
    val isEditMode: Boolean get() = editingTargetId != null
    val isManualCustomKey: Boolean get() = selectedPresetKey == TargetCustomFieldPresets.MANUAL_OPTION
    val effectiveDraftKey: String
        get() = if (isManualCustomKey) manualCustomKey.trim() else selectedPresetKey
}

data class TargetsUiState(
    val user: AuthUser,
    val categories: List<SavingCategory> = emptyList(),
    val targets: List<SavingTarget> = emptyList(),
    val query: String = "",
    val statusFilter: String? = null,
    val form: TargetFormUiState = TargetFormUiState(),
    val isLoading: Boolean = false,
    val isCreating: Boolean = false,
    val isCreateDialogVisible: Boolean = false,
    val deletingTarget: SavingTarget? = null,
    val isDeleting: Boolean = false,
    val deleteErrorMessage: String? = null,
    val errorMessage: String? = null,
    val formErrorMessage: String? = null,
)

class TargetsViewModel(
    user: AuthUser,
    private val repository: TargetRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TargetsUiState(user = user))
    val uiState: StateFlow<TargetsUiState> = _uiState.asStateFlow()
    private var refreshJob: Job? = null
    private var searchDebounceJob: Job? = null

    init { refresh() }

    fun refresh() {
        searchDebounceJob?.cancel()
        refreshJob?.cancel()
        val querySnapshot = _uiState.value.query
        val statusSnapshot = _uiState.value.statusFilter
        refreshJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val categories = repository.loadCategories()
            val targets = repository.loadTargets(querySnapshot, statusSnapshot)
            _uiState.update { current ->
                val categoryList = (categories as? TargetResult.Success)?.data ?: current.categories
                val targetList = (targets as? TargetResult.Success)?.data
                current.copy(
                    categories = categoryList,
                    targets = targetList ?: current.targets,
                    isLoading = false,
                    errorMessage = (targets as? TargetResult.Failure)?.error?.message
                        ?: (categories as? TargetResult.Failure)?.error?.message,
                )
            }
        }
    }

    fun onQueryChange(value: String) {
        if (value == _uiState.value.query) return
        _uiState.update { it.copy(query = value) }
        searchDebounceJob?.cancel()
        refreshJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            refresh()
        }
    }

    fun onStatusFilterChange(value: String?) {
        _uiState.update { it.copy(statusFilter = value) }
        refresh()
    }

    fun onOpenCreate() {
        val firstCategory = _uiState.value.categories.firstOrNull()?.id
        val defaultDeadline = LocalDate.now(ZoneId.of("Asia/Jakarta")).plusMonths(1).toString()
        _uiState.update {
            it.copy(
                isCreateDialogVisible = true,
                formErrorMessage = null,
                form = TargetFormUiState(
                    categoryId = firstCategory,
                    deadline = defaultDeadline,
                ),
            )
        }
    }

    fun onOpenEdit(target: SavingTarget) {
        val today = LocalDate.now(ZoneId.of("Asia/Jakarta"))
        val parsedDeadline = runCatching { LocalDate.parse(target.deadline.trim()) }.getOrNull()
        val initialDeadlineError = if (parsedDeadline != null && parsedDeadline.isBefore(today)) {
            "Tenggat target ini sudah lewat. Pilih tanggal hari ini atau setelahnya sebelum menyimpan."
        } else {
            null
        }
        _uiState.update {
            it.copy(
                isCreateDialogVisible = true,
                formErrorMessage = null,
                form = TargetFormUiState(
                    editingTargetId = target.id,
                    title = target.title,
                    categoryId = target.categoryId,
                    targetAmount = apiDecimalToInputText(target.targetAmount),
                    deadline = target.deadline,
                    originalStatus = target.status,
                    status = target.status,
                    customFields = target.customFields,
                    deadlineError = initialDeadlineError,
                ),
            )
        }
    }

    fun onCloseCreate() { _uiState.update { it.copy(isCreateDialogVisible = false, formErrorMessage = null) } }

    fun onRequestDelete(target: SavingTarget) {
        _uiState.update { it.copy(deletingTarget = target, deleteErrorMessage = null) }
    }

    fun onDismissDelete() {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(deletingTarget = null, deleteErrorMessage = null) }
    }

    fun onConfirmDelete() {
        val state = _uiState.value
        if (state.isDeleting) return
        val target = state.deletingTarget ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, deleteErrorMessage = null) }
            when (val result = repository.deleteTarget(target.id)) {
                is TargetResult.Success -> {
                    _uiState.update { current ->
                        current.copy(
                            isDeleting = false,
                            deletingTarget = null,
                            deleteErrorMessage = null,
                            targets = current.targets.filterNot { it.id == target.id },
                        )
                    }
                    refresh()
                }
                is TargetResult.Failure -> {
                    _uiState.update { current ->
                        current.copy(
                            isDeleting = false,
                            deleteErrorMessage = result.error.message,
                        )
                    }
                }
            }
        }
    }
    fun onTitleChange(value: String) = _uiState.update { it.copy(form = it.form.copy(title = value, titleError = null), formErrorMessage = null) }
    fun onCategoryChange(value: String) = _uiState.update { it.copy(form = it.form.copy(categoryId = value, categoryError = null), formErrorMessage = null) }
    fun onAmountChange(value: String) = _uiState.update { it.copy(form = it.form.copy(targetAmount = sanitizeRupiahInput(value), amountError = null), formErrorMessage = null) }
    fun onDeadlineSelected(isoDate: String) {
        val today = LocalDate.now(ZoneId.of("Asia/Jakarta"))
        val parsed = runCatching { LocalDate.parse(isoDate.trim()) }.getOrNull()
        val error = when {
            parsed == null -> "Format tanggal tenggat tidak valid."
            parsed.isBefore(today) -> "Tenggat tidak boleh sebelum tanggal hari ini (WIB)."
            else -> null
        }
        _uiState.update {
            it.copy(
                form = it.form.copy(
                    deadline = if (error == null) isoDate else it.form.deadline,
                    deadlineError = error,
                ),
                formErrorMessage = null,
            )
        }
    }
    fun onStatusChange(value: String) {
        if (value != "ACTIVE" && value != "PAUSED") return
        _uiState.update { it.copy(form = it.form.copy(status = value, statusError = null), formErrorMessage = null) }
    }

    fun onSelectPresetKey(preset: String) = _uiState.update {
        it.copy(
            form = it.form.copy(
                selectedPresetKey = preset,
                manualCustomKey = if (preset == TargetCustomFieldPresets.MANUAL_OPTION) it.form.manualCustomKey else "",
                customFieldError = null,
            ),
            formErrorMessage = null,
        )
    }

    fun onManualCustomKeyChange(value: String) = _uiState.update {
        it.copy(form = it.form.copy(manualCustomKey = value, customFieldError = null), formErrorMessage = null)
    }

    fun onCustomValueChange(value: String) = _uiState.update {
        it.copy(form = it.form.copy(customValue = value, customFieldError = null), formErrorMessage = null)
    }

    fun onAddCustomField() {
        val form = _uiState.value.form
        val key = form.effectiveDraftKey
        val value = form.customValue.trim()
        if (key.isEmpty()) {
            _uiState.update { it.copy(form = it.form.copy(customFieldError = "Isi nama informasi tambahan terlebih dahulu.")) }
            return
        }
        if (value.isEmpty()) {
            _uiState.update { it.copy(form = it.form.copy(customFieldError = "Isi nilai untuk \"$key\".")) }
            return
        }
        val nextFields = form.customFields + (key to value)
        if (!isWithinJsonLimit(nextFields)) {
            _uiState.update { it.copy(form = it.form.copy(customFieldError = "Ukuran informasi tambahan melebihi batas maksimal 16 KB.")) }
            return
        }
        _uiState.update {
            it.copy(
                form = it.form.copy(
                    customFields = nextFields,
                    manualCustomKey = "",
                    customValue = "",
                    customFieldError = null,
                ),
                formErrorMessage = null,
            )
        }
    }

    fun onRemoveCustomField(key: String) = _uiState.update {
        it.copy(
            form = it.form.copy(
                customFields = it.form.customFields - key,
                customFieldError = null,
            ),
            formErrorMessage = null,
        )
    }

    fun onSaveTarget() {
        val state = _uiState.value
        if (state.isCreating) return
        val form = state.form

        val titleTrimmed = form.title.trim()
        val titleError = when {
            titleTrimmed.isEmpty() -> "Judul target wajib diisi."
            titleTrimmed.codePointCount(0, titleTrimmed.length) > 120 -> "Judul maksimal 120 karakter."
            else -> null
        }
        val categoryError = when {
            form.categoryId != null -> null
            state.categories.isEmpty() -> "Belum ada kategori tabungan. Buat kategori Tabungan terlebih dahulu."
            else -> "Pilih kategori tabungan."
        }

        val amountNormalizedInput = form.targetAmount.trim().replace(',', '.')
        val amountValue = amountNormalizedInput.toBigDecimalOrNull()
        val amountError = if (
            amountValue == null ||
            amountValue <= BigDecimal.ZERO ||
            amountValue.scale().coerceAtLeast(0) > 2 ||
            amountValue > MAX_TARGET_AMOUNT
        ) {
            "Masukkan nominal lebih dari Rp0, maksimal dua angka desimal."
        } else {
            null
        }

        val trimmedDeadline = form.deadline.trim()
        val deadline = runCatching { LocalDate.parse(trimmedDeadline) }.getOrNull()
        val today = LocalDate.now(ZoneId.of("Asia/Jakarta"))
        val deadlineError = when {
            deadline == null -> "Pilih tanggal tenggat yang valid."
            deadline.isBefore(today) -> "Tenggat tidak boleh sebelum tanggal hari ini (WIB)."
            else -> null
        }

        val draftValue = form.customValue.trim()
        val draftManualKey = form.manualCustomKey.trim()
        var customFieldError: String? = null
        val mergedCustomFields = LinkedHashMap(form.customFields)
        if (draftValue.isNotEmpty() || (form.isManualCustomKey && draftManualKey.isNotEmpty())) {
            val draftKey = form.effectiveDraftKey
            when {
                draftKey.isEmpty() -> customFieldError = "Isi nama informasi tambahan atau kosongkan nilainya."
                draftValue.isEmpty() -> customFieldError = "Isi nilai informasi tambahan atau kosongkan namanya."
                else -> mergedCustomFields[draftKey] = draftValue
            }
        }
        if (customFieldError == null && !isWithinJsonLimit(mergedCustomFields)) {
            customFieldError = "Ukuran informasi tambahan melebihi batas maksimal 16 KB."
        }

        if (titleError != null || categoryError != null || amountError != null || deadlineError != null || customFieldError != null) {
            _uiState.update {
                it.copy(
                    form = form.copy(
                        titleError = titleError,
                        categoryError = categoryError,
                        amountError = amountError,
                        deadlineError = deadlineError,
                        customFieldError = customFieldError,
                    ),
                )
            }
            return
        }

        val apiAmount = amountValue!!.setScale(2).toPlainString()
        viewModelScope.launch {
            _uiState.update { it.copy(isCreating = true, formErrorMessage = null) }
            val result = if (form.editingTargetId == null) {
                repository.createTarget(
                    CreateTargetRequest(
                        categoryId = form.categoryId!!,
                        title = titleTrimmed,
                        targetAmount = apiAmount,
                        deadline = deadline!!.toString(),
                        customFields = mergedCustomFields,
                    ),
                )
            } else {
                repository.updateTarget(
                    id = form.editingTargetId,
                    request = UpdateTargetRequest(
                        categoryId = form.categoryId!!,
                        title = titleTrimmed,
                        targetAmount = apiAmount,
                        deadline = deadline!!.toString(),
                        status = form.status,
                        customFields = mergedCustomFields,
                    ),
                )
            }
            when (result) {
                is TargetResult.Success -> {
                    _uiState.update { current ->
                        val updatedList = if (form.editingTargetId == null) {
                            listOf(result.data) + current.targets
                        } else {
                            current.targets.map { if (it.id == result.data.id) result.data else it }
                        }
                        current.copy(isCreating = false, isCreateDialogVisible = false, targets = updatedList)
                    }
                    refresh()
                }
                is TargetResult.Failure -> {
                    val error = result.error
                    _uiState.update { current ->
                        current.copy(
                            isCreating = false,
                            formErrorMessage = error.message,
                            form = current.form.copy(
                                titleError = error.fields["title"],
                                categoryError = error.fields["category_id"],
                                amountError = error.fields["target_amount"],
                                deadlineError = error.fields["deadline"],
                                statusError = error.fields["status"],
                                customFieldError = error.fields["custom_fields"],
                            ),
                        )
                    }
                }
            }
        }
    }

    private fun isWithinJsonLimit(fields: Map<String, String>): Boolean =
        Json.encodeToString(fields).toByteArray(Charsets.UTF_8).size <= MAX_CUSTOM_FIELDS_BYTES

    private companion object {
        val MAX_TARGET_AMOUNT = BigDecimal("9999999999999.99")
        const val MAX_CUSTOM_FIELDS_BYTES = 16 * 1024
        const val SEARCH_DEBOUNCE_MS = 350L
    }
}
