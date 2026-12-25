package com.example.tokosync.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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

/**
 * Mengatur kerangka halaman utama setelah login: Bottom Bar, menu "Lainnya", dan NavHost.
 */
@Composable
private fun MainNavigation(onLogout: () -> Unit) {
    // Controller utama untuk berpindah rute dan mengelola back stack
    val navController = rememberNavController()

    // Mengontrol apakah DropdownMenu pada tombol "Lainnya" sedang terbuka atau tertutup
    var moreExpanded by remember { mutableStateOf(false) }

    // Mengambil entry back stack aktif agar route saat ini selalu sinkron dengan layar
    val backStack by navController.currentBackStackEntryAsState()
    val current = backStack?.destination?.route ?: Route.Dashboard

    // Helper navigasi agar tidak membuat duplikat halaman di atas stack dan memulihkan state rute
    fun go(route: String) {
        navController.navigate(route) { launchSingleTop = true; restoreState = true }
    }

    Scaffold(bottomBar = {
        NavigationBar {
            // Item 1: Beranda (Dashboard)
            NavigationBarItem(
                selected = current == Route.Dashboard,
                onClick = { go(Route.Dashboard) },
                icon = { Icon(Icons.Outlined.Home, null) },
                label = { Text("Beranda", maxLines = 1) })

            // Item 2: Manajemen Produk
            NavigationBarItem(
                selected = current == Route.Products,
                onClick = { go(Route.Products) },
                icon = { Icon(Icons.Outlined.Inventory2, null) },
                label = { Text("Produk", maxLines = 1) })

            // Item 3: Kasir / Penjualan (Sales)
            NavigationBarItem(
                selected = current == Route.Sales,
                onClick = { go(Route.Sales) },
                icon = { Icon(Icons.Outlined.PointOfSale, null) },
                label = { Text("Kasir", maxLines = 1) })

            // Item 4: Transaksi Pembelian / Stok Masuk (Purchases)
            NavigationBarItem(
                selected = current == Route.Purchases,
                onClick = { go(Route.Purchases) },
                icon = { Icon(Icons.Outlined.ReceiptLong, null) },
                label = { Text("Transaksi", maxLines = 1) })

            // Item 5: Menu tambahan ("Lainnya") yang menampung rute sekunder
            NavigationBarItem(
                // Aktif saat rute sekunder sedang dibuka atau menu sedang ditampilkan.
                selected = moreExpanded || current in setOf(
                    Route.Categories,
                    Route.Suppliers,
                    Route.Reports,
                    Route.Profile
                ),
                onClick = { moreExpanded = true },
                icon = {
                    // Anchor menu berada pada slot navigasi paling kanan, bukan di awal NavigationBar.
                    Box(
                        modifier = Modifier.size(width = 72.dp, height = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.MoreHoriz, null)
                        DropdownMenu(
                            expanded = moreExpanded,
                            onDismissRequest = { moreExpanded = false }
                        ) {
                            listOf(
                                Route.Categories to R.string.categories,
                                Route.Suppliers to R.string.suppliers,
                                Route.Reports to R.string.reports,
                                Route.Profile to R.string.profile
                            ).forEach { (route, label) ->
                                DropdownMenuItem(
                                    text = { Text(stringResource(label)) },
                                    onClick = { moreExpanded = false; go(route) }
                                )
                            }
                        }
                    }
                },
                label = { Text("Lainnya", maxLines = 1) }
            )
        }
    }) { padding ->
        // Wadah konten layar yang berpindah sesuai rute aktif; padding mencegah konten tertutup bottomBar
        NavHost(
            navController,
            startDestination = Route.Dashboard,
            modifier = Modifier.padding(padding)
        ) {
            // viewModel() otomatis membuat/mengambil instance ViewModel sesuai scope NavBackStackEntry
            composable(Route.Dashboard) { DashboardContent(viewModel()) }
            composable(Route.Products) { ProductScreen(viewModel(), viewModel()) }
            composable(Route.Categories) { CategoryContent(viewModel()) }
            composable(Route.Suppliers) { SupplierScreen(viewModel()) }
            composable(Route.Purchases) { PurchaseScreen(viewModel(), viewModel(), viewModel()) }
            composable(Route.Sales) { SaleScreen(viewModel(), viewModel()) }
            composable(Route.Reports) { ReportScreen(viewModel()) }
            composable(Route.Profile) { ProfileScreen(viewModel(), onLogout) }
        }
    }
}


// Kumpulan konstanta string rute agar penamaan rute konsisten dan bebas typo
private object Route {
    const val Dashboard = "dashboard"
    const val Products = "products"
    const val Categories = "categories"
    const val Suppliers = "suppliers"
    const val Purchases = "purchases"
    const val Sales = "sales"
    const val Reports = "reports"
    const val Profile = "profile"
}
