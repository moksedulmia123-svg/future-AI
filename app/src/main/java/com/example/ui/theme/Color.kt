package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Premium Futuristic Palette for Future AI
val SpaceBlack = Color(0xFF090C15)
val SurfaceDark = Color(0xFF101524)
val CardBackground = Color(0xFF151C30)
val CardBorder = Color(0xFF222C46)
val CardBorderGlow = Color(0xFF384770)

val IndigoAccent = Color(0xFF6366F1)
val VioletAccent = Color(0xFF8B5CF6)
val CyanAccent = Color(0xFF06B6D4)
val EmeraldAccent = Color(0xFF10B981)
val AmberAccent = Color(0xFFF59E0B)
val RoseAccent = Color(0xFFF43F5E)

val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)
val TextMuted = Color(0xFF64748B)

// Gradients
val PrimaryGradient = Brush.horizontalGradient(
    colors = listOf(IndigoAccent, VioletAccent, CyanAccent)
)

val GlowGradient = Brush.linearGradient(
    colors = listOf(IndigoAccent.copy(alpha = 0.35f), CyanAccent.copy(alpha = 0.15f))
)

val CardGlassGradient = Brush.verticalGradient(
    colors = listOf(CardBackground.copy(alpha = 0.9f), SurfaceDark.copy(alpha = 0.95f))
)
