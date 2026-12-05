package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF3b82f6),
    secondary = Color(0xFF9333ea),
    tertiary = Color(0xFF06b6d4),
    background = Color(0xFF0B0E14),
    surface = Color(0xFF151B28),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFFF1F5F9),
    onSurface = Color(0xFFF1F5F9)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF2563eb),
    secondary = Color(0xFF7e22ce),
    tertiary = Color(0xFF0891b2),
    background = Color(0xFFF4F6F9),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF0f172a),
    onSurface = Color(0xFF0f172a)
)

@Composable
fun BlurBoardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BlurBoardTypography,
        content = content
    )
}
