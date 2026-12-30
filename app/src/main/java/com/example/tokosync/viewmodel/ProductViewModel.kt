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
    val isRefreshing: Boolean = false,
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

    /** Memuat ulang daftar produk tanpa mengosongkan daftar yang sedang ditampilkan. */
    fun refreshProducts() {
        if (_uiState.value.isRefreshing) return
        _uiState.value = _uiState.value.copy(isRefreshing = true, errorMessage = null)
        viewModelScope.launch {
            repository.getProducts().fold(
                { refreshedProducts ->
                    val currentState = _uiState.value
                    _uiState.value = currentState.copy(
                        isRefreshing = false,
                        products = refreshedProducts.filter {
                            currentState.searchQuery.isBlank() ||
                                it.nama_produk.contains(currentState.searchQuery, ignoreCase = true)
                        },
                        allProducts = refreshedProducts,
                        errorMessage = null
                    )
                },
                { error ->
                    _uiState.value = _uiState.value.copy(
                        isRefreshing = false,
                        errorMessage = error.message
                    )
                }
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

    /** Membuat produk baru atau memperbarui produk yang sudah ada. */
    fun saveProduct(
        id: Int?,
        categoryId: String,
        name: String,
        purchasePrice: String,
        sellingPrice: String,
        stock: String,
        onSuccess: (Product) -> Unit = {}
    ) {
        val parsedCategoryId = categoryId.toIntOrNull()
        val parsedPurchasePrice = purchasePrice.toDoubleOrNull()
        val parsedSellingPrice = sellingPrice.toDoubleOrNull()
        val parsedStock = stock.toIntOrNull()
        val error = when {
            parsedCategoryId == null -> R.string.category_required
            name.isBlank() -> R.string.product_name_required
            parsedPurchasePrice == null || parsedPurchasePrice < 0 -> R.string.purchase_price_invalid
            parsedSellingPrice == null || parsedSellingPrice < 0 -> R.string.selling_price_invalid
            parsedStock == null || parsedStock < 0 -> R.string.stock_invalid
            else -> null
        }
        if (error != null) {
            _uiState.value = _uiState.value.copy(
                errorMessage = getApplication<Application>().getString(error)
            )
            return
        }
        viewModelScope.launch {
            val request = ProductRequest(
                parsedCategoryId ?: return@launch,
                name,
                parsedPurchasePrice ?: return@launch,
                parsedSellingPrice ?: return@launch,
                parsedStock ?: return@launch
            )
            val result = if (id == null) repository.createProduct(request)
            else repository.updateProduct(id, request)
            result.onSuccess { product -> onSuccess(product); loadProducts() }
                .onFailure { _uiState.value = _uiState.value.copy(errorMessage = it.message) }
        }
    }

    /** Mengunggah foto produk lalu memperbarui daftar produk. */
    fun uploadPhoto(id: Int, photo: MultipartBody.Part) {
        viewModelScope.launch {
            repository.uploadProductPhoto(id, photo)
                .onSuccess { loadProducts() }
                .onFailure { _uiState.value = _uiState.value.copy(errorMessage = it.message) }
        }
    }

    /** Menghapus produk dan memuat ulang data setelah berhasil. */
    fun deleteProduct(id: Int) {
        viewModelScope.launch {
            repository.deleteProduct(id)
                .onSuccess { loadProducts() }
                .onFailure { _uiState.value = _uiState.value.copy(errorMessage = it.message) }
        }
    }
}
