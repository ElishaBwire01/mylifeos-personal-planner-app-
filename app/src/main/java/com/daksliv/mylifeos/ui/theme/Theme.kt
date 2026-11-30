package com.daksliv.mylifeos.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Navy = Color(0xFF1A237E)
private val Teal = Color(0xFF00897B)
private val NavyDark = Color(0xFF0D1147)

private val LightColors = lightColorScheme(
    primary = Navy,
    secondary = Teal,
    background = Color(0xFFF7F7FA),
    surface = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7986CB),
    secondary = Color(0xFF4DB6AC),
    background = NavyDark,
    surface = Color(0xFF1C1F4A)
)

@Composable
fun MyLifeOSTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        content = content
    )
}