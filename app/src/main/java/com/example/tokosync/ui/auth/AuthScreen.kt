package com.example.tokosync.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.tokosync.R
import com.example.tokosync.viewmodel.AuthViewModel

/**
 * Layar autentikasi utama yang mengatur perpindahan antara tampilan Login dan Register.
 */
@Composable
fun AuthScreen(viewModel: AuthViewModel) {
    // Mengamati state UI autentikasi dari ViewModel agar perubahan loading, error, atau status registrasi memperbarui UI
    val state by viewModel.uiState.collectAsState()

    // Menentukan apakah layar yang aktif adalah RegisterScreen (true) atau LoginScreen (false)
    var showRegister by remember { mutableStateOf(false) }

    // Menandakan apakah banner notifikasi registrasi berhasil perlu ditampilkan di halaman login
    var registrationSuccess by remember { mutableStateOf(false) }

    // Menjalankan efek samping saat state.isRegistered berubah menjadi true (setelah pendaftaran sukses)
    LaunchedEffect(state.isRegistered) {
        if (state.isRegistered) {
            registrationSuccess = true; showRegister = false; viewModel.clearRegistrationState()
        }
    }

    // Wadah utama penuh layar untuk menengahkan konten autentikasi
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        // Menampilkan RegisterScreen saat showRegister bernilai true, atau LoginScreen beserta pesan sukses bila false
        if (showRegister) RegisterScreen(
            isLoading = state.isLoading,
            errorMessage = state.errorMessage,
            onRegister = viewModel::register,
            onBack = { showRegister = false }
        )
        else Column(Modifier.fillMaxSize()) {
            // Banner informasi registrasi berhasil hanya muncul jika registrationSuccess bernilai true
            if (registrationSuccess) Surface(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    stringResource(R.string.registration_success),
                    Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            // Layar login; callback terakhir mereset banner sukses dan membuka form registrasi
            LoginScreen(
                state.isLoading,
                state.errorMessage,
                viewModel::login
            ) { registrationSuccess = false; showRegister = true }
        }
    }
}