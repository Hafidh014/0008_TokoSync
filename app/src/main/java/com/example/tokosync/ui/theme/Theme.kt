package com.example.tokosync.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF176B45),
    secondary = Color(0xFF4F6355),
    tertiary = Color(0xFF38656A)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF83D9A6),
    secondary = Color(0xFFB6CCBA),
    tertiary = Color(0xFFA0CFD4)
)

@Composable
fun TokoSyncTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}
