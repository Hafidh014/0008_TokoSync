package com.example.tokosync.ui.sale

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.tokosync.R
import com.example.tokosync.data.model.*
import com.example.tokosync.util.formatRupiah

// Dialog form tambah atau edit transaksi penjualan (sale) dengan keranjang item dan kalkulasi total otomatis
@Composable
fun SaleFormDialog(
    products: List<Product>,
    initial: Sale? = null,
    onDismiss: () -> Unit,
    onSave: (SaleRequest) -> Unit
) {
    // Metode pembayaran terpilih; jika mode edit (initial != null) pakai metode awal, default "tunai"
    var payment by remember { mutableStateOf(initial?.metode_pembayaran ?: "tunai") }

    // Produk yang sedang dipilih dari dropdown untuk ditambahkan ke daftar item penjualan
    var product by remember { mutableStateOf<Product?>(null) }

    // Input jumlah barang (dalam bentuk teks sebelum di-parse ke Int)
    var quantity by remember { mutableStateOf("") }

    // Status buka/tutup dropdown pilihan produk
    var productMenu by remember { mutableStateOf(false) }

    // Daftar item penjualan yang sedang disusun; diinisialisasi ulang jika `initial` berubah
    val items = remember(initial) {
        mutableStateListOf<SaleItem>().also { list ->
            initial?.details?.forEach { detail ->
                list.add(SaleItem(detail.product_id, detail.jumlah, detail.harga_jual))
            }
        }
    }

    // Total harga dihitung otomatis dari (jumlah item * harga_jual produk terkait), fallback 0.0 jika tidak ditemukan/tidak valid
    val total = items.sumOf {
        it.jumlah * (products.firstOrNull { p -> p.id == it.product_id }?.harga_jual?.toDoubleOrNull()
            ?: 0.0)
    }

    // Dialog pop-up utama form penjualan
    AlertDialog(
        onDismissRequest = onDismiss, // Tutup dialog saat klik di luar area atau tombol back
        title = { Text(stringResource(if (initial == null) R.string.add_sale else R.string.edit_sale)) }, // Judul sesuai mode tambah atau edit
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Label bagian metode pembayaran
                Text(
                    stringResource(R.string.payment_method),
                    style = MaterialTheme.typography.titleMedium
                )

                // Pilihan metode pembayaran menggunakan FilterChip (tunai, transfer, qris)
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "tunai" to R.string.payment_cash,
                        "transfer" to R.string.payment_transfer,
                        "qris" to R.string.payment_qris
                    ).forEach { (value, label) ->
                        FilterChip(
                            selected = payment == value,
                            onClick = { payment = value }, // Update metode pembayaran aktif
                            label = { Text(stringResource(label)) })
                    }
                }

                // Dropdown pemilihan produk beserta informasi stok tiap produk
                Box {
                    FilledTonalButton(
                        onClick = { productMenu = true }, // Buka menu dropdown produk
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            product?.nama_produk ?: stringResource(R.string.product_id)
                        )
                    }
                    DropdownMenu(
                        productMenu,
                        { productMenu = false } // Tutup menu saat di-dismiss
                    ) {
                        products.forEach { item ->
                            DropdownMenuItem({
                                Text(
                                    stringResource(
                                        R.string.product_stock_option,
                                        item.nama_produk,
                                        item.stok
                                    )
                                )
                            }, {
                                product = item // Pilih produk
                                productMenu = false // Tutup dropdown
                            })
                        }
                    }
                }

                // Tampilkan sisa stok produk yang sedang dipilih (jika ada produk terpilih)
                product?.let {
                    Text(
                        stringResource(R.string.stock_available_value, it.stok),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Field input jumlah (quantity) produk yang akan dijual
                OutlinedTextField(
                    quantity,
                    { quantity = it }, // Perbarui state teks quantity saat diketik
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.quantity)) },
                    singleLine = true
                )

                // Tombol tambah item ke daftar `items` setelah validasi produk, jumlah > 0, stok cukup, dan belum duplikat
                FilledTonalButton(onClick = {
                    val qty = quantity.toIntOrNull()
                    if (product != null && qty != null && qty > 0 && qty <= product!!.stok && items.none { it.product_id == product!!.id }) {
                        val sellingPrice = product!!.harga_jual.toDoubleOrNull()
                        if (sellingPrice != null && sellingPrice > 0.0) {
                            items.add(SaleItem(product!!.id, qty, sellingPrice)) // Tambahkan item dengan harga jual produk
                            product = null // Reset produk terpilih
                            quantity = "" // Reset input jumlah
                        }
                    }
                }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.add_item))
                }

                // Daftar item yang sudah masuk ke transaksi beserta tombol hapus per item
                if (items.isNotEmpty()) {
                    Text(
                        stringResource(R.string.transactions),
                        style = MaterialTheme.typography.titleMedium
                    )
                    items.forEach { item ->
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                stringResource(
                                    R.string.sale_item_summary,
                                    products.firstOrNull { it.id == item.product_id }?.nama_produk.orEmpty(),
                                    item.jumlah
                                )
                            )
                            TextButton(onClick = { items.remove(item) }) {
                                Text(stringResource(R.string.delete)) // Hapus item dari daftar
                            }
                        }
                    }
                }

                // Garis pemisah dan baris total keseluruhan transaksi dalam format Rupiah
                HorizontalDivider()
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.total_value, ""))
                    Text(
                        total.formatRupiah(),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        // Tombol simpan: panggil `onSave(SaleRequest)` jika metode pembayaran valid dan minimal ada 1 item
        confirmButton = {
            Button(onClick = {
                if (payment in listOf(
                        "tunai",
                        "transfer",
                        "qris"
                    ) && items.isNotEmpty()
                ) onSave(SaleRequest(payment, items.toList()))
            }) { Text(stringResource(R.string.save)) }
        },
        // Tombol batal untuk menutup dialog tanpa menyimpan perubahan
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}
