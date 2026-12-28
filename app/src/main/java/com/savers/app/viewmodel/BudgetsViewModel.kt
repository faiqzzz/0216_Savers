package com.savers.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.savers.app.data.remote.BudgetAlertRulesInputDto
import com.savers.app.data.remote.BudgetMutationRequest
import com.savers.app.data.repository.AuthUser
import com.savers.app.data.repository.BudgetRepository
import com.savers.app.data.repository.BudgetResult
import com.savers.app.data.repository.CategoryItem
import com.savers.app.data.repository.MonthlyBudgetItem
import com.savers.app.ui.targets.apiDecimalToInputText
import com.savers.app.ui.targets.sanitizeRupiahInput
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import java.time.ZoneId

data class BudgetFormUiState(
    val editingBudgetId: String? = null,
    val categoryId: String? = null,
    val periodMonth: Int = currentJakartaDate().monthValue,
    val periodYear: String = currentJakartaDate().year.toString(),
    val limitAmount: String = "",
    val warningPercent: String = "80",
    val criticalPercent: String = "100",
    val categoryError: String? = null,
    val periodError: String? = null,
    val amountError: String? = null,
    val alertRulesError: String? = null,
) {
    val isEditMode: Boolean get() = editingBudgetId != null
}

data class BudgetsUiState(
    val user: AuthUser,
    val budgets: List<MonthlyBudgetItem> = emptyList(),
    val expenseCategories: List<CategoryItem> = emptyList(),
    val query: String = "",
    val filterByCurrentPeriod: Boolean = true,
    val filterMonth: Int = currentJakartaDate().monthValue,
    val filterYear: Int = currentJakartaDate().year,
    val form: BudgetFormUiState = BudgetFormUiState(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isFormDialogVisible: Boolean = false,
    val deletingBudget: MonthlyBudgetItem? = null,
    val isDeleting: Boolean = false,
    val deleteErrorMessage: String? = null,
    val errorMessage: String? = null,
    val formErrorMessage: String? = null,
    val infoMessage: String? = null,
) {
    val isPro: Boolean get() = user.role == "PRO"
}

class BudgetsViewModel(
    user: AuthUser,
    private val repository: BudgetRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(BudgetsUiState(user = user))
    val uiState: StateFlow<BudgetsUiState> = _uiState.asStateFlow()
    private var refreshJob: Job? = null
    private var searchDebounceJob: Job? = null

    init {
        if (user.role == "PRO") {
            refresh()
        }
    }

    fun syncUser(updatedUser: AuthUser) {
        val prev = _uiState.value.user
        if (updatedUser == prev) return
        _uiState.update { it.copy(user = updatedUser) }
        if (updatedUser.role == "PRO") {
            refresh()
        } else {
            _uiState.update { it.copy(budgets = emptyList(), errorMessage = null, infoMessage = null) }
        }
    }

    fun refresh() {
        val current = _uiState.value
        if (!current.isPro) return
        searchDebounceJob?.cancel()
        refreshJob?.cancel()
        val querySnap = current.query
        val monthSnap = if (current.filterByCurrentPeriod) current.filterMonth else null
        val yearSnap = if (current.filterByCurrentPeriod) current.filterYear else null

        refreshJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val catRes = repository.loadExpenseCategories()
            val budgetRes = repository.loadBudgets(querySnap, monthSnap, yearSnap)
            _uiState.update { state ->
                state.copy(
                    expenseCategories = (catRes as? BudgetResult.Success)?.data ?: state.expenseCategories,
                    budgets = (budgetRes as? BudgetResult.Success)?.data ?: state.budgets,
                    isLoading = false,
                    errorMessage = (budgetRes as? BudgetResult.Failure)?.error?.message
                        ?: (catRes as? BudgetResult.Failure)?.error?.message,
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

    fun onTogglePeriodFilter(filterByPeriod: Boolean) {
        _uiState.update { it.copy(filterByCurrentPeriod = filterByPeriod) }
        refresh()
    }

    fun onShiftFilterMonth(delta: Int) {
        _uiState.update { state ->
            var month = state.filterMonth + delta
            var year = state.filterYear
            while (month < 1) {
                month += 12
                year -= 1
            }
            while (month > 12) {
                month -= 12
                year += 1
            }
            if (year < 2024) {
                year = 2024
                month = 1
            }
            state.copy(filterByCurrentPeriod = true, filterMonth = month, filterYear = year)
        }
        refresh()
    }

    fun onOpenCreate() {
        val state = _uiState.value
        val defaultCategory = state.expenseCategories.firstOrNull()?.id
        _uiState.update {
            it.copy(
                isFormDialogVisible = true,
                formErrorMessage = null,
                form = BudgetFormUiState(
                    categoryId = defaultCategory,
                    periodMonth = state.filterMonth,
                    periodYear = state.filterYear.toString(),
                    warningPercent = "80",
                    criticalPercent = "100",
                ),
            )
        }
    }

    fun onOpenEdit(item: MonthlyBudgetItem) {
        _uiState.update {
            it.copy(
                isFormDialogVisible = true,
                formErrorMessage = null,
                form = BudgetFormUiState(
                    editingBudgetId = item.id,
                    categoryId = item.categoryId,
                    periodMonth = item.periodMonth,
                    periodYear = item.periodYear.toString(),
                    limitAmount = apiDecimalToInputText(item.limitAmount),
                    warningPercent = formatPercentInput(item.warningPercent),
                    criticalPercent = formatPercentInput(item.criticalPercent),
                ),
            )
        }
    }

    fun onCloseForm() {
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(isFormDialogVisible = false, formErrorMessage = null) }
    }

    fun onCategoryChange(id: String) = _uiState.update { it.copy(form = it.form.copy(categoryId = id, categoryError = null), formErrorMessage = null) }
    fun onFormMonthChange(month: Int) = _uiState.update { it.copy(form = it.form.copy(periodMonth = month, periodError = null), formErrorMessage = null) }
    fun onFormYearChange(year: String) = _uiState.update {
        val digits = year.filter(Char::isDigit).take(4)
        it.copy(form = it.form.copy(periodYear = digits, periodError = null), formErrorMessage = null)
    }
    fun onLimitAmountChange(value: String) = _uiState.update {
        it.copy(form = it.form.copy(limitAmount = sanitizeRupiahInput(value), amountError = null), formErrorMessage = null)
    }
    fun onWarningPercentChange(value: String) = _uiState.update {
        it.copy(form = it.form.copy(warningPercent = value.filter { c -> c.isDigit() || c == '.' }.take(5), alertRulesError = null), formErrorMessage = null)
    }
    fun onCriticalPercentChange(value: String) = _uiState.update {
        it.copy(form = it.form.copy(criticalPercent = value.filter { c -> c.isDigit() || c == '.' }.take(5), alertRulesError = null), formErrorMessage = null)
    }

    fun onSaveBudget() {
        val state = _uiState.value
        if (state.isSaving || !state.isPro) return
        val form = state.form

        val categoryError = when {
            form.categoryId != null -> null
            state.expenseCategories.isEmpty() ->
                "Belum ada kategori pengeluaran. Buat kategori Pengeluaran terlebih dahulu."
            else -> "Pilih kategori pengeluaran."
        }
        val parsedYear = form.periodYear.trim().toIntOrNull()
        val periodError = when {
            form.periodMonth !in 1..12 -> "Bulan harus antara 1 dan 12."
            parsedYear == null || parsedYear < 2024 -> "Tahun periode minimal 2024."
            else -> null
        }

        val amountValue = form.limitAmount.trim().replace(',', '.').toBigDecimalOrNull()
        val amountError = if (
            amountValue == null ||
            amountValue <= BigDecimal.ZERO ||
            amountValue.scale().coerceAtLeast(0) > 2 ||
            amountValue > MAX_AMOUNT
        ) {
            "Masukkan batas anggaran lebih dari Rp0, maksimal dua angka desimal."
        } else {
            null
        }

        val warning = form.warningPercent.trim().ifEmpty { "80" }.toDoubleOrNull()
        val critical = form.criticalPercent.trim().ifEmpty { "100" }.toDoubleOrNull()
        val alertRulesError = if (
            warning == null || critical == null ||
            !warning.isFinite() || !critical.isFinite() ||
            warning < 0.0 || critical > 100.0 || warning >= critical
        ) {
            "Ambang peringatan harus lebih kecil dari ambang kritis (dalam rentang 0% sampai 100%)."
        } else {
            null
        }

        if (categoryError != null || periodError != null || amountError != null || alertRulesError != null) {
            _uiState.update {
                it.copy(
                    form = form.copy(
                        categoryError = categoryError,
                        periodError = periodError,
                        amountError = amountError,
                        alertRulesError = alertRulesError,
                    ),
                )
            }
            return
        }

        val request = BudgetMutationRequest(
            categoryId = form.categoryId!!,
            periodMonth = form.periodMonth,
            periodYear = parsedYear!!,
            limitAmount = amountValue!!.setScale(2).toPlainString(),
            alertRules = BudgetAlertRulesInputDto(warningPercent = warning!!, criticalPercent = critical!!),
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, formErrorMessage = null) }
            val result = if (form.editingBudgetId == null) {
                repository.createBudget(request)
            } else {
                repository.updateBudget(form.editingBudgetId, request)
            }
            when (result) {
                is BudgetResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            isFormDialogVisible = false,
                            infoMessage = if (form.isEditMode) "Anggaran bulanan diperbarui." else "Anggaran bulanan berhasil ditambahkan.",
                        )
                    }
                    refresh()
                }
                is BudgetResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            formErrorMessage = result.error.message,
                            form = it.form.copy(
                                categoryError = result.error.fields["category_id"] ?: it.form.categoryError,
                                periodError = result.error.fields["period_month"] ?: result.error.fields["period_year"] ?: it.form.periodError,
                                amountError = result.error.fields["limit_amount"] ?: it.form.amountError,
                                alertRulesError = result.error.fields["alert_rules"] ?: it.form.alertRulesError,
                            ),
                        )
                    }
                }
            }
        }
    }

    fun onRequestDelete(item: MonthlyBudgetItem) {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(deletingBudget = item, deleteErrorMessage = null) }
    }

    fun onDismissDelete() {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(deletingBudget = null, deleteErrorMessage = null) }
    }

    fun onConfirmDelete() {
        val item = _uiState.value.deletingBudget ?: return
        if (_uiState.value.isDeleting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, deleteErrorMessage = null) }
            when (val result = repository.deleteBudget(item.id)) {
                is BudgetResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            deletingBudget = null,
                            infoMessage = "Anggaran \"${item.categoryName}\" dihapus.",
                        )
                    }
                    refresh()
                }
                is BudgetResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            deleteErrorMessage = result.error.message,
                        )
                    }
                }
            }
        }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 350L
        val MAX_AMOUNT = BigDecimal("9999999999999.99")
    }
}

private fun currentJakartaDate(): LocalDate = LocalDate.now(ZoneId.of("Asia/Jakarta"))

private fun formatPercentInput(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()
