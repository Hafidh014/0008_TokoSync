package com.example.tokosync.ui.product

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.tokosync.R
import com.example.tokosync.data.model.Product
import com.example.tokosync.ui.components.*
import com.example.tokosync.util.formatRupiah
import com.example.tokosync.util.toImagePart
import com.example.tokosync.viewmodel.CategoryViewModel
import com.example.tokosync.viewmodel.ProductViewModel

/**
 * Layar utama daftar dan pengelolaan produk (pencarian, tambah, edit, hapus, serta unggah foto produk).
 */
@Composable
fun ProductScreen(viewModel: ProductViewModel, categoryViewModel: CategoryViewModel) {
    // Mengamati state produk (daftar produk, pencarian, loading, error) dan state daftar kategori
    val state by viewModel.uiState.collectAsState()
    val categoryState by categoryViewModel.uiState.collectAsState()

    // Context Android diperlukan untuk mengubah URI foto menjadi multipart image part saat upload
    val context = LocalContext.current

    // Menyimpan ID produk yang dipilih untuk dihapus guna menampilkan dialog konfirmasi
    var deleteProductId by remember { mutableStateOf<Int?>(null) }

    // Menyimpan produk yang sedang diedit; null menandakan mode tambah produk baru
    var selectedProduct by remember { mutableStateOf<Product?>(null) }

    // Mengontrol apakah ProductFormDialog sedang ditampilkan
    var showForm by remember { mutableStateOf(false) }

    // Tata letak utama layar produk dengan padding 16.dp dan jarak antar elemen 12.dp
    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Baris header: judul bagian di kiri dan tombol tambah produk di kanan
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            SectionHeader(stringResource(R.string.products))
            FilledTonalButton(
                onClick = { selectedProduct = null; showForm = true },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.add_product))
            }
        }

        // Kolom pencarian produk yang langsung memicu pencarian pada ViewModel saat teks berubah
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = viewModel::searchProducts,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.search_product)) },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        // Memilih tampilan area utama berdasarkan kondisi state produk
        when {
            // Menampilkan skeleton loading saat data produk sedang diambil
            state.isLoading -> LoadingSkeleton(Modifier.weight(1f))

            // Menampilkan layar error dengan aksi muat ulang jika terjadi kegagalan
            state.errorMessage != null -> ErrorState(
                state.errorMessage ?: stringResource(R.string.product_error),
                viewModel::loadProducts,
                Modifier.weight(1f)
            )

            // Menampilkan tampilan kosong jika tidak ada produk yang cocok atau tersimpan
            state.products.isEmpty() -> EmptyState(
                stringResource(R.string.product_empty),
                Modifier.weight(1f)
            )

            // Menampilkan daftar produk yang dapat di-scroll secara vertikal
            else -> LazyColumn(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(state.products) { product ->
                    ProductItem(
                        product,
                        { deleteProductId = product.id },
                        { selectedProduct = product; showForm = true })
                }
            }
        }
    }

    // Menampilkan form tambah/edit produk ketika showForm bernilai true
    if (showForm) ProductFormDialog(
        product = selectedProduct,
        categories = categoryState.categories,
        onDismiss = { showForm = false },
        onSave = { id, categoryId, name, purchasePrice, sellingPrice, stock, photoUri ->
            // Menyimpan data produk terlebih dahulu, lalu mengunggah foto setelah produk tersimpan
            viewModel.saveProduct(
                id,
                categoryId,
                name,
                purchasePrice,
                sellingPrice,
                stock
            ) { savedProduct ->
                if (photoUri != null) photoUri.toImagePart(context)
                    ?.let { viewModel.uploadPhoto(savedProduct.id, it) }
            }
            showForm = false
        })

    // Menampilkan dialog konfirmasi hapus ketika deleteProductId terisi
    deleteProductId?.let { id ->
        ConfirmDeleteDialog(
            stringResource(R.string.delete_product_title),
            stringResource(R.string.delete_product_message),
            { viewModel.deleteProduct(id); deleteProductId = null },
            { deleteProductId = null })
    }
}
