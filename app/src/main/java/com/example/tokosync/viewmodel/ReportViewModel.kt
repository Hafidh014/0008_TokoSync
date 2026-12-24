package com.example.tokosync.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tokosync.data.model.*
import com.example.tokosync.data.remote.RetrofitClient
import com.example.tokosync.data.repository.ReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Menyimpan data riwayat dan laporan toko. */
data class ReportUiState(
    val isLoading: Boolean = false,
    val history: List<HistoryItem> = emptyList(),
    val sales: SalesReport? = null,
    val purchases: PurchasesReport? = null,
    val profit: ProfitReport? = null,
    val errorMessage: String? = null
)

/** Menghubungkan screen riwayat dan laporan dengan repository. */
class ReportViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ReportRepository(RetrofitClient.api(application))
    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState

    init {
        load()
    }

    /** Memuat seluruh data laporan dan riwayat. */
    fun load(startDate: String? = null, endDate: String? = null) {
        viewModelScope.launch {
            _uiState.value = ReportUiState(isLoading = true)
            val h = repository.history("all", startDate, endDate)
            val s = repository.sales(startDate, endDate)
            val p = repository.purchases(startDate, endDate)
            val pr = repository.profit(startDate, endDate)
            _uiState.value = ReportUiState(
                history = h.getOrDefault(emptyList()), sales = s.getOrNull(),
                purchases = p.getOrNull(), profit = pr.getOrNull(),
                errorMessage = listOf(h, s, p, pr).firstOrNull { it.isFailure }
                    ?.exceptionOrNull()?.message
            )
        }
    }
}
