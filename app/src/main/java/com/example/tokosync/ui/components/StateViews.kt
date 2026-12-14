package com.example.tokosync.ui.components

import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.tokosync.R

/** Menampilkan indikator saat data sedang dimuat. */
@Composable
fun LoadingView() {
    CircularProgressIndicator()
}

/** Menampilkan error beserta aksi untuk memuat ulang data. */
@Composable
fun ErrorView(message: String, onRetry: () -> Unit) {
    Text(message)
    Button(onClick = onRetry) {
        Text(stringResource(R.string.retry))
    }
}

/** Menampilkan informasi saat sumber data belum memiliki isi. */
@Composable
fun EmptyView(message: String) {
    Text(message)
}
