package com.example.tokosync.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tokosync.data.model.Sale
import com.example.tokosync.data.model.SaleRequest
import com.example.tokosync.data.remote.RetrofitClient
import com.example.tokosync.data.repository.SaleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Menyimpan state penjualan dan query pencarian pengguna. */
data class SaleUiState(
    val isLoading: Boolean = false,
    val sales: List<Sale> = emptyList(),
    val allSales: List<Sale> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null
)

/** ViewModel yang menghubungkan screen penjualan dengan repository. */
class SaleViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SaleRepository(RetrofitClient.api(application))
    private val _uiState = MutableStateFlow(SaleUiState())
    val uiState: StateFlow<SaleUiState> = _uiState

    init { loadSales() }

    /** Memuat daftar penjualan dari backend. */
    fun loadSales() {
        viewModelScope.launch {
            _uiState.value = SaleUiState(isLoading = true)
            repository.getSales().fold(
                { _uiState.value = SaleUiState(sales = it, allSales = it) },
                { _uiState.value = SaleUiState(errorMessage = it.message) }
            )
        }
    }

    /** Menyaring penjualan berdasarkan nomor transaksi atau metode pembayaran. */
    fun searchSales(query: String) {
        val allSales = _uiState.value.allSales
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            sales = allSales.filter {
                query.isBlank() ||
                    it.no_transaksi.orEmpty().contains(query, true) ||
                    it.metode_pembayaran.orEmpty().contains(query, true)
            }
        )
    }

    /** Membuat transaksi penjualan baru atau memperbarui transaksi. */
    fun saveSale(id: Int?, request: SaleRequest) {
        viewModelScope.launch {
            val result = if (id == null) repository.createSale(request)
            else repository.updateSale(id, request)
            result.onSuccess { loadSales() }
                .onFailure { _uiState.value = _uiState.value.copy(errorMessage = it.message) }
        }
    }

    /** Mengambil detail penjualan berdasarkan ID. */
    fun loadSale(id: Int, onLoaded: (Sale) -> Unit) {
        viewModelScope.launch {
            repository.getSale(id).onSuccess(onLoaded)
                .onFailure { _uiState.value = _uiState.value.copy(errorMessage = it.message) }
        }
    }

    /** Menghapus transaksi penjualan dan memuat ulang daftar. */
    fun deleteSale(id: Int) {
        viewModelScope.launch {
            repository.deleteSale(id)
                .onSuccess { loadSales() }
                .onFailure { _uiState.value = _uiState.value.copy(errorMessage = it.message) }
        }
    }
}
