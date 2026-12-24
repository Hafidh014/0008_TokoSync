package com.example.tokosync.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tokosync.data.model.Category
import com.example.tokosync.data.model.CategoryRequest
import com.example.tokosync.R
import com.example.tokosync.data.remote.RetrofitClient
import com.example.tokosync.data.repository.CategoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Menyimpan kondisi tampilan halaman kategori. */
data class CategoryUiState(
    val isLoading: Boolean = false,
    val categories: List<Category> = emptyList(),
    val errorMessage: String? = null
)

/** ViewModel yang menghubungkan UI kategori dengan repository. */
class CategoryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CategoryRepository(RetrofitClient.api(application))
    private val _uiState = MutableStateFlow(CategoryUiState())
    val uiState: StateFlow<CategoryUiState> = _uiState

    init { loadCategories() }

    /** Membuat kategori baru atau memperbarui kategori yang sudah ada. */
    fun saveCategory(id: Int?, name: String, description: String?) {
        if (name.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = getApplication<Application>().getString(R.string.category_name_required)
            )
            return
        }
        viewModelScope.launch {
            val request = CategoryRequest(name, description)
            val result = if (id == null) repository.createCategory(request)
            else repository.updateCategory(id, request)
            result.onSuccess { loadCategories() }
                .onFailure { _uiState.value = _uiState.value.copy(errorMessage = it.message) }
        }
    }

    /** Menghapus kategori dan memuat ulang daftar setelah berhasil. */
    fun deleteCategory(id: Int) {
        viewModelScope.launch {
            repository.deleteCategory(id)
                .onSuccess { loadCategories() }
                .onFailure { _uiState.value = _uiState.value.copy(errorMessage = it.message) }
        }
    }

    fun loadCategories() {
        viewModelScope.launch {
            _uiState.value = CategoryUiState(isLoading = true)
            repository.getCategories().fold(
                onSuccess = { _uiState.value = CategoryUiState(categories = it) },
                onFailure = { _uiState.value = CategoryUiState(errorMessage = it.message) }
            )
        }
    }
}
