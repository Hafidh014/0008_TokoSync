package com.example.tokosync.ui.supplier

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.tokosync.R
import com.example.tokosync.data.model.Supplier
import com.example.tokosync.ui.components.*
import com.example.tokosync.viewmodel.SupplierViewModel

// Layar utama daftar supplier (pemasok) dengan fitur pencarian, tambah, edit, dan hapus
@Composable
fun SupplierScreen(viewModel: SupplierViewModel) {
    // Mengambil state UI terbaru secara reaktif dari SupplierViewModel
    val state by viewModel.uiState.collectAsState()

    // State lokal untuk data supplier yang sedang diedit (null saat mode tambah), status dialog form, dan ID yang akan dihapus
    var selectedSupplier by remember { mutableStateOf<Supplier?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var deleteId by remember { mutableStateOf<Int?>(null) }

    // Layout utama layar supplier dengan padding 16dp dan jarak vertikal 12dp antar elemen
    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Baris header: judul bagian supplier dan tombol untuk membuka form tambah supplier baru
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            SectionHeader(stringResource(R.string.suppliers))
            FilledTonalButton(
                onClick = {
                    selectedSupplier = null // Kosongkan pilihan agar form berada di mode tambah baru
                    showForm = true // Tampilkan SupplierFormDialog
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.add_supplier))
            }
        }

        // Kolom input pencarian supplier yang terhubung langsung ke viewModel::searchSuppliers
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = viewModel::searchSuppliers,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.search_supplier)) },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        // Percabangan tampilan daftar berdasarkan status loading, error, data kosong, atau ada data
        when {
            // Menampilkan skeleton loading saat data supplier sedang dimuat
            state.isLoading -> LoadingSkeleton(Modifier.weight(1f))

            // Menampilkan pesan error beserta tombol retry jika gagal memuat data
            state.errorMessage != null -> ErrorState(
                state.errorMessage ?: stringResource(R.string.supplier_error),
                viewModel::loadSuppliers,
                Modifier.weight(1f)
            )

            // Menampilkan tampilan kosong apabila daftar supplier kosong
            state.suppliers.isEmpty() -> EmptyState(
                stringResource(R.string.supplier_empty),
                Modifier.weight(1f)
            )

            // Menampilkan daftar supplier menggunakan LazyColumn
            else -> LazyColumn(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.suppliers) { supplier ->
                    // Kartu informasi satu supplier
                    Card(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            // Nama supplier utama
                            Text(supplier.nama_supplier, style = MaterialTheme.typography.titleMedium)

                            // Alamat ditampilkan hanya jika tidak null
                            supplier.alamat?.let {
                                Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            // Nomor telepon ditampilkan hanya jika tidak null
                            supplier.no_telepon?.let {
                                Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            // Baris tombol aksi Edit dan Hapus di sisi kanan bawah kartu
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = {
                                    selectedSupplier = supplier // Isi data supplier yang akan diedit
                                    showForm = true // Buka dialog form
                                }) {
                                    Text(stringResource(R.string.edit_supplier))
                                }
                                TextButton(onClick = {
                                    deleteId = supplier.id // Simpan ID supplier untuk konfirmasi hapus
                                }) {
                                    Text(
                                        stringResource(R.string.delete),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog form tambah atau edit supplier saat `showForm` bernilai true
    if (showForm) {
        SupplierFormDialog(
            supplier = selectedSupplier,
            onDismiss = { showForm = false }, // Tutup dialog tanpa menyimpan
            onSave = { id, name, address, phone ->
                viewModel.saveSupplier(id, name, address, phone) // Simpan data baru atau perbarui data lama
                showForm = false // Tutup dialog setelah aksi simpan dipanggil
            }
        )
    }

    // Dialog konfirmasi penghapusan supplier saat `deleteId` tidak null
    deleteId?.let { id ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.delete_supplier_title),
            message = stringResource(R.string.delete_supplier_message),
            onConfirm = {
                viewModel.deleteSupplier(id) // Hapus supplier berdasarkan ID
                deleteId = null // Tutup dialog konfirmasi
            },
            onDismiss = { deleteId = null } // Batal hapus dan tutup dialog
        )
    }
}

// Dialog form input data supplier (nama, alamat opsional, dan nomor telepon opsional)
@Composable
private fun SupplierFormDialog(
    supplier: Supplier?,
    onDismiss: () -> Unit,
    onSave: (Int?, String, String?, String?) -> Unit
) {
    // State field input; diinisialisasi ulang jika `supplier` berubah (mode tambah vs edit)
    var name by remember(supplier) { mutableStateOf(supplier?.nama_supplier.orEmpty()) }
    var address by remember(supplier) { mutableStateOf(supplier?.alamat.orEmpty()) }
    var phone by remember(supplier) { mutableStateOf(supplier?.no_telepon.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss, // Tutup dialog saat klik di luar area atau tombol back
        title = {
            // Judul berubah sesuai mode tambah (supplier == null) atau edit
            Text(stringResource(if (supplier == null) R.string.add_supplier else R.string.edit_supplier))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Input nama supplier
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.supplier_name)) }
                )

                // Input alamat supplier
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.address)) }
                )

                // Input nomor telepon supplier
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.phone)) }
                )
            }
        },
        confirmButton = {
            // Mengirim id (jika edit), nama, serta alamat/telepon yang diubah menjadi null jika kosong/spasi saja
            Button(onClick = {
                onSave(
                    supplier?.id,
                    name,
                    address.ifBlank { null },
                    phone.ifBlank { null }
                )
            }) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}