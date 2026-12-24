package com.example.tokosync.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tokosync.data.model.Purchase
import com.example.tokosync.data.model.PurchaseRequest
import com.example.tokosync.data.remote.RetrofitClient
import com.example.tokosync.data.repository.PurchaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Menyimpan state pembelian dan query pencarian pengguna. */
data class PurchaseUiState(
    val isLoading: Boolean = false,
    val purchases: List<Purchase> = emptyList(),
    val allPurchases: List<Purchase> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null
)

/** ViewModel yang menghubungkan screen pembelian dengan repository. */
class PurchaseViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PurchaseRepository(RetrofitClient.api(application))
    private val _uiState = MutableStateFlow(PurchaseUiState())
    val uiState: StateFlow<PurchaseUiState> = _uiState

    init { loadPurchases() }

    /** Memuat daftar pembelian dari backend. */
    fun loadPurchases() {
        viewModelScope.launch {
            _uiState.value = PurchaseUiState(isLoading = true)
            repository.getPurchases().fold(
                { _uiState.value = PurchaseUiState(purchases = it, allPurchases = it) },
                { _uiState.value = PurchaseUiState(errorMessage = it.message) }
            )
        }
    }

    /** Menyaring pembelian berdasarkan nomor transaksi atau nama supplier. */
    fun searchPurchases(query: String) {
        val allPurchases = _uiState.value.allPurchases
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            purchases = allPurchases.filter {
                query.isBlank() ||
                    it.no_transaksi.orEmpty().contains(query, true) ||
                    it.nama_supplier.orEmpty().contains(query, true)
            }
        )
    }

    /** Membuat transaksi pembelian baru atau memperbarui transaksi. */
    fun savePurchase(id: Int?, request: PurchaseRequest) {
        viewModelScope.launch {
            val result = if (id == null) repository.createPurchase(request)
            else repository.updatePurchase(id, request)
            result.onSuccess { loadPurchases() }
                .onFailure { _uiState.value = _uiState.value.copy(errorMessage = it.message) }
        }
    }

    /** Mengambil detail pembelian berdasarkan ID. */
    fun loadPurchase(id: Int, onLoaded: (Purchase) -> Unit) {
        viewModelScope.launch {
            repository.getPurchase(id).onSuccess(onLoaded)
                .onFailure { _uiState.value = _uiState.value.copy(errorMessage = it.message) }
        }
    }

    /** Menghapus transaksi pembelian dan memuat ulang daftar. */
    fun deletePurchase(id: Int) {
        viewModelScope.launch {
            repository.deletePurchase(id)
                .onSuccess { loadPurchases() }
                .onFailure { _uiState.value = _uiState.value.copy(errorMessage = it.message) }
        }
    }
}
