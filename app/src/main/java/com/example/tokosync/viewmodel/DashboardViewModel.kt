package com.example.tokosync.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tokosync.data.remote.RetrofitClient
import com.example.tokosync.data.model.Dashboard
import com.example.tokosync.data.repository.DashboardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Representasi state UI untuk layar Dashboard (status loading, data dashboard, atau pesan error)
data class DashboardUiState(
    val isLoading: Boolean = false,
    val data: Dashboard? = null,
    val errorMessage: String? = null
)

// ViewModel berbasis AndroidViewModel agar memiliki akses Application context untuk inisialisasi RetrofitClient
class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    // Inisialisasi repository dengan instance API dari RetrofitClient
    private val repository = DashboardRepository(RetrofitClient.api(application))

    // State internal yang bisa diubah (MutableStateFlow) dan diekspos sebagai StateFlow read-only ke UI
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState

    // Otomatis memuat data dashboard saat ViewModel pertama kali dibuat
    init { loadDashboard() }

    // Mengambil data dashboard secara asinkron di dalam coroutine scope milik ViewModel
    fun loadDashboard() {
        viewModelScope.launch {
            // Set state menjadi loading (data dan errorMessage di-reset ke nilai default/null)
            _uiState.value = DashboardUiState(isLoading = true)

            // Panggil repository untuk mengambil data dashboard (diasumsikan mengembalikan Result<Dashboard>)
            val result = repository.getDashboard()

            // Petakan hasil sukses atau gagal ke dalam DashboardUiState baru
            _uiState.value = result.fold(
                onSuccess = { DashboardUiState(data = it) },
                onFailure = { DashboardUiState(errorMessage = it.message) }
            )
        }
    }
}