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

