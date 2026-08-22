package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AppleGlassDarkColorScheme = darkColorScheme(
    primary = AppleBlue,
    onPrimary = TextPrimary,
    primaryContainer = AppleCardGlassDark,
    onPrimaryContainer = TextPrimary,
    secondary = AppleGreen,
    onSecondary = TextPrimary,
    error = AppleRed,
    onError = TextPrimary,
    background = AppleCanvasDark,
    onBackground = TextPrimary,
    surface = AppleGlassSurface,
    onSurface = TextPrimary,
    surfaceVariant = AppleCardGlassDark,
    onSurfaceVariant = TextSecondary,
    outline = AppleGlassBorder
)

/** Applies the iOS 16 Liquid Glass theme to the composable tree. */
@Composable
fun VyperVicIslandTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AppleGlassDarkColorScheme,
        typography = Typography,
        content = content
    )
}


