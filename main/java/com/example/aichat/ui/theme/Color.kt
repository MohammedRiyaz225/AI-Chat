package com.example.aichat.ui.theme

import androidx.compose.ui.graphics.Color

// Brand palette — deep space purple/blue
val Brand500  = Color(0xFF6C63FF)   // primary accent
val Brand300  = Color(0xFF48B1E5)   // secondary accent
val Brand900  = Color(0xFF0F0F1A)   // darkest background

// Dark scheme surfaces
val Surface0  = Color(0xFF0F0F1A)   // screen background
val Surface1  = Color(0xFF1A1A2E)   // card / top-bar surface
val Surface2  = Color(0xFF1E1E2E)   // AI bubble

// Neutrals
val OnSurface = Color(0xFFE0E0E0)   // primary text on dark surface
val Subtle    = Color(0xFF888888)   // secondary / timestamp text
val DividerColor = Color(0xFF2A2A3E)

// Gradients
val UserBubbleGradient = androidx.compose.ui.graphics.Brush.linearGradient(
    colors = listOf(Brand500, Brand300)
)
val BackgroundRadialGradient = androidx.compose.ui.graphics.Brush.radialGradient(
    colors = listOf(Color(0xFF1A1A3A), Color(0xFF0C0C1E))
)