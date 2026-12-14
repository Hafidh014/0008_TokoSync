package com.example.tokosync.ui.category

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
import com.example.tokosync.data.model.Category
import com.example.tokosync.ui.components.*
import com.example.tokosync.viewmodel.CategoryViewModel

/**
 * Layar utama manajemen kategori yang menampilkan daftar kategori serta dialog tambah/edit/hapus.
 */
@Composable
fun CategoryContent(viewModel: CategoryViewModel) {
    // Mengamati state daftar kategori, status loading, dan pesan error dari CategoryViewModel
    val state by viewModel.uiState.collectAsState()

    // Mengontrol visibilitas dialog form tambah/edit kategori
    var showForm by remember { mutableStateOf(false) }

    // Menyimpan ID kategori yang sedang diedit; null berarti mode tambah kategori baru
    var editingId by remember { mutableStateOf<Int?>(null) }

    // Menyimpan ID kategori yang akan dihapus untuk memicu dialog konfirmasi hapus
    var deleteId by remember { mutableStateOf<Int?>(null) }

    // Tata letak utama layar kategori dengan padding luar 16.dp dan jarak antar bagian 12.dp
    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Baris header: judul bagian di kiri dan tombol tambah kategori di kanan
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SectionHeader(stringResource(R.string.categories)); FilledTonalButton(onClick = {
            editingId = null; showForm = true
        }, shape = RoundedCornerShape(12.dp)) {
            Icon(
                Icons.Outlined.Add,
                null
            ); Spacer(Modifier.width(6.dp)); Text(stringResource(R.string.add_category))
        }
        }

        // Menentukan tampilan konten berdasarkan kondisi state saat ini
        when {
            // Menampilkan skeleton loading saat data kategori sedang dimuat
            state.isLoading -> LoadingSkeleton(Modifier.weight(1f))

            // Menampilkan layar error beserta tombol retry (viewModel::loadCategories) jika ada pesan error
            state.errorMessage != null -> ErrorState(
                state.errorMessage ?: stringResource(R.string.category_error),
                viewModel::loadCategories,
                Modifier.weight(1f)
            )

            // Menampilkan tampilan kosong jika daftar kategori tidak memiliki data
            state.categories.isEmpty() -> EmptyState(
                stringResource(R.string.category_empty),
                Modifier.weight(1f)
            )

            // Menampilkan daftar kategori yang dapat di-scroll secara vertikal menggunakan LazyColumn
            else -> LazyColumn(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.categories) { category ->
                    // Kartu item untuk satu data kategori
                    Card(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            // Nama kategori utama
                            Text(
                                category.nama_kategori,
                                style = MaterialTheme.typography.titleMedium
                            );

                            // Deskripsi kategori hanya ditampilkan jika tidak null
                            category.deskripsi?.let {
                                Text(
                                    it,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            };

                            // Baris aksi Edit dan Hapus di pojok kanan bawah kartu
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(
                                    onClick = { editingId = category.id; showForm = true }) {
                                    Text(
                                        stringResource(R.string.edit_category)
                                    )
                                }; TextButton(onClick = {
                                deleteId = category.id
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

    // Menampilkan dialog form tambah atau ubah kategori ketika showForm bernilai true
    if (showForm) CategoryFormDialog(
        editingId,
        state.categories,
        { showForm = false },
        { id, name, description ->
            viewModel.saveCategory(id, name, description); showForm = false
        })

    // Menampilkan dialog konfirmasi penghapusan ketika deleteId memiliki nilai ID kategori
    deleteId?.let { id ->
        ConfirmDeleteDialog(
            stringResource(R.string.delete_category_title),
            stringResource(R.string.delete_category_message),
            { viewModel.deleteCategory(id); deleteId = null },
            { deleteId = null })
    }
}

/**
 * Dialog form untuk membuat kategori baru (categoryId == null) atau mengubah kategori yang sudah ada.
 */
@Composable
fun CategoryFormDialog(
    categoryId: Int?,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (Int?, String, String?) -> Unit
) {
    // Mencari data kategori target berdasarkan categoryId saat mode edit
    val current = categories.firstOrNull { it.id == categoryId }

    // Menginisialisasi input nama dan deskripsi; remember(current) memperbarui nilai jika objek current berubah
    var name by remember(current) { mutableStateOf(current?.nama_kategori.orEmpty()) }
    var description by remember(current) { mutableStateOf(current?.deskripsi.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        // Judul dialog menyesuaikan mode tambah atau edit kategori
        title = { Text(stringResource(if (categoryId == null) R.string.add_category else R.string.edit_category)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Input nama kategori
                OutlinedTextField(
                    name,
                    { name = it },
                    Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.category_name)) });

                // Input deskripsi kategori (opsional)
                OutlinedTextField(
                    description,
                    { description = it },
                    Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.category_description)) })
            }
        },
        confirmButton = {
            // Mengirim id, nama, dan deskripsi (diubah menjadi null jika kosong/spasi saja) ke callback onSave
            Button(onClick = {
                onSave(
                    categoryId,
                    name,
                    description.ifBlank { null })
            }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } })
}