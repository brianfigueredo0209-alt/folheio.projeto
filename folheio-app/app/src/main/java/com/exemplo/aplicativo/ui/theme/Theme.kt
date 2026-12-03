package com.exemplo.aplicativo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = DarkBrown,
    secondary = Terracotta,
    tertiary = Terracotta,
    background = CreamBackground,
    surface = CreamBackground,
    surfaceVariant = LightGray,
    outline = BorderColor,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary
)

@Composable
fun FolheioTheme(content: @Composable () -> Unit) {
    // Só tema claro, fiel ao protótipo
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
