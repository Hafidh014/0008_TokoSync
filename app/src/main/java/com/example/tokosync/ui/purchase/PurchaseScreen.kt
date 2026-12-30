package com.example.tokosync.ui.purchase

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.tokosync.R
import com.example.tokosync.data.model.Purchase
import com.example.tokosync.ui.components.*
import com.example.tokosync.viewmodel.*

// Layar utama daftar transaksi pembelian (purchase) beserta pencarian, tambah/edit, detail, dan hapus
@Composable
fun PurchaseScreen(
    viewModel: PurchaseViewModel,
    productViewModel: ProductViewModel,
    supplierViewModel: SupplierViewModel
) {
    // Mengamati state reaktif dari 3 ViewModel: pembelian, daftar produk, dan daftar supplier
    val state by viewModel.uiState.collectAsState()
    val products by productViewModel.uiState.collectAsState()
    val suppliers by supplierViewModel.uiState.collectAsState()

    // State lokal UI untuk mengontrol dialog dan item yang sedang dipilih/diedit/dihapus
    var deleteId by remember { mutableStateOf<Int?>(null) } // ID pembelian yang akan dikonfirmasi hapus
    var showForm by remember { mutableStateOf(false) } // Mengatur tampil/tidaknya form tambah/edit pembelian
    var isAdding by remember { mutableStateOf(false) } // True jika mode tambah baru, false jika mode edit
    var selectedPurchase by remember { mutableStateOf<Purchase?>(null) } // Data pembelian untuk dialog detail
    var editingPurchase by remember { mutableStateOf<Purchase?>(null) } // Data pembelian untuk mode edit

    // Layout utama layar pembelian
    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Baris header: judul section di kiri dan tombol tambah pembelian di kanan
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            SectionHeader(stringResource(R.string.purchases))
            FilledTonalButton(
                onClick = {
                    isAdding = true // Set ke mode tambah
                    editingPurchase = null // Pastikan tidak membawa data edit sebelumnya
                    showForm = true // Buka dialog form
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.Add, null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.add_purchase))
            }
        }

        // Kolom pencarian transaksi pembelian yang terhubung ke viewModel::searchPurchases
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = viewModel::searchPurchases,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.search_purchase)) },
            leadingIcon = { Icon(Icons.Outlined.Search, null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color(0xFFE0E0E0),
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )

        // Percabangan konten daftar sesuai status loading, error, kosong, atau ada data
        when {
            // Sedang memuat data: tampilkan skeleton dan ambil sisa ruang vertikal (weight(1f))
            state.isLoading -> LoadingSkeleton(Modifier.weight(1f))

            // Terjadi error: tampilkan pesan error + tombol retry (viewModel::loadPurchases)
            state.errorMessage != null -> ErrorState(
                state.errorMessage ?: stringResource(R.string.purchase_error),
                viewModel::loadPurchases,
                Modifier.weight(1f)
            )

            // Data kosong setelah dimuat/difilter: tampilkan tampilan kosong (empty state)
            state.purchases.isEmpty() -> Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(52.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
                    )
                    Text(
                        text = stringResource(R.string.purchase_empty),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.purchase_empty_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Data tersedia: tampilkan daftar scrollable menggunakan LazyColumn
            else -> LazyColumn(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.purchases) { purchase ->
                    PurchaseItem(
                        purchase = purchase,
                        onDelete = { deleteId = purchase.id }, // Buka dialog konfirmasi hapus untuk ID ini
                        onDetail = {
                            // Ambil detail lengkap pembelian lalu buka dialog detail
                            viewModel.loadPurchase(purchase.id) { selectedPurchase = it }
                        },
                        onEdit = {
                            // Ambil data pembelian untuk diedit lalu buka form dialog
                            viewModel.loadPurchase(purchase.id) {
                                editingPurchase = it
                                showForm = true
                            }
                        }
                    )
                }
            }
        }
    }

    // Dialog form tambah/edit transaksi pembelian
    if (showForm && (isAdding || editingPurchase != null)) {
        PurchaseFormDialog(
            suppliers = suppliers.suppliers,
            products = products.products,
            initial = editingPurchase,
            onDismiss = {
                // Reset state form saat dialog ditutup/dibatalkan
                showForm = false
                isAdding = false
                editingPurchase = null
            },
            onSave = { request ->
                // Simpan pembelian baru (id = null) atau update pembelian yang sedang diedit
                viewModel.savePurchase(if (isAdding) null else editingPurchase?.id, request)
                showForm = false
                isAdding = false
                editingPurchase = null
            }
        )
    }

    // Dialog detail transaksi pembelian ketika `selectedPurchase` tidak null
    selectedPurchase?.let { purchase ->
        AlertDialog(
            onDismissRequest = { selectedPurchase = null },
            title = { Text(purchase.no_transaksi.orEmpty()) }, // Nomor transaksi sebagai judul dialog
            text = {
                Column {
                    // Tampilkan daftar item produk dan jumlahnya
                    purchase.details.forEach { detail ->
                        Text(
                            stringResource(
                                R.string.transaction_item,
                                detail.nama_produk.orEmpty(),
                                detail.jumlah
                            )
                        )
                    }
                    // Tampilkan total transaksi di bagian bawah detail
                    Text(stringResource(R.string.transaction_total, purchase.total.orEmpty()))
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedPurchase = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    // Dialog konfirmasi penghapusan ketika `deleteId` tidak null
    deleteId?.let { id ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.delete_purchase_title),
            message = stringResource(R.string.delete_purchase_message),
            onConfirm = {
                viewModel.deletePurchase(id) // Jalankan aksi hapus di ViewModel
                deleteId = null // Tutup dialog
            },
            onDismiss = { deleteId = null } // Batal hapus dan tutup dialog
        )
    }
}

// Komponen kartu item untuk menampilkan satu baris ringkasan transaksi pembelian
@Composable
private fun PurchaseItem(
    purchase: Purchase,
    onDelete: () -> Unit,
    onDetail: () -> Unit,
    onEdit: () -> Unit
) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Baris atas: nomor transaksi di kiri dan nama supplier di kanan
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(purchase.no_transaksi.orEmpty(), style = MaterialTheme.typography.titleMedium)
                Text(purchase.nama_supplier.orEmpty(), color = MaterialTheme.colorScheme.primary)
            }

            // Nominal total transaksi yang ditonjolkan dengan ukuran teks lebih besar
            Text(
                purchase.total.orEmpty(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            // Baris aksi di kanan bawah: Edit, Detail, dan Hapus
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onEdit) {
                    Text(stringResource(R.string.edit))
                }
                TextButton(onClick = onDetail) {
                    Text(stringResource(R.string.detail))
                }
                TextButton(onClick = onDelete) {
                    Text(
                        stringResource(R.string.delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}