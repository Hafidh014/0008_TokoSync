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
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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

        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refreshProducts,
            modifier = Modifier.weight(1f)
        ) {
            LazyColumn(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                when {
                    state.isLoading && state.products.isEmpty() -> item {
                        LoadingSkeleton(Modifier.fillParentMaxSize())
                    }

                    state.errorMessage != null -> item {
                        ErrorState(
                            state.errorMessage ?: stringResource(R.string.product_error),
                            viewModel::loadProducts,
                            Modifier.fillParentMaxSize()
                        )
                    }

                    state.products.isEmpty() -> item {
                        EmptyState(
                            stringResource(R.string.product_empty),
                            Modifier.fillParentMaxSize()
                        )
                    }

                    else -> items(state.products) { product ->
                        ProductItem(
                            product,
                            { deleteProductId = product.id },
                            { selectedProduct = product; showForm = true })
                    }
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

/**
 * Komponen kartu untuk menampilkan informasi ringkas satu produk beserta tombol edit dan hapus.
 */
@Composable
private fun ProductItem(product: Product, onDelete: () -> Unit, onEdit: () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Memuat foto produk dari URL penuh atau menggabungkannya dengan base URL server lokal jika berupa path relatif
            if (!product.foto.isNullOrBlank()) AsyncImage(
                model = if (product.foto.startsWith("http")) product.foto else "http://10.69.5.156:3000${product.foto}",
                contentDescription = stringResource(R.string.product_photo_description),
                modifier = Modifier.size(88.dp),
                contentScale = ContentScale.Crop
            )
            // Placeholder kotak saat produk belum memiliki foto
            else Surface(
                Modifier.size(88.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp)
            ) { Box(contentAlignment = androidx.compose.ui.Alignment.Center) { Text(stringResource(R.string.no_photo)) } }

            // Kolom detail informasi produk di bagian tengah kartu
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                // Nama produk
                Text(product.nama_produk, style = MaterialTheme.typography.titleMedium)

                // Informasi jumlah stok produk
                Text(
                    stringResource(R.string.stock_label, product.stok),
                    style = MaterialTheme.typography.bodyMedium
                )

                // Badge status ketersediaan stok (kosong, menipis, atau tersedia)
                AssistChip(
                    onClick = {},
                    enabled = false,
                    label = { Text(stockStatus(product.stok)) })

                // Mengonversi harga_jual ke Double dan memformatnya sebagai Rupiah jika valid
                product.harga_jual.toDoubleOrNull()?.let {
                    Text(
                        it.formatRupiah(),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Kolom tombol aksi edit dan hapus di sisi kanan kartu
            Column {
                IconButton(onClick = onEdit) {
                    Icon(
                        Icons.Outlined.Edit,
                        stringResource(R.string.edit_product)
                    )
                }; IconButton(onClick = onDelete) {
                Icon(
                    Icons.Outlined.Delete,
                    stringResource(R.string.delete),
                    tint = MaterialTheme.colorScheme.error
                )
            }
            }
        }
    }
}

/**
 * Menentukan label status stok berdasarkan ambang batas jumlah stok produk.
 */
@Composable
private fun stockStatus(stock: Int): String = when {
    stock <= 0 -> stringResource(R.string.stock_empty); stock <= 5 -> stringResource(R.string.stock_low); else -> stringResource(
        R.string.stock_available
    )
}