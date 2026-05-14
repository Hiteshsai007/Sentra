package com.sentra.app.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SentraDarkColorScheme = darkColorScheme(
    primary = SentraRed,
    onPrimary = Color.White,
    secondary = SentraOrange,
    onSecondary = Color.White,
    background = SentraSurfaceDark,
    onBackground = SentraTextPrimary,
    surface = SentraSurfaceCard,
    onSurface = SentraTextPrimary,
    surfaceVariant = SentraSurfaceElevated,
    onSurfaceVariant = SentraTextSecondary,
    outline = SentraBorder,
    error = StatusRed,
    onError = Color.White,
)

@Composable
fun SentraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SentraDarkColorScheme,
        typography = Typography(), // Uses default Material3 typography
        content = content
    )
}
