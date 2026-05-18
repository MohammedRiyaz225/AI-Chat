package com.example.aichat.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AppColorScheme = darkColorScheme(
    primary              = Brand500,
    onPrimary            = Color.White,
    primaryContainer     = Color(0xFF2A2A4E),
    onPrimaryContainer   = Brand300,

    secondary            = Brand300,
    onSecondary          = Color.White,

    background           = Surface0,
    onBackground         = OnSurface,

    surface              = Surface1,
    onSurface            = OnSurface,

    surfaceVariant       = Surface2,
    onSurfaceVariant     = Subtle,

    error                = Color(0xFFCF6679),
    onError              = Color.White,

    outline              = Color(0xFF2A2A3E),
    outlineVariant       = Color(0xFF1F1F35)
)

@Composable
fun AIChatTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography  = Typography,
        content     = content
    )
}