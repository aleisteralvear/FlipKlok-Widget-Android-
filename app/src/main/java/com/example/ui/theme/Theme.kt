package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val HighContrastMonochromeScheme = darkColorScheme(
    primary = RetroWhite,
    onPrimary = RetroBlack,
    primaryContainer = RetroAccentBadge,
    onPrimaryContainer = RetroWhite,
    secondary = RetroSilver,
    onSecondary = RetroBlack,
    background = RetroBlack,
    onBackground = RetroWhite,
    surface = RetroDarkSurface,
    onSurface = RetroWhite,
    surfaceVariant = RetroCard,
    onSurfaceVariant = RetroSilver,
    outline = RetroBorder
)

@Composable
fun PanasonicFlipTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HighContrastMonochromeScheme,
        typography = Typography,
        content = content
    )
}
