package com.example.tokosync.ui.product

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.Modifier
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.tokosync.R
import com.example.tokosync.data.model.Product

/** Menampilkan form untuk menambah atau mengubah data produk. */
@Composable
fun ProductFormDialog(
    product: Product?,
    categories: List<com.example.tokosync.data.model.Category> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (Int?, String, String, String, String, String, android.net.Uri?) -> Unit
) {
    // Menyimpan ID kategori terpilih dalam bentuk String; terisi otomatis saat mode edit produk
    var categoryId by remember(product) {
        mutableStateOf(
            product?.category_id?.toString().orEmpty()
        )
    }

    // Mengontrol apakah menu dropdown pilihan kategori sedang terbuka atau tertutup
    var categoryMenu by remember { mutableStateOf(false) }

    // State input nama produk, harga beli, harga jual, dan stok; diperbarui saat objek product berubah
    var name by remember(product) { mutableStateOf(product?.nama_produk.orEmpty()) }
    var purchasePrice by remember(product) { mutableStateOf(product?.harga_beli.orEmpty()) }
    var sellingPrice by remember(product) { mutableStateOf(product?.harga_jual.orEmpty()) }
    var stock by remember(product) { mutableStateOf(product?.stok?.toString().orEmpty()) }

    // Menyimpan URI foto produk yang dipilih dari galeri; rememberSaveable menjaga nilai saat konfigurasi berubah
    var selectedPhotoUri by rememberSaveable { mutableStateOf<android.net.Uri?>(null) }

    // Launcher Activity Result untuk membuka pemilih file/gambar dan menyimpan hasil URI ke selectedPhotoUri
    val photoPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { selectedPhotoUri = it }

}