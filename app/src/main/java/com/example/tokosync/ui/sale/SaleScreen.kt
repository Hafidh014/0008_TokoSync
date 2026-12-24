package com.example.tokosync.ui.sale

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.tokosync.R
import com.example.tokosync.data.model.Sale
import com.example.tokosync.ui.components.*
import com.example.tokosync.viewmodel.ProductViewModel
import com.example.tokosync.viewmodel.SaleViewModel

// Layar utama daftar transaksi penjualan (sale) beserta pencarian, tambah/edit, detail, dan hapus
@Composable
fun SaleScreen(viewModel: SaleViewModel, productViewModel: ProductViewModel) {
    // Mengamati state reaktif dari SaleViewModel (daftar penjualan, query pencarian, loading, error)
    val state by viewModel.uiState.collectAsState()

    // Mengamati state reaktif dari ProductViewModel (daftar produk untuk form tambah/edit penjualan)
    val productState by productViewModel.uiState.collectAsState()

    // State lokal UI untuk mengontrol dialog dan item yang sedang dipilih/diedit/dihapus
    var deleteId by remember { mutableStateOf<Int?>(null) } // ID penjualan yang akan dikonfirmasi hapus
    var showForm by remember { mutableStateOf(false) } // Mengatur tampil/tidaknya form tambah/edit penjualan
    var isAdding by remember { mutableStateOf(false) } // True jika mode tambah baru, false jika mode edit
    var selectedSale by remember { mutableStateOf<Sale?>(null) } // Data penjualan untuk dialog detail
    var editingSale by remember { mutableStateOf<Sale?>(null) } // Data penjualan untuk mode edit

    // Layout utama layar penjualan
    Column(
        Modifier
            .fillMaxSize() // Mengisi seluruh area layar yang tersedia
            .padding(16.dp), // Jarak tepi layar 16dp
        verticalArrangement = Arrangement.spacedBy(12.dp) // Jarak vertikal antar elemen utama 12dp
    ) {
        // Baris header: judul bagian penjualan di kiri dan tombol tambah penjualan di kanan
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            SectionHeader(stringResource(R.string.sales))
            FilledTonalButton(
                onClick = {
                    isAdding = true // Masuk ke mode tambah data baru
                    editingSale = null // Kosongkan data edit sebelumnya
                    showForm = true // Tampilkan SaleFormDialog
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.add_sale))
            }
        }

        // Kolom input pencarian transaksi penjualan yang terhubung ke viewModel::searchSales
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = viewModel::searchSales,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.search_sale)) },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        // Percabangan tampilan daftar sesuai status loading, error, kosong, atau ada data
        when {
            // Sedang memuat data: tampilkan skeleton loading dan ambil sisa tinggi layar (weight(1f))
            state.isLoading -> LoadingSkeleton(Modifier.weight(1f))

            // Terjadi error: tampilkan pesan error + tombol coba ulang (viewModel::loadSales)
            state.errorMessage != null -> ErrorState(
                state.errorMessage ?: stringResource(R.string.sale_error),
                viewModel::loadSales,
                Modifier.weight(1f)
            )

            // Daftar penjualan kosong setelah dimuat atau difilter
            state.sales.isEmpty() -> EmptyState(
                stringResource(R.string.sale_empty),
                Modifier.weight(1f)
            )

            // Daftar penjualan tersedia: render item secara efisien menggunakan LazyColumn
            else -> LazyColumn(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.sales) { sale ->
                    SaleItem(
                        sale = sale,
                        onDelete = { deleteId = sale.id }, // Set ID untuk memunculkan dialog konfirmasi hapus
                        onDetail = {
                            // Ambil detail lengkap penjualan lalu buka dialog detail
                            viewModel.loadSale(sale.id) { selectedSale = it }
                        },
                        onEdit = {
                            // Ambil data penjualan untuk diedit lalu buka form dialog
                            viewModel.loadSale(sale.id) {
                                editingSale = it
                                showForm = true
                            }
                        }
                    )
                }
            }
        }
    }

    // Dialog form tambah atau edit transaksi penjualan
    if (showForm && (isAdding || editingSale != null)) {
        SaleFormDialog(
            products = productState.products,
            initial = editingSale,
            onDismiss = {
                // Reset seluruh state form saat dialog ditutup/dibatalkan
                showForm = false
                isAdding = false
                editingSale = null
            },
            onSave = { request ->
                // Simpan penjualan baru (id = null) atau perbarui transaksi yang sedang diedit
                viewModel.saveSale(if (isAdding) null else editingSale?.id, request)
                showForm = false
                isAdding = false
                editingSale = null
            }
        )
    }

    // Dialog detail transaksi penjualan ketika `selectedSale` tidak null
    selectedSale?.let { sale ->
        AlertDialog(
            onDismissRequest = { selectedSale = null }, // Tutup dialog detail
            title = { Text(sale.no_transaksi.orEmpty()) }, // Nomor transaksi sebagai judul
            text = {
                Column {
                    // Tampilkan tiap rincian item produk dan jumlahnya
                    sale.details.forEach { detail ->
                        Text(
                            stringResource(
                                R.string.transaction_item,
                                detail.nama_produk.orEmpty(),
                                detail.jumlah
                            )
                        )
                    }
                    // Tampilkan total akhir transaksi
                    Text(stringResource(R.string.transaction_total, sale.total.orEmpty()))
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedSale = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    // Dialog konfirmasi penghapusan transaksi ketika `deleteId` tidak null
    deleteId?.let { id ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.delete_sale_title),
            message = stringResource(R.string.delete_sale_message),
            onConfirm = {
                viewModel.deleteSale(id) // Jalankan aksi hapus transaksi di ViewModel
                deleteId = null // Tutup dialog konfirmasi
            },
            onDismiss = { deleteId = null } // Batal hapus dan tutup dialog
        )
    }
}

// Komponen kartu item untuk menampilkan ringkasan satu transaksi penjualan
@Composable
private fun SaleItem(sale: Sale, onDelete: () -> Unit, onDetail: () -> Unit, onEdit: () -> Unit) {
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
            // Baris atas: nomor transaksi di kiri dan metode pembayaran di kanan
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    sale.no_transaksi.orEmpty(),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    sale.metode_pembayaran.orEmpty(),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Nominal total transaksi yang ditonjolkan dengan tipografi lebih besar
            Text(
                sale.total.orEmpty(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            // Baris tombol aksi di kanan bawah: Edit, Detail, dan Hapus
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