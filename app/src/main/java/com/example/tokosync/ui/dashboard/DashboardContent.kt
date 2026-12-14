package com.example.tokosync.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tokosync.R
import com.example.tokosync.data.model.Dashboard
import com.example.tokosync.ui.components.*
import com.example.tokosync.util.formatNumber
import com.example.tokosync.util.formatRupiah
import com.example.tokosync.viewmodel.DashboardViewModel
import androidx.compose.ui.res.stringResource

/**
 * Layar utama dashboard yang mengatur tampilan berdasarkan status pemuatan data dari DashboardViewModel.
 */
@Composable
fun DashboardContent(viewModel: DashboardViewModel) {
    // Mengamati state UI dashboard (status loading, data statistik, dan pesan error)
    val state by viewModel.uiState.collectAsState()

    // Memilih tampilan sesuai kondisi state saat ini
    when {
        // Menampilkan skeleton placeholder saat data dashboard masih dimuat
        state.isLoading -> LoadingSkeleton()

        // Menampilkan grid statistik jika objek data dashboard tersedia
        state.data != null -> DashboardStatistics(state.data!!)

        // Menampilkan layar error beserta tombol muat ulang jika data null / terjadi kegagalan
        else -> ErrorState(state.errorMessage ?: stringResource(R.string.dashboard_error), viewModel::loadDashboard)
    }
}
