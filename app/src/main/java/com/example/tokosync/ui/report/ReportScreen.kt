package com.example.tokosync.ui.report

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.tokosync.R
import com.example.tokosync.ui.components.*
import com.example.tokosync.util.formatRupiah
import com.example.tokosync.viewmodel.ReportViewModel
import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.util.Calendar

// Layar laporan keuangan (pendapatan, keuntungan, ringkasan penjualan/pembelian, dan riwayat transaksi)
@Composable
fun ReportScreen(viewModel: ReportViewModel) {
    // Mengamati state reaktif dari ReportViewModel
    val state by viewModel.uiState.collectAsState()

    // Context Android (diperlukan untuk komponen seperti DatePickerDialog)
    val context = LocalContext.current

    // State lokal untuk tanggal awal, tanggal akhir, dan status validasi rentang tanggal
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var dateError by remember { mutableStateOf(false) }

    // Container utama yang dapat di-scroll vertikal agar muat di layar kecil maupun banyak riwayat
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Judul bagian halaman laporan
        SectionHeader(stringResource(R.string.reports))

        // Kartu filter rentang tanggal (startDate - endDate)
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Filter periode", style = MaterialTheme.typography.titleMedium)

                // Field pilih tanggal mulai (format YYYY-MM-DD)
                DateField(stringResource(R.string.start_date), startDate) { selected ->
                    startDate = selected
                }

                // Field pilih tanggal akhir (format YYYY-MM-DD)
                DateField(stringResource(R.string.end_date), endDate) { selected ->
                    endDate = selected
                }

                // Tombol terapkan filter sekaligus validasi format & urutan tanggal
                Button(
                    onClick = {
                        // Pola format tanggal ISO: YYYY-MM-DD
                        val validPattern = Regex("\\d{4}-\\d{2}-\\d{2}")

                        // Cek format tanggal, kesalahan parsing, atau startDate melewati endDate
                        dateError = try {
                            (startDate.isNotBlank() && !validPattern.matches(startDate)) ||
                                    (endDate.isNotBlank() && !validPattern.matches(endDate)) ||
                                    (startDate.isNotBlank() && endDate.isNotBlank() &&
                                            LocalDate.parse(startDate).isAfter(LocalDate.parse(endDate)))
                        } catch (_: DateTimeParseException) {
                            true // Anggap tidak valid jika tanggal tidak bisa diparse (misal tanggal mustahil)
                        }

                        // Jika valid, muat ulang data laporan dengan parameter opsional (kosong -> null)
                        if (!dateError) {
                            viewModel.load(
                                startDate.ifBlank { null },
                                endDate.ifBlank { null }
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.apply_filter))
                }

                // Tampilkan pesan error rentang tanggal jika validasi gagal
                if (dateError) {
                    Text(
                        stringResource(R.string.invalid_date_range),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        // Percabangan tampilan hasil laporan sesuai state loading, error, atau sukses
        when {
            // Sedang memuat data laporan
            state.isLoading -> LoadingSkeleton()

            // Terjadi error saat memuat data; sediakan tombol retry dengan filter tanggal aktif
            state.errorMessage != null -> ErrorState(
                message = state.errorMessage.orEmpty(),
                onRetry = {
                    viewModel.load(
                        startDate.ifBlank { null },
                        endDate.ifBlank { null }
                    )
                }
            )

            // Data laporan berhasil dimuat
            else -> {
                // Kartu berdampingan (Row) untuk Pendapatan dan Keuntungan jika data profit tersedia
                state.profit?.let {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatCard(
                            "Pendapatan",
                            it.pendapatan.formatRupiah(), // Format angka ke mata uang Rupiah
                            Modifier.weight(1f)
                        )
                        StatCard(
                            "Keuntungan",
                            it.keuntungan.formatRupiah(),
                            Modifier.weight(1f)
                        )
                    }
                }

                // Kartu ringkasan total penjualan jika data sales tersedia
                state.sales?.let {
                    StatCard(
                        stringResource(R.string.sales_summary, it.summary.jumlah_transaksi, ""),
                        it.summary.total_penjualan.formatRupiah(),
                        Modifier.fillMaxWidth()
                    )
                }

                // Kartu ringkasan total pembelian jika data purchases tersedia
                state.purchases?.let {
                    StatCard(
                        stringResource(R.string.purchases_summary, it.summary.jumlah_transaksi, ""),
                        it.summary.total_pembelian.formatRupiah(),
                        Modifier.fillMaxWidth()
                    )
                }

                // Daftar riwayat transaksi jika `state.history` tidak kosong
                if (state.history.isNotEmpty()) {
                    SectionHeader("Riwayat transaksi")
                    state.history.forEach {
                        Card(
                            Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                stringResource(
                                    R.string.history_item,
                                    it.type,
                                    it.description.orEmpty(),
                                    it.total.orEmpty()
                                ),
                                Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// Komponen input tanggal read-only yang membuka DatePickerDialog saat ikon kalender diklik
@Composable
private fun DateField(label: String, value: String, onSelected: (String) -> Unit) {
    val context = LocalContext.current

    OutlinedTextField(
        value = value,
        onValueChange = {}, // Dikosongkan karena input dilakukan lewat DatePickerDialog
        readOnly = true, // Mencegah pengetikan manual langsung di text field
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = { Text("Pilih tanggal") },
        trailingIcon = {
            IconButton(onClick = {
                // Mengambil tanggal hari ini sebagai nilai awal kalender
                val c = Calendar.getInstance()
                DatePickerDialog(
                    context,
                    { _, y, m, d ->
                        // Bulan pada DatePickerDialog berbasis 0 (Januari = 0), sehingga ditambah 1
                        onSelected("%04d-%02d-%02d".format(y, m + 1, d))
                    },
                    c.get(Calendar.YEAR),
                    c.get(Calendar.MONTH),
                    c.get(Calendar.DAY_OF_MONTH)
                ).show()
            }) {
                Icon(Icons.Outlined.CalendarMonth, contentDescription = null)
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp)
    )
}