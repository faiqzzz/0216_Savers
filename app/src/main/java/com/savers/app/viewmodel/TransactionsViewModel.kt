package com.savers.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.savers.app.data.remote.CreateTransactionRequest
import com.savers.app.data.remote.UpdateTransactionRequest
import com.savers.app.data.repository.AuthUser
import com.savers.app.data.repository.SavingTarget
import com.savers.app.data.repository.TransactionCategory
import com.savers.app.data.repository.TransactionItem
import com.savers.app.data.repository.TransactionRepository
import com.savers.app.data.repository.TransactionResult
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
import java.text.NumberFormat
import java.util.Locale
import java.util.UUID

data class TransactionFormUiState(
    val editingTransactionId: String? = null,
    val pendingRequestId: String = UUID.randomUUID().toString(),
    val originalTargetId: String? = null,
    val originalAmount: String? = null,
    val originalTransactionDate: String? = null,
    val extraAttributes: Map<String, String> = emptyMap(),
    val type: String = "DEPOSIT",
    val targetId: String? = null,
    val categoryId: String? = null,
    val amount: String = "",
    val note: String = "",
    val targetError: String? = null,
    val categoryError: String? = null,
    val amountError: String? = null,
    val noteError: String? = null,
) {
    val isEditMode: Boolean get() = editingTransactionId != null
}

