package com.example.tokosync.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tokosync.data.model.Supplier
import com.example.tokosync.data.model.SupplierRequest
import com.example.tokosync.data.remote.RetrofitClient
import com.example.tokosync.data.repository.SupplierRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Menyimpan state supplier, termasuk data asli dan kata pencarian. */
data class SupplierUiState(
    val isLoading: Boolean = false,
    val suppliers: List<Supplier> = emptyList(),
    val allSuppliers: List<Supplier> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null
)

/** ViewModel yang menghubungkan screen supplier dengan repository. */
class SupplierViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SupplierRepository(RetrofitClient.api(application))
    private val _uiState = MutableStateFlow(SupplierUiState())
    val uiState: StateFlow<SupplierUiState> = _uiState

    init { loadSuppliers() }

    /** Memuat daftar supplier dari backend. */
    fun loadSuppliers() {
        viewModelScope.launch {
            _uiState.value = SupplierUiState(isLoading = true)
            repository.getSuppliers().fold(
                { _uiState.value = SupplierUiState(suppliers = it, allSuppliers = it) },
                { _uiState.value = SupplierUiState(errorMessage = it.message) }
            )
        }
    }

    /** Menyaring supplier berdasarkan nama atau nomor telepon. */
    fun searchSuppliers(query: String) {
        val allSuppliers = _uiState.value.allSuppliers
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            suppliers = allSuppliers.filter {
                query.isBlank() ||
                    it.nama_supplier.contains(query, ignoreCase = true) ||
                    it.no_telepon.orEmpty().contains(query, ignoreCase = true)
            }
        )
    }

    /** Membuat supplier baru atau memperbarui supplier yang sudah ada. */
    fun saveSupplier(id: Int?, name: String, address: String?, phone: String?) {
        if (name.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Nama supplier wajib diisi")
            return
        }
        viewModelScope.launch {
            val request = SupplierRequest(name, address, phone)
            val result = if (id == null) repository.createSupplier(request)
            else repository.updateSupplier(id, request)
            result.onSuccess { loadSuppliers() }
                .onFailure { _uiState.value = _uiState.value.copy(errorMessage = it.message) }
        }
    }

    /** Menghapus supplier berdasarkan ID. */
    fun deleteSupplier(id: Int) {
        viewModelScope.launch {
            repository.deleteSupplier(id)
                .onSuccess { loadSuppliers() }
                .onFailure { _uiState.value = _uiState.value.copy(errorMessage = it.message) }
        }
    }
}
