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

    }
}