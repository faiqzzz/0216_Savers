package com.savers.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.savers.app.data.remote.CategoryMutationRequest
import com.savers.app.data.repository.AuthUser
import com.savers.app.data.repository.CategoryItem
import com.savers.app.data.repository.CategoryRepository
import com.savers.app.data.repository.CategoryResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CategoryFormUiState(
    val editingCategoryId: String? = null,
    val name: String = "",
    val type: String = "SAVING",
    val colorHex: String = "",
    val icon: String? = null,
    val metadata: Map<String, String> = emptyMap(),
    val nameError: String? = null,
    val typeError: String? = null,
    val colorError: String? = null,
) {
    val isEditMode: Boolean get() = editingCategoryId != null
}

data class CategoriesUiState(
    val user: AuthUser,
    val categories: List<CategoryItem> = emptyList(),
    val query: String = "",
    val typeFilter: String? = null,
    val form: CategoryFormUiState = CategoryFormUiState(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isFormDialogVisible: Boolean = false,
    val deletingCategory: CategoryItem? = null,
    val isDeleting: Boolean = false,
    val deleteErrorMessage: String? = null,
    val errorMessage: String? = null,
    val formErrorMessage: String? = null,
)

class CategoriesViewModel(
    user: AuthUser,
    private val repository: CategoryRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(CategoriesUiState(user = user))
    val uiState: StateFlow<CategoriesUiState> = _uiState.asStateFlow()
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
            when (val res = repository.loadCategories(querySnapshot, filterSnapshot)) {
                is CategoryResult.Success -> _uiState.update {
                    it.copy(categories = res.data, isLoading = false, errorMessage = null)
                }
                is CategoryResult.Failure -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.error.message)
                }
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

    fun onOpenCreate() {
        val defaultType = _uiState.value.typeFilter ?: "SAVING"
        _uiState.update {
            it.copy(
                isFormDialogVisible = true,
                formErrorMessage = null,
                form = CategoryFormUiState(type = defaultType),
            )
        }
    }

    fun onOpenEdit(category: CategoryItem) {
        if (category.isDefault) return
        _uiState.update {
            it.copy(
                isFormDialogVisible = true,
                formErrorMessage = null,
                form = CategoryFormUiState(
                    editingCategoryId = category.id,
                    name = category.name,
                    type = category.type,
                    colorHex = category.colorHex.orEmpty(),
                    icon = category.icon,
                    metadata = category.metadata,
                ),
            )
        }
    }

    fun onCloseForm() {
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(isFormDialogVisible = false, formErrorMessage = null) }
    }

    fun onNameChange(value: String) = _uiState.update {
        it.copy(form = it.form.copy(name = value, nameError = null), formErrorMessage = null)
    }

    fun onTypeChange(value: String) = _uiState.update {
        it.copy(form = it.form.copy(type = value, typeError = null), formErrorMessage = null)
    }

    fun onColorChange(value: String) = _uiState.update {
        it.copy(form = it.form.copy(colorHex = value, colorError = null), formErrorMessage = null)
    }

    fun onSaveCategory() {
        val state = _uiState.value
        if (state.isSaving) return
        val form = state.form

        val trimmedName = form.name.trim()
        val nameError = when {
            trimmedName.isEmpty() -> "Nama kategori wajib diisi."
            trimmedName.codePointCount(0, trimmedName.length) > 80 -> "Nama kategori maksimal 80 karakter."
            else -> null
        }

        val trimmedColor = form.colorHex.trim()
        val colorError = if (trimmedColor.isNotEmpty() && !COLOR_HEX_REGEX.matches(trimmedColor)) {
            "Format warna harus #RRGGBB (contoh: #0F766E)."
        } else {
            null
        }

        if (nameError != null || colorError != null) {
            _uiState.update {
                it.copy(form = form.copy(nameError = nameError, colorError = colorError))
            }
            return
        }

        val request = CategoryMutationRequest(
            name = trimmedName,
            type = form.type,
            icon = form.icon,
            colorHex = trimmedColor.ifEmpty { null }?.uppercase(),
            metadata = form.metadata,
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, formErrorMessage = null) }
            val result = if (form.editingCategoryId == null) {
                repository.createCategory(request)
            } else {
                repository.updateCategory(form.editingCategoryId, request)
            }
            when (result) {
                is CategoryResult.Success -> {
                    _uiState.update { current ->
                        val updated = if (form.editingCategoryId == null) {
                            current.categories + result.data
                        } else {
                            current.categories.map { if (it.id == result.data.id) result.data else it }
                        }
                        current.copy(
                            isSaving = false,
                            isFormDialogVisible = false,
                            formErrorMessage = null,
                            categories = updated,
                        )
                    }
                    refresh()
                }
                is CategoryResult.Failure -> {
                    val err = result.error
                    _uiState.update { current ->
                        current.copy(
                            isSaving = false,
                            formErrorMessage = err.message,
                            form = current.form.copy(
                                nameError = err.fields["name"],
                                typeError = err.fields["type"],
                                colorError = err.fields["color_hex"],
                            ),
                        )
                    }
                }
            }
        }
    }

    fun onRequestDelete(category: CategoryItem) {
        if (category.isDefault) return
        _uiState.update { it.copy(deletingCategory = category, deleteErrorMessage = null) }
    }

    fun onDismissDelete() {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(deletingCategory = null, deleteErrorMessage = null) }
    }

    fun onConfirmDelete() {
        val state = _uiState.value
        if (state.isDeleting) return
        val category = state.deletingCategory ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, deleteErrorMessage = null) }
            when (val res = repository.deleteCategory(category.id)) {
                is CategoryResult.Success -> {
                    _uiState.update { current ->
                        current.copy(
                            isDeleting = false,
                            deletingCategory = null,
                            deleteErrorMessage = null,
                            categories = current.categories.filterNot { it.id == category.id },
                        )
                    }
                    refresh()
                }
                is CategoryResult.Failure -> {
                    _uiState.update { current ->
                        current.copy(
                            isDeleting = false,
                            deleteErrorMessage = res.error.message,
                        )
                    }
                }
            }
        }
    }

    private companion object {
        val COLOR_HEX_REGEX = Regex("^#[0-9A-Fa-f]{6}$")
        const val SEARCH_DEBOUNCE_MS = 350L
    }
}
