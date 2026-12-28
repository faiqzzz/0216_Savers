package com.savers.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.savers.app.data.local.ReminderScheduler
import com.savers.app.data.remote.ConfirmRecurringDepositRequest
import com.savers.app.data.remote.RecurringPlanMutationRequest
import com.savers.app.data.repository.AuthUser
import com.savers.app.data.repository.RecurringPlanItem
import com.savers.app.data.repository.RecurringPlanRepository
import com.savers.app.data.repository.RecurringPlanResult
import com.savers.app.data.repository.SavingTarget
import com.savers.app.ui.targets.apiDecimalToInputText
import com.savers.app.ui.targets.sanitizeRupiahInput
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

data class RecurringPlanFormUiState(
    val editingPlanId: String? = null,
    val targetId: String? = null,
    val title: String = "",
    val amount: String = "",
    val frequency: String = "MONTHLY",
    val nextRunDate: String = "",
    val remindTime: String = "08:00",
    val isActive: Boolean = true,
    val targetError: String? = null,
    val titleError: String? = null,
    val amountError: String? = null,
    val dateError: String? = null,
    val remindTimeError: String? = null,
) {
    val isEditMode: Boolean get() = editingPlanId != null
}

data class RecurringPlansUiState(
    val user: AuthUser,
    val plans: List<RecurringPlanItem> = emptyList(),
    val targets: List<SavingTarget> = emptyList(),
    val query: String = "",
    val frequencyFilter: String? = null,
    val form: RecurringPlanFormUiState = RecurringPlanFormUiState(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isFormDialogVisible: Boolean = false,
    val confirmDepositPlan: RecurringPlanItem? = null,
    val pendingDepositId: String = UUID.randomUUID().toString(),
    val isConfirmingDeposit: Boolean = false,
    val depositErrorMessage: String? = null,
    val deletingPlan: RecurringPlanItem? = null,
    val isDeleting: Boolean = false,
    val deleteErrorMessage: String? = null,
    val errorMessage: String? = null,
    val formErrorMessage: String? = null,
    val infoMessage: String? = null,
) {
    val isPro: Boolean get() = user.role == "PRO"
}

class RecurringPlansViewModel(
    user: AuthUser,
    private val repository: RecurringPlanRepository,
    private val reminderScheduler: ReminderScheduler,
) : ViewModel() {
    private val _uiState = MutableStateFlow(RecurringPlansUiState(user = user))
    val uiState: StateFlow<RecurringPlansUiState> = _uiState.asStateFlow()
    private var refreshJob: Job? = null
    private var searchDebounceJob: Job? = null

    init {
        if (user.role == "PRO") {
            refresh()
        } else {
            reminderScheduler.cancelAll()
        }
    }

    fun syncUser(updatedUser: AuthUser) {
        val prev = _uiState.value.user
        if (updatedUser == prev) return
        _uiState.update { it.copy(user = updatedUser) }
        if (updatedUser.role == "PRO") {
            refresh()
        } else {
            reminderScheduler.cancelAll()
            _uiState.update { it.copy(plans = emptyList(), errorMessage = null) }
        }
    }

    fun refresh() {
        val current = _uiState.value
        if (!current.isPro) {
            reminderScheduler.cancelAll()
            return
        }
        searchDebounceJob?.cancel()
        refreshJob?.cancel()
        val querySnap = current.query
        val freqSnap = current.frequencyFilter
        refreshJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val targetsRes = repository.loadTargets()
            val plansRes = repository.loadPlans(querySnap, freqSnap, null)
            _uiState.update { state ->
                val targetList = (targetsRes as? RecurringPlanResult.Success)?.data ?: state.targets
                val planList = (plansRes as? RecurringPlanResult.Success)?.data ?: state.plans
                if (plansRes is RecurringPlanResult.Success && querySnap.isBlank() && freqSnap == null) {
                    reminderScheduler.syncPlans(planList, state.isPro)
                }
                state.copy(
                    targets = targetList,
                    plans = planList,
                    isLoading = false,
                    errorMessage = (plansRes as? RecurringPlanResult.Failure)?.error?.message
                        ?: (targetsRes as? RecurringPlanResult.Failure)?.error?.message,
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

    fun onFrequencyFilterChange(frequency: String?) {
        _uiState.update { it.copy(frequencyFilter = frequency) }
        refresh()
    }

    fun onOpenCreate() {
        val today = LocalDate.now(ZoneId.of("Asia/Jakarta")).toString()
        val defaultTarget = _uiState.value.targets.firstOrNull { it.status == "ACTIVE" }?.id
            ?: _uiState.value.targets.firstOrNull()?.id
        _uiState.update {
            it.copy(
                isFormDialogVisible = true,
                formErrorMessage = null,
                form = RecurringPlanFormUiState(
                    targetId = defaultTarget,
                    nextRunDate = today,
                    remindTime = "08:00",
                    isActive = true,
                ),
            )
        }
    }

    fun onOpenEdit(plan: RecurringPlanItem) {
        val today = LocalDate.now(ZoneId.of("Asia/Jakarta"))
        val parsedDate = runCatching { LocalDate.parse(plan.nextRunDate.trim()) }.getOrNull()
        val initialDateError = if (parsedDate != null && parsedDate.isBefore(today)) {
            "Jadwal berikutnya sudah lewat. Pilih tanggal hari ini atau setelahnya sebelum menyimpan."
        } else {
            null
        }
        _uiState.update {
            it.copy(
                isFormDialogVisible = true,
                formErrorMessage = null,
                form = RecurringPlanFormUiState(
                    editingPlanId = plan.id,
                    targetId = plan.targetId,
                    title = plan.title,
                    amount = apiDecimalToInputText(plan.amount),
                    frequency = plan.frequency,
                    nextRunDate = plan.nextRunDate,
                    remindTime = plan.remindTime,
                    isActive = plan.isActive,
                    dateError = initialDateError,
                ),
            )
        }
    }

    fun onCloseForm() {
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(isFormDialogVisible = false, formErrorMessage = null) }
    }

    fun onTargetChange(id: String) = _uiState.update { it.copy(form = it.form.copy(targetId = id, targetError = null), formErrorMessage = null) }
    fun onTitleChange(value: String) = _uiState.update { it.copy(form = it.form.copy(title = value, titleError = null), formErrorMessage = null) }
    fun onAmountChange(value: String) = _uiState.update { it.copy(form = it.form.copy(amount = sanitizeRupiahInput(value), amountError = null), formErrorMessage = null) }
    fun onFrequencyChange(value: String) = _uiState.update { it.copy(form = it.form.copy(frequency = value), formErrorMessage = null) }
    fun onDateSelected(isoDate: String) {
        val today = LocalDate.now(ZoneId.of("Asia/Jakarta"))
        val parsed = runCatching { LocalDate.parse(isoDate.trim()) }.getOrNull()
        val error = when {
            parsed == null -> "Format tanggal jadwal tidak valid."
            parsed.isBefore(today) -> "Tanggal jadwal tidak boleh sebelum hari ini (WIB)."
            else -> null
        }
        _uiState.update {
            it.copy(
                form = it.form.copy(
                    nextRunDate = if (error == null) isoDate else it.form.nextRunDate,
                    dateError = error,
                ),
                formErrorMessage = null,
            )
        }
    }
    fun onRemindTimeChange(value: String) = _uiState.update { it.copy(form = it.form.copy(remindTime = value, remindTimeError = null), formErrorMessage = null) }
    fun onActiveChange(active: Boolean) = _uiState.update { it.copy(form = it.form.copy(isActive = active), formErrorMessage = null) }

    fun onSavePlan() {
        val state = _uiState.value
        if (state.isSaving || !state.isPro) return
        val form = state.form

        val targetError = when {
            form.targetId != null -> null
            state.targets.isEmpty() -> "Belum ada target tabungan. Buat target tabungan terlebih dahulu."
            else -> "Pilih target tabungan tujuan."
        }
        val titleTrimmed = form.title.trim()
        val titleError = when {
            titleTrimmed.isEmpty() -> "Judul rencana wajib diisi."
            titleTrimmed.codePointCount(0, titleTrimmed.length) > 120 -> "Judul maksimal 120 karakter."
            else -> null
        }

        val amountValue = form.amount.trim().replace(',', '.').toBigDecimalOrNull()
        val amountError = if (
            amountValue == null ||
            amountValue <= BigDecimal.ZERO ||
            amountValue.scale().coerceAtLeast(0) > 2 ||
            amountValue > MAX_AMOUNT
        ) {
            "Masukkan nominal lebih dari Rp0, maksimal dua angka desimal."
        } else {
            null
        }

        val today = LocalDate.now(ZoneId.of("Asia/Jakarta"))
        val parsedDate = runCatching { LocalDate.parse(form.nextRunDate.trim()) }.getOrNull()
        val dateError = when {
            parsedDate == null -> "Pilih tanggal jadwal berikutnya."
            parsedDate.isBefore(today) -> "Tanggal jadwal tidak boleh sebelum hari ini (WIB)."
            else -> null
        }

        val remindTrimmed = form.remindTime.trim().ifEmpty { "08:00" }
        val remindTimeError = if (!TIME_REGEX.matches(remindTrimmed)) {
            "Gunakan format jam HH:mm (contoh: 08:00)."
        } else {
            null
        }

        if (targetError != null || titleError != null || amountError != null || dateError != null || remindTimeError != null) {
            _uiState.update {
                it.copy(
                    form = form.copy(
                        targetError = targetError,
                        titleError = titleError,
                        amountError = amountError,
                        dateError = dateError,
                        remindTimeError = remindTimeError,
                    ),
                )
            }
            return
        }

        val configMap = buildMap<String, JsonElement> {
            put("remind_time", JsonPrimitive(remindTrimmed))
            if (form.frequency == "MONTHLY") {
                put("anchor_day", JsonPrimitive(parsedDate!!.dayOfMonth))
            }
        }

        val request = RecurringPlanMutationRequest(
            targetId = form.targetId!!,
            title = titleTrimmed,
            amount = amountValue!!.setScale(2).toPlainString(),
            frequency = form.frequency,
            nextRunDate = parsedDate!!.toString(),
            isActive = form.isActive,
            scheduleConfig = configMap,
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, formErrorMessage = null, infoMessage = null) }
            val result = if (form.editingPlanId == null) {
                repository.createPlan(request)
            } else {
                repository.updatePlan(form.editingPlanId, request)
            }
            when (result) {
                is RecurringPlanResult.Success -> {
                    _uiState.update { cur ->
                        val updated = if (form.editingPlanId == null) {
                            listOf(result.data) + cur.plans
                        } else {
                            cur.plans.map { if (it.id == result.data.id) result.data else it }
                        }
                        reminderScheduler.syncPlans(updated, cur.isPro)
                        cur.copy(
                            isSaving = false,
                            isFormDialogVisible = false,
                            plans = updated,
                            infoMessage = "Rencana tersimpan. Pengingat lokal diperbarui (tanpa setoran otomatis).",
                        )
                    }
                    refresh()
                }
                is RecurringPlanResult.Failure -> {
                    val err = result.error
                    _uiState.update { cur ->
                        cur.copy(
                            isSaving = false,
                            formErrorMessage = err.message,
                            form = cur.form.copy(
                                targetError = err.fields["target_id"],
                                titleError = err.fields["title"],
                                amountError = err.fields["amount"],
                                dateError = err.fields["next_run_date"],
                                remindTimeError = err.fields["schedule_config"],
                            ),
                        )
                    }
                }
            }
        }
    }

    fun onRequestConfirmDeposit(plan: RecurringPlanItem) {
        _uiState.update {
            it.copy(
                confirmDepositPlan = plan,
                pendingDepositId = UUID.randomUUID().toString(),
                depositErrorMessage = null,
            )
        }
    }

    fun onDismissConfirmDeposit() {
        if (_uiState.value.isConfirmingDeposit) return
        _uiState.update { it.copy(confirmDepositPlan = null, depositErrorMessage = null) }
    }

    fun onConfirmDeposit() {
        val state = _uiState.value
        if (state.isConfirmingDeposit) return
        val plan = state.confirmDepositPlan ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isConfirmingDeposit = true, depositErrorMessage = null) }
            val req = ConfirmRecurringDepositRequest(
                id = state.pendingDepositId,
                type = "DEPOSIT",
                targetId = plan.targetId,
                categoryId = plan.targetCategoryId,
                recurringPlanId = plan.id,
                amount = plan.amount,
                transactionDate = Instant.now().toString(),
                note = "Setoran berkala: ${plan.title}",
            )
            when (val res = repository.confirmDeposit(req)) {
                is RecurringPlanResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isConfirmingDeposit = false,
                            confirmDepositPlan = null,
                            depositErrorMessage = null,
                            infoMessage = "Setoran berhasil dicatat dan jadwal berikutnya telah dimajukan.",
                        )
                    }
                    refresh()
                }
                is RecurringPlanResult.Failure -> {
                    _uiState.update {
                        it.copy(isConfirmingDeposit = false, depositErrorMessage = res.error.message)
                    }
                }
            }
        }
    }

    fun onRequestDelete(plan: RecurringPlanItem) {
        _uiState.update { it.copy(deletingPlan = plan, deleteErrorMessage = null) }
    }

    fun onDismissDelete() {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(deletingPlan = null, deleteErrorMessage = null) }
    }

    fun onConfirmDelete() {
        val state = _uiState.value
        if (state.isDeleting) return
        val plan = state.deletingPlan ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, deleteErrorMessage = null) }
            when (val res = repository.deletePlan(plan.id)) {
                is RecurringPlanResult.Success -> {
                    _uiState.update { cur ->
                        val remaining = cur.plans.filterNot { it.id == plan.id }
                        reminderScheduler.syncPlans(remaining, cur.isPro)
                        cur.copy(
                            isDeleting = false,
                            deletingPlan = null,
                            deleteErrorMessage = null,
                            plans = remaining,
                        )
                    }
                    refresh()
                }
                is RecurringPlanResult.Failure -> {
                    _uiState.update {
                        it.copy(isDeleting = false, deleteErrorMessage = res.error.message)
                    }
                }
            }
        }
    }

    private companion object {
        val MAX_AMOUNT = BigDecimal("9999999999999.99")
        val TIME_REGEX = Regex("^(?:[01]\\d|2[0-3]):[0-5]\\d$")
        const val SEARCH_DEBOUNCE_MS = 350L
    }
}
