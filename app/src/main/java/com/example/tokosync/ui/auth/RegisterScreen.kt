package com.example.tokosync.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.tokosync.R

/**
 * Layar pendaftaran akun baru yang menerima status proses, pesan error, dan callback submit registrasi.
 */
@Composable
fun RegisterScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onRegister: (String, String, String) -> Unit,
    onBack: () -> Unit
) {
    // State lokal untuk menyimpan input nama, email, dan password dari pengguna
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Tata letak kolom penuh layar dengan padding 24.dp dan konten terpusat secara vertikal
    Column(Modifier
        .fillMaxSize()
        .padding(24.dp), verticalArrangement = Arrangement.Center) {

        IconButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.Start)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = stringResource(R.string.back_to_login)
            )
        }

        // Judul halaman registrasi
        Text(
            stringResource(R.string.register_title),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(24.dp))

        // Kartu pembungkus form pendaftaran dengan sudut membulat 16.dp dan border tipis
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant
            )
        ) {
            // Kolom isi form dengan jarak antar komponen 12.dp dan padding dalam 20.dp
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

                // Input field untuk nama lengkap pengguna
                OutlinedTextField(
                    name,
                    { name = it },
                    Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.name)) },
                    leadingIcon = { Icon(Icons.Outlined.Person, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                // Input field untuk alamat email pengguna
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

                // Menampilkan pesan error dari ViewModel jika terjadi kegagalan validasi atau registrasi
                errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                // Tombol submit pendaftaran; dinonaktifkan selama isLoading aktif dan mengubah teks ke status proses
                Button(
                    onClick = { onRegister(name, email, password) },
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    enabled = !isLoading,
                    shape = RoundedCornerShape(12.dp)
                ) { Text(stringResource(if (isLoading) R.string.processing else R.string.register)) }
            }
        }
    }
}