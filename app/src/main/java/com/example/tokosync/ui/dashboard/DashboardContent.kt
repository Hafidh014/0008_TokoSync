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

/**
 * Menampilkan ringkasan statistik toko dalam bentuk grid 2 kolom.
 */
@Composable
fun DashboardStatistics(data: Dashboard) {
    // Grid 2 kolom dengan padding luar 16.dp, padding bawah tambahan 16.dp, serta jarak antar kartu 12.dp
    LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.fillMaxSize().padding(16.dp), contentPadding = PaddingValues(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Kartu statistik jumlah total produk
        item { StatCard(stringResource(R.string.total_products), data.total_produk.formatNumber()) }

        // Kartu statistik jumlah total kategori
        item { StatCard(stringResource(R.string.total_categories), data.total_kategori.formatNumber()) }

        // Kartu statistik jumlah total stok barang
        item { StatCard(stringResource(R.string.total_stock), data.total_stok.formatNumber()) }

        // Kartu statistik jumlah transaksi penjualan
        item { StatCard(stringResource(R.string.total_sales), data.total_penjualan.formatNumber()) }

        // Kartu statistik jumlah transaksi pembelian/restok
        item { StatCard(stringResource(R.string.total_purchases), data.total_pembelian.formatNumber()) }

        // Kartu statistik pendapatan yang diformat ke mata uang Rupiah
        item { StatCard(stringResource(R.string.revenue), data.pendapatan.formatRupiah(), Modifier.fillMaxWidth()) }
    }
}

/**
 * Wrapper sederhana untuk menampilkan satu kartu statistik berdasarkan label dan nilai string.
 */
@Composable
fun StatisticRow(label: String, value: String) { StatCard(label, value) }