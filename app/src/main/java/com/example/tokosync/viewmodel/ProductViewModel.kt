package com.example.tokosync.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tokosync.R
import com.example.tokosync.data.model.Product
import com.example.tokosync.data.model.ProductRequest
import com.example.tokosync.data.remote.RetrofitClient
import com.example.tokosync.data.repository.ProductRepository
import okhttp3.MultipartBody
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Menyimpan state tampilan produk dan kata pencarian pengguna. */
data class ProductUiState(
    val isLoading: Boolean = false,
    val products: List<Product> = emptyList(),
    val allProducts: List<Product> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null
)

/** ViewModel yang menghubungkan screen produk dengan repository. */
class ProductViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ProductRepository(RetrofitClient.api(application))
    private val _uiState = MutableStateFlow(ProductUiState())
    val uiState: StateFlow<ProductUiState> = _uiState

    init { loadProducts() }

    /** Memuat daftar produk dari backend. */
    fun loadProducts() {
        viewModelScope.launch {
            _uiState.value = ProductUiState(isLoading = true)
            repository.getProducts().fold(
                { _uiState.value = ProductUiState(products = it, allProducts = it) },
                { _uiState.value = ProductUiState(errorMessage = it.message) }
            )
        }
    }

    /** Mengubah kata pencarian yang digunakan untuk menyaring produk. */
    fun searchProducts(query: String) {
        val allProducts = _uiState.value.allProducts
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            products = allProducts.filter {
                query.isBlank() || it.nama_produk.contains(query, ignoreCase = true)
            }
        )
    }


}
