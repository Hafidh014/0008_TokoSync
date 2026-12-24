package com.example.tokosync.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.tokosync.R
import com.example.tokosync.ui.components.*
import com.example.tokosync.viewmodel.ProfileViewModel

// Composable utama untuk halaman profil pengguna
@Composable
fun ProfileScreen(viewModel: ProfileViewModel, onLogout: () -> Unit) {
    // Mengambil state UI terbaru secara reaktif dari StateFlow/Flow di ViewModel
    val state by viewModel.uiState.collectAsState()

    // Menentukan tampilan berdasarkan kondisi state saat ini
    when {
        // Tampilkan skeleton loading saat data profil sedang diambil
        state.isLoading -> LoadingSkeleton()

        // Tampilkan layar error + tombol retry (viewModel::loadProfile) jika ada pesan error
        state.errorMessage != null -> ErrorState(
            state.errorMessage ?: stringResource(R.string.profile_error), viewModel::loadProfile
        )

        // Tampilkan konten profil utama jika data user sudah tersedia (tidak null)
        state.user != null -> Column(
            Modifier
                .fillMaxSize() // Mengisi seluruh area layar yang tersedia
                .padding(16.dp), // Memberi jarak luar 16dp di semua sisi
            verticalArrangement = Arrangement.spacedBy(16.dp) // Jarak vertikal antar anak Column 16dp
        ) {
            // Header bagian profil dari string resource
            SectionHeader(stringResource(R.string.profile))

            // Kartu pembungkus informasi profil pengguna
            Card(
                Modifier.fillMaxWidth(), // Lebar kartu penuh mengikuti parent
                shape = RoundedCornerShape(12.dp), // Sudut membulat 12dp
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant // Garis tepi tipis sesuai tema Material 3
                )
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(24.dp), // Padding dalam kartu 24dp
                    horizontalAlignment = Alignment.CenterHorizontally, // Rata tengah secara horizontal
                    verticalArrangement = Arrangement.spacedBy(8.dp) // Jarak antar elemen di dalam kartu 8dp
                ) {
                    // Wadah lingkaran untuk ikon avatar pengguna
                    Surface(
                        Modifier.size(72.dp), // Ukuran lingkaran 72x72 dp
                        shape = CircleShape, // Bentuk lingkaran penuh
                        color = MaterialTheme.colorScheme.primaryContainer // Warna latar kontainer utama
                    ) {
                        Box(contentAlignment = Alignment.Center) { // Menengahkan ikon di dalam Surface
                            Icon(
                                Icons.Outlined.Person,
                                contentDescription = null, // null karena dekoratif/sudah ada label nama
                                tint = MaterialTheme.colorScheme.onPrimaryContainer, // Warna kontras ikon
                                modifier = Modifier.size(36.dp) // Ukuran ikon 36dp
                            )
                        }
                    }

                    // Menampilkan nama pengguna dengan tipografi headline kecil
                    Text(state.user!!.nama, style = MaterialTheme.typography.headlineSmall)

                    // Menampilkan email pengguna dengan warna teks sekunder/varian
                    Text(state.user!!.email, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Tombol keluar (logout) di bagian bawah
            Button(
                onClick = onLogout, // Memicu aksi logout ke pemanggil/navigasi
                modifier = Modifier
                    .fillMaxWidth() // Lebar penuh
                    .heightIn(min = 48.dp), // Tinggi minimal 48dp sesuai standar touch target
                shape = RoundedCornerShape(12.dp), // Sudut membulat 12dp
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error) // Warna merah/error untuk aksi keluar
            ) {
                // Teks tombol logout dari string resource
                Text(stringResource(R.string.logout))
            }
        }
    }
}