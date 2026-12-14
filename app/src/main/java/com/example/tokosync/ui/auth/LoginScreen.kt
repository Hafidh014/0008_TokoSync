package com.example.tokosync.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.tokosync.R

/**
 * Layar login (stateless terhadap ViewModel) yang menerima state dan callback event dari induknya.
 */
@Composable
fun LoginScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onLogin: (String, String) -> Unit,
    onOpenRegister: () -> Unit = {}
) {
    // State lokal untuk menyimpan input teks email dan password dari pengguna
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Tata letak vertikal penuh layar dengan padding luar 24.dp dan posisi konten di tengah vertikal
    Column(Modifier
        .fillMaxSize()
        .padding(24.dp), verticalArrangement = Arrangement.Center) {

        // Judul nama aplikasi
        Text(
            stringResource(R.string.app_name),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary
        )

        // Teks subjudul / pengantar pada halaman login
        Text(
            stringResource(R.string.login_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(24.dp))

        // Kartu pembungkus form login dengan sudut membulat 16.dp dan garis tepi tipis
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant
            )
        ) {
            // Kolom isi form dengan jarak antar elemen 12.dp dan padding dalam 20.dp
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

                // Input field untuk alamat email
                OutlinedTextField(
                    email,
                    { email = it },
                    Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.email)) },
                    leadingIcon = { Icon(Icons.Outlined.Email, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                // Input field untuk kata sandi; karakter disamarkan dengan PasswordVisualTransformation
                OutlinedTextField(
                    password,
                    { password = it },
                    Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.password)) },
                    leadingIcon = { Icon(Icons.Outlined.Lock, null) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                // Menampilkan pesan error berwarna merah jika errorMessage tidak null
                errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                // Tombol submit login; dinonaktifkan saat isLoading bernilai true agar tidak double-submit
                Button(
                    onClick = { onLogin(email, password) },
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    enabled = !isLoading,
                    shape = RoundedCornerShape(12.dp)
                ) { Text(stringResource(if (isLoading) R.string.processing else R.string.login_action)) }

                // Tombol sekunder untuk berpindah ke halaman registrasi akun baru
                TextButton(onClick = onOpenRegister, Modifier.fillMaxWidth()) {
                    Text(
                        stringResource(
                            R.string.open_register
                        )
                    )
                }
            }
        }
    }
}