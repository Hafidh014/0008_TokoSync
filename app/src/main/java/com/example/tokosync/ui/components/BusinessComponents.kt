package com.example.tokosync.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tokosync.R
import androidx.compose.ui.res.stringResource

/** Tombol aksi utama untuk menyimpan atau menjalankan aksi penting. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
        shape = RoundedCornerShape(12.dp)
    ) { Text(text) }
}

/** Tombol aksi sekunder untuk membatalkan atau menjalankan aksi alternatif. */
@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp)
    ) { Text(text) }
}

/** Judul section untuk membagi konten halaman menjadi bagian yang mudah dipindai. */
@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    Text(title, modifier = modifier, style = MaterialTheme.typography.titleLarge)
}

/** Kartu ringkasan untuk menampilkan label statistik dan nilainya. */
@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/** Teks khusus untuk menampilkan nilai uang dengan penekanan visual. */
@Composable
fun MoneyText(value: String, modifier: Modifier = Modifier) = Text(
    value,
    modifier,
    style = MaterialTheme.typography.titleMedium,
    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
)

/** Tampilan ketika daftar atau konten belum memiliki data. */
@Composable
fun EmptyState(message: String, modifier: Modifier = Modifier) =
    Box(modifier
        .fillMaxWidth()
        .padding(32.dp), contentAlignment = Alignment.Center) {
        Text(
            message,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

/** Tampilan kesalahan dengan pesan dan tombol untuk mencoba memuat ulang. */
@Composable
fun ErrorState(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(message, color = MaterialTheme.colorScheme.error)
        OutlinedButton(onClick = onRetry) {
            Icon(
                Icons.Outlined.Refresh,
                contentDescription = null
            ); Spacer(Modifier.width(8.dp)); Text(stringResource(R.string.retry))
        }
    }
}

/** Placeholder saat data sedang dimuat agar layout tidak terasa kosong. */
@Composable
fun LoadingSkeleton(modifier: Modifier = Modifier) = Column(
    modifier
        .fillMaxWidth()
        .padding(24.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
) {
    repeat(4) {
        Card(
            Modifier
                .fillMaxWidth()
                .height(64.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {}
    }
}