data class TransactionsUiState(
    val user: AuthUser,
    val categories: List<TransactionCategory> = emptyList(),
    val targets: List<SavingTarget> = emptyList(),
    val transactions: List<TransactionItem> = emptyList(),
    val query: String = "",
    val typeFilter: String? = null,
    val form: TransactionFormUiState = TransactionFormUiState(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isFormDialogVisible: Boolean = false,
    val deletingTransaction: TransactionItem? = null,
    val isDeleting: Boolean = false,
    val deleteErrorMessage: String? = null,
    val errorMessage: String? = null,
    val formErrorMessage: String? = null,
) {
    val activeTargets: List<SavingTarget>
        get() = targets.filter { it.status == "ACTIVE" }

    fun categoriesForType(transactionType: String): List<TransactionCategory> {
        val expected = when (transactionType) {
            "DEPOSIT" -> "SAVING"
            "INCOME" -> "INCOME"
            else -> "EXPENSE"
        }
        return categories.filter { it.type == expected }
    }
}

class TransactionsViewModel(
    user: AuthUser,
    private val repository: TransactionRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TransactionsUiState(user = user))
    val uiState: StateFlow<TransactionsUiState> = _uiState.asStateFlow()
    private var refreshJob: Job? = null
    private var searchDebounceJob: Job? = null

    init { refresh() }

    fun refresh() {
        searchDebounceJob?.cancel()
        refreshJob?.cancel()
        val querySnapshot = _uiState.value.query
        val filterSnapshot = _uiState.value.typeFilter
        refreshJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val categoriesRes = repository.loadCategories()
            val targetsRes = repository.loadTargets()
            val txRes = repository.loadTransactions(querySnapshot, filterSnapshot)
            _uiState.update { current ->
                val catList = (categoriesRes as? TransactionResult.Success)?.data ?: current.categories
                val tgtList = (targetsRes as? TransactionResult.Success)?.data ?: current.targets
                val txList = (txRes as? TransactionResult.Success)?.data ?: current.transactions
                current.copy(
                    categories = catList,
                    targets = tgtList,
                    transactions = txList,
                    isLoading = false,
                    errorMessage = (txRes as? TransactionResult.Failure)?.error?.message
                        ?: (targetsRes as? TransactionResult.Failure)?.error?.message
                        ?: (categoriesRes as? TransactionResult.Failure)?.error?.message,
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

    fun onTypeFilterChange(type: String?) {
        _uiState.update { it.copy(typeFilter = type) }
        refresh()
    }

    fun onOpenCreate(defaultType: String = "DEPOSIT") {
        val current = _uiState.value
        val initialType = if (defaultType == "DEPOSIT" && current.activeTargets.isEmpty()) "EXPENSE" else defaultType
        val firstTarget = if (initialType == "DEPOSIT") current.activeTargets.firstOrNull() else null
        val firstCat = if (initialType == "DEPOSIT") {
            firstTarget?.categoryId
        } else {
            current.categoriesForType(initialType).firstOrNull()?.id
        }
        _uiState.update {
            it.copy(
                isFormDialogVisible = true,
                formErrorMessage = null,
                form = TransactionFormUiState(
                    pendingRequestId = UUID.randomUUID().toString(),
                    type = initialType,
                    targetId = firstTarget?.id,
                    categoryId = firstCat,
                ),
            )
        }
    }

    fun onOpenEdit(item: TransactionItem) {
        _uiState.update {
            it.copy(
                isFormDialogVisible = true,
                formErrorMessage = null,
                form = TransactionFormUiState(
                    editingTransactionId = item.id,
                    originalTargetId = item.targetId,
                    originalAmount = item.amount,
                    originalTransactionDate = item.transactionDate,
                    extraAttributes = item.extraAttributes,
                    type = item.type,
                    targetId = item.targetId,
                    categoryId = item.categoryId,
                    amount = apiDecimalToInputText(item.amount),
                    note = item.note.orEmpty(),
                ),
            )
        }
    }

    fun onCloseForm() {
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(isFormDialogVisible = false, formErrorMessage = null) }
    }

    fun onTypeChange(newType: String) {
        val current = _uiState.value
        val nextTargetObj = if (newType == "DEPOSIT") {
            current.targets.firstOrNull { it.id == current.form.targetId }
                ?: current.activeTargets.firstOrNull()
        } else {
            null
        }
        val matchingCats = current.categoriesForType(newType)
        val nextCategory = if (newType == "DEPOSIT") {
            nextTargetObj?.categoryId
        } else {
            matchingCats.firstOrNull { it.id == current.form.categoryId }?.id
                ?: matchingCats.firstOrNull()?.id
        }
        _uiState.update {
            it.copy(
                formErrorMessage = null,
                form = it.form.copy(
                    type = newType,
                    categoryId = nextCategory,
                    targetId = nextTargetObj?.id,
                    targetError = null,
                    categoryError = null,
                    amountError = null,
                ),
            )
        }
    }

    fun onTargetChange(targetId: String) = _uiState.update { state ->
        val matchedTarget = state.targets.firstOrNull { it.id == targetId }
        state.copy(
            form = state.form.copy(
                targetId = targetId,
                categoryId = matchedTarget?.categoryId ?: state.form.categoryId,
                targetError = null,
                categoryError = null,
                amountError = null,
            ),
            formErrorMessage = null,
        )
    }

    fun onCategoryChange(categoryId: String) = _uiState.update {
        it.copy(form = it.form.copy(categoryId = categoryId, categoryError = null), formErrorMessage = null)
    }

    fun onAmountChange(raw: String) = _uiState.update {
        it.copy(form = it.form.copy(amount = sanitizeRupiahInput(raw), amountError = null), formErrorMessage = null)
    }

    fun onNoteChange(raw: String) = _uiState.update {
        it.copy(form = it.form.copy(note = raw, noteError = null), formErrorMessage = null)
    }

    fun onSaveTransaction() {
        val state = _uiState.value
        if (state.isSaving) return
        val form = state.form

        val categoryError = when {
            form.categoryId != null -> null
            state.categoriesForType(form.type).isEmpty() ->
                "Belum ada kategori untuk jenis transaksi ini. Buat kategori terlebih dahulu."
            else -> "Pilih kategori yang sesuai."
        }

        val amountNormalized = form.amount.trim().replace(',', '.')
        val amountValue = amountNormalized.toBigDecimalOrNull()
        var amountError = if (
            amountValue == null ||
            amountValue <= BigDecimal.ZERO ||
            amountValue.scale().coerceAtLeast(0) > 2 ||
            amountValue > MAX_AMOUNT
        ) {
            "Masukkan nominal lebih dari Rp0, maksimal dua angka desimal."
        } else {
            null
        }

        val noteTrimmed = form.note.trim()
        val noteError = if (noteTrimmed.codePointCount(0, noteTrimmed.length) > 500) {
            "Catatan maksimal 500 karakter."
        } else {
            null
        }

        var targetError: String? = null
        if (form.type == "DEPOSIT") {
            val selectedTarget = state.targets.firstOrNull { it.id == form.targetId }
            if (selectedTarget == null) {
                targetError = if (state.activeTargets.isEmpty()) {
                    "Belum ada target tabungan aktif. Buat atau aktifkan target terlebih dahulu."
                } else {
                    "Pilih target tabungan aktif."
                }
            } else {
                val sameTargetEdit = form.isEditMode && form.originalTargetId == selectedTarget.id
                val oldAmount = if (sameTargetEdit) form.originalAmount?.toBigDecimalOrNull() ?: BigDecimal.ZERO else BigDecimal.ZERO
                val effectiveRemaining = (selectedTarget.remainingAmount.toBigDecimalOrNull() ?: BigDecimal.ZERO) + oldAmount
                val isIncreaseOrNew = !sameTargetEdit || (amountValue != null && amountValue > oldAmount)

                if (isIncreaseOrNew && selectedTarget.status != "ACTIVE") {
                    targetError = if (selectedTarget.status == "COMPLETED") {
                        "Target \"${selectedTarget.title}\" sudah penuh (selesai) dan tidak dapat menerima setoran tambahan."
                    } else {
                        "Target \"${selectedTarget.title}\" sedang dijeda. Aktifkan kembali sebelum menyetor."
                    }
                } else if (amountError == null && amountValue != null && amountValue > effectiveRemaining) {
                    amountError = "Nominal setoran melebihi sisa target (${formatRupiahPlain(effectiveRemaining)})."
                }
            }
        }

        if (targetError != null || categoryError != null || amountError != null || noteError != null) {
            _uiState.update {
                it.copy(
                    form = form.copy(
                        targetError = targetError,
                        categoryError = categoryError,
                        amountError = amountError,
                        noteError = noteError,
                    ),
                )
            }
            return
        }

        val apiAmount = amountValue!!.setScale(2).toPlainString()
        val finalNote = noteTrimmed.ifEmpty { null }
        val finalTargetId = if (form.type == "DEPOSIT") form.targetId else null

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, formErrorMessage = null) }
            val result = if (form.editingTransactionId == null) {
                repository.createTransaction(
                    CreateTransactionRequest(
                        id = form.pendingRequestId,
                        type = form.type,
                        targetId = finalTargetId,
                        categoryId = form.categoryId!!,
                        amount = apiAmount,
                        note = finalNote,
                        extraAttributes = form.extraAttributes,
                    ),
                )
            } else {
                repository.updateTransaction(
                    id = form.editingTransactionId,
                    request = UpdateTransactionRequest(
                        type = form.type,
                        targetId = finalTargetId,
                        categoryId = form.categoryId!!,
                        amount = apiAmount,
                        note = finalNote,
                        transactionDate = form.originalTransactionDate,
                        extraAttributes = form.extraAttributes,
                    ),
                )
            }

            when (result) {
                is TransactionResult.Success -> {
                    _uiState.update { current ->
                        val updatedList = if (form.editingTransactionId == null) {
                            listOf(result.data) + current.transactions.filterNot { it.id == result.data.id }
                        } else {
                            current.transactions.map { if (it.id == result.data.id) result.data else it }
                        }
                        current.copy(
                            isSaving = false,
                            isFormDialogVisible = false,
                            formErrorMessage = null,
                            transactions = updatedList,
                        )
                    }
                    refresh()
                }
                is TransactionResult.Failure -> {
                    val err = result.error
                    _uiState.update { current ->
                        current.copy(
                            isSaving = false,
                            formErrorMessage = err.message,
                            form = current.form.copy(
                                targetError = err.fields["target_id"],
                                categoryError = err.fields["category_id"],
                                amountError = err.fields["amount"],
                                noteError = err.fields["note"],
                            ),
                        )
                    }
                }
            }
        }
    }

    fun onRequestDelete(item: TransactionItem) {
        _uiState.update { it.copy(deletingTransaction = item, deleteErrorMessage = null) }
    }

    fun onDismissDelete() {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(deletingTransaction = null, deleteErrorMessage = null) }
    }

    fun onConfirmDelete() {
        val state = _uiState.value
        if (state.isDeleting) return
        val item = state.deletingTransaction ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, deleteErrorMessage = null) }
            when (val result = repository.deleteTransaction(item.id)) {
                is TransactionResult.Success -> {
                    _uiState.update { current ->
                        current.copy(
                            isDeleting = false,
                            deletingTransaction = null,
                            deleteErrorMessage = null,
                            transactions = current.transactions.filterNot { it.id == item.id },
                        )
                    }
                    refresh()
                }
                is TransactionResult.Failure -> {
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

    private companion object {
        val MAX_AMOUNT = BigDecimal("9999999999999.99")
        const val SEARCH_DEBOUNCE_MS = 350L

        fun formatRupiahPlain(amount: BigDecimal): String =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
                minimumFractionDigits = 0
                maximumFractionDigits = 2
            }.format(amount)
    }
}
