package com.example.tokosync.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.example.tokosync.R
import com.example.tokosync.ui.auth.AuthScreen
import com.example.tokosync.ui.category.CategoryContent
import com.example.tokosync.ui.dashboard.DashboardContent
import com.example.tokosync.ui.product.ProductScreen
import com.example.tokosync.ui.profile.ProfileScreen
import com.example.tokosync.ui.purchase.PurchaseScreen
import com.example.tokosync.ui.sale.SaleScreen
import com.example.tokosync.ui.supplier.SupplierScreen
import com.example.tokosync.ui.report.ReportScreen
import com.example.tokosync.viewmodel.*

/**
 * Gerbang utama navigasi aplikasi.
 * Mengecek status login dari AuthViewModel sebelum menampilkan halaman utama.
 */
@Composable
fun AppNavigation(authViewModel: AuthViewModel = viewModel()) {
    // Mengamati perubahan uiState sebagai State Compose agar UI bereaksi saat status login berubah
    val authState by authViewModel.uiState.collectAsState()

    // Jika belum login, tampilkan AuthScreen lalu hentikan eksekusi fungsi ini
    if (!authState.isLoggedIn) {
        AuthScreen(authViewModel); return
    }

    // Jika sudah login, masuk ke navigasi utama dan teruskan fungsi logout
    MainNavigation(onLogout = authViewModel::logout)
}

