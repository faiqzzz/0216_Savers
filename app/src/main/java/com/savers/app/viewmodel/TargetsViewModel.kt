package com.savers.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.savers.app.data.remote.CreateTargetRequest
import com.savers.app.data.repository.AuthUser
import com.savers.app.data.repository.SavingCategory
import com.savers.app.data.repository.SavingTarget
import com.savers.app.data.repository.TargetRepository
import com.savers.app.data.repository.TargetResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import java.time.ZoneId

data class TargetFormUiState(
    val title: String = "",
    val categoryId: String? = null,
    val targetAmount: String = "",
    val deadline: String = "",
    val customKey: String = "",
    val customValue: String = "",
    val titleError: String? = null,
    val categoryError: String? = null,
    val amountError: String? = null,
    val deadlineError: String? = null,
    val customFieldError: String? = null,
)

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
    val errorMessage: String? = null,
    val formErrorMessage: String? = null,
)

class TargetsViewModel(
    user: AuthUser,
    private val repository: TargetRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TargetsUiState(user = user))
    val uiState: StateFlow<TargetsUiState> = _uiState.asStateFlow()

    init { refresh() }

    fun refresh() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val categories = repository.loadCategories()
            val targets = repository.loadTargets(_uiState.value.query, _uiState.value.statusFilter)
            _uiState.update { current ->
                val categoryList = (categories as? TargetResult.Success)?.data.orEmpty()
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

    fun onQueryChange(value: String) { _uiState.update { it.copy(query = value) } }
    fun onSearch() = refresh()
    fun onStatusFilterChange(value: String?) {
        _uiState.update { it.copy(statusFilter = value) }
        refresh()
    }

    fun onOpenCreate() {
        val firstCategory = _uiState.value.categories.firstOrNull()?.id
        _uiState.update { it.copy(isCreateDialogVisible = true, formErrorMessage = null, form = TargetFormUiState(categoryId = firstCategory)) }
    }
    fun onCloseCreate() { _uiState.update { it.copy(isCreateDialogVisible = false, formErrorMessage = null) } }
    fun onTitleChange(value: String) = _uiState.update { it.copy(form = it.form.copy(title = value, titleError = null), formErrorMessage = null) }
    fun onCategoryChange(value: String) = _uiState.update { it.copy(form = it.form.copy(categoryId = value, categoryError = null), formErrorMessage = null) }
    fun onAmountChange(value: String) = _uiState.update { it.copy(form = it.form.copy(targetAmount = value, amountError = null), formErrorMessage = null) }
    fun onDeadlineChange(value: String) = _uiState.update { it.copy(form = it.form.copy(deadline = value, deadlineError = null), formErrorMessage = null) }
    fun onCustomKeyChange(value: String) = _uiState.update { it.copy(form = it.form.copy(customKey = value, customFieldError = null), formErrorMessage = null) }
    fun onCustomValueChange(value: String) = _uiState.update { it.copy(form = it.form.copy(customValue = value, customFieldError = null), formErrorMessage = null) }

    fun onSaveTarget() {
        val state = _uiState.value
        if (state.isCreating) return
        val form = state.form
        val titleError = when { form.title.trim().isEmpty() -> "Judul target wajib diisi."; form.title.trim().length > 120 -> "Judul maksimal 120 karakter."; else -> null }
        val categoryError = if (form.categoryId == null) "Pilih kategori tabungan." else null
        val amount = form.targetAmount.trim().replace(',', '.')
        val amountValue = amount.toBigDecimalOrNull()
        val amountError = if (amountValue == null || amountValue <= BigDecimal.ZERO || amountValue.scale().coerceAtLeast(0) > 2 || amountValue > BigDecimal("9999999999999.99")) "Masukkan nominal lebih dari Rp0, maksimal dua desimal." else null
        val deadline = runCatching { LocalDate.parse(form.deadline.trim()) }.getOrNull()
        val today = LocalDate.now(ZoneId.of("Asia/Jakarta"))
        val deadlineError = if (deadline == null || deadline.isBefore(today)) "Gunakan tanggal hari ini atau setelahnya (YYYY-MM-DD)." else null
        val key = form.customKey.trim()
        val value = form.customValue.trim()
        val customFieldError = if (key.isEmpty() xor value.isEmpty()) "Isi nama dan nilai field dinamis, atau kosongkan keduanya." else null
        if (titleError != null || categoryError != null || amountError != null || deadlineError != null || customFieldError != null) {
            _uiState.update { it.copy(form = form.copy(titleError = titleError, categoryError = categoryError, amountError = amountError, deadlineError = deadlineError, customFieldError = customFieldError)) }
            return
        }
        val normalizedAmount = amountValue!!.setScale(2).toPlainString()
        val customFields = if (key.isEmpty()) emptyMap() else mapOf(key to value)
        viewModelScope.launch {
            _uiState.update { it.copy(isCreating = true, formErrorMessage = null) }
            when (val result = repository.createTarget(CreateTargetRequest(form.categoryId!!, form.title.trim(), normalizedAmount, deadline!!.toString(), customFields))) {
                is TargetResult.Success -> {
                    _uiState.update { it.copy(isCreating = false, isCreateDialogVisible = false, targets = listOf(result.data) + it.targets) }
                    refresh()
                }
                is TargetResult.Failure -> {
                    val error = result.error
                    _uiState.update { current -> current.copy(isCreating = false, formErrorMessage = error.message, form = current.form.copy(titleError = error.fields["title"], categoryError = error.fields["category_id"], amountError = error.fields["target_amount"], deadlineError = error.fields["deadline"], customFieldError = error.fields["custom_fields"])) }
                }
            }
        }
    }
}
