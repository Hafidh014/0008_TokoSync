package com.example.tokosync.ui.purchase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.tokosync.R
import com.example.tokosync.data.model.*

/** Menampilkan form pembelian dengan keranjang multi-item dan total otomatis. */
@Composable
fun PurchaseFormDialog(
    suppliers: List<Supplier>,
    products: List<Product>,
    initial: Purchase? = null,
    onDismiss: () -> Unit,
    onSave: (PurchaseRequest) -> Unit
) {
    // State supplier terpilih; jika mode edit (initial != null), cari supplier yang cocok dengan initial.supplier_id
    var supplier by remember { mutableStateOf<Supplier?>(suppliers.firstOrNull { it.id == initial?.supplier_id }) }

    // State produk yang sedang dipilih untuk ditambahkan ke keranjang item
    var product by remember { mutableStateOf<Product?>(null) }

    // State input jumlah (quantity) dan harga beli (price) dalam bentuk teks
    var quantity by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }

    // State kontrol buka/tutup dropdown menu supplier dan produk
    var supplierMenu by remember { mutableStateOf(false) }
    var productMenu by remember { mutableStateOf(false) }

    // Daftar item pembelian reaktif (keranjang); diinisialisasi ulang jika `initial` berubah
    val items = remember(initial) {
        mutableStateListOf<PurchaseItem>().also { list ->
            initial?.details?.forEach { detail ->
                list.add(PurchaseItem(detail.product_id, detail.jumlah, detail.harga_beli))
            }
        }
    }

    // Total harga dihitung otomatis setiap kali isi `items` berubah (jumlah * harga_beli)
    val total = items.sumOf { it.jumlah * it.harga_beli }

    // Dialog pop-up utama untuk input/edit transaksi pembelian
    AlertDialog(
        onDismissRequest = onDismiss, // Ditutup jika user klik di luar dialog atau tombol back
        title = { Text(stringResource(R.string.add_purchase)) }, // Judul dialog dari string resource
        text = {
            // Susunan vertikal elemen form dengan jarak antar komponen sesuai dimensionResource
            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))) {

                // Dropdown pemilihan supplier
                Box {
                    // Tombol pemicu menampilkan nama supplier terpilih atau placeholder
                    Button(onClick = { supplierMenu = true }) {
                        Text(
                            supplier?.nama_supplier ?: stringResource(R.string.supplier_id)
                        )
                    }

                    // Menu pilihan daftar supplier
                    DropdownMenu(
                        expanded = supplierMenu,
                        onDismissRequest = { supplierMenu = false }
                    ) {
                        suppliers.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item.nama_supplier) },
                                onClick = {
                                    supplier = item // Simpan supplier terpilih
                                    supplierMenu = false // Tutup dropdown
                                }
                            )
                        }
                    }
                }

                // Dropdown pemilihan produk
                Box {
                    // Tombol pemicu menampilkan nama produk terpilih atau placeholder
                    Button(onClick = { productMenu = true }) {
                        Text(
                            product?.nama_produk ?: stringResource(R.string.product_id)
                        )
                    }

                    // Menu pilihan daftar produk
                    DropdownMenu(
                        expanded = productMenu,
                        onDismissRequest = { productMenu = false }
                    ) {
                        products.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item.nama_produk) },
                                onClick = {
                                    product = item // Simpan produk terpilih
                                    price = item.harga_beli // Isi otomatis harga beli bawaan produk
                                    productMenu = false // Tutup dropdown
                                }
                            )
                        }
                    }
                }

                // Input jumlah barang yang dibeli
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text(stringResource(R.string.quantity)) }
                )

                // Input harga beli per unit
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text(stringResource(R.string.purchase_price)) }
                )

                // Tombol untuk menambahkan item ke daftar `items`
                Button(onClick = {
                    val qty = quantity.toIntOrNull() // Konversi jumlah ke Int (null jika bukan angka valid)
                    val amount = price.toDoubleOrNull() // Konversi harga ke Double (null jika bukan angka valid)

                    // Validasi: produk dipilih, qty > 0, harga >= 0, dan produk belum ada di keranjang
                    if (
                        product != null &&
                        qty != null && qty > 0 &&
                        amount != null && amount >= 0 &&
                        items.none { it.product_id == product!!.id }
                    ) {
                        items.add(PurchaseItem(product!!.id, qty, amount)) // Tambah item ke list
                        // Reset field input setelah berhasil ditambahkan
                        product = null
                        quantity = ""
                        price = ""
                    }
                }) {
                    Text(stringResource(R.string.add_item))
                }

                // Daftar item yang sudah masuk ke keranjang beserta tombol hapus per item
                items.forEach { item ->
                    Row {
                        // Ringkasan item (ID produk dan jumlah)
                        Text(
                            stringResource(
                                R.string.purchase_item_summary,
                                item.product_id,
                                item.jumlah
                            )
                        )
                        // Tombol hapus item dari daftar `items`
                        TextButton(onClick = { items.remove(item) }) {
                            Text(stringResource(R.string.delete))
                        }
                    }
                }

                // Tampilan total keseluruhan pembelian
                Text(stringResource(R.string.total_value, total.toString()))
            }
        },
        // Tombol simpan: kirim `PurchaseRequest` jika supplier sudah dipilih dan minimal ada 1 item
        confirmButton = {
            TextButton(onClick = {
                if (supplier != null && items.isNotEmpty()) {
                    onSave(
                        PurchaseRequest(
                            supplier!!.id,
                            items.toList()
                        )
                    )
                }
            }) {
                Text(stringResource(R.string.save))
            }
        },
        // Tombol batal untuk menutup dialog tanpa menyimpan
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}