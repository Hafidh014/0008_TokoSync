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

}