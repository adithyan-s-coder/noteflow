package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core Elegant Dark Palette
val DeepIndigoBg = Color(0xFF1A1B2E)
val DeepIndigoBgDarker = Color(0xFF121320)
val DeepIndigoSurface = Color(0xFF22243C)
val DeepIndigoSurfaceVariant = Color(0xFF2B2E4D)
val DeepIndigoCard = Color(0xFF252744)
val DeepIndigoCardHover = Color(0xFF2E3156)

// Glassmorphism Overlays
val GlassCardBg = Color(0x0DFFFFFF) // white/5
val GlassCardBorder = Color(0x1AFFFFFF) // white/10
val GlassCardBorderHighlight = Color(0x332DD4BF) // teal/20

// Vibrant Accents from Elegant Dark Theme
val TealAccent = Color(0xFF2DD4BF)
val TealAccentDark = Color(0xFF14B8A6)
val TealAccentBg = Color(0x1A2DD4BF) // 10% alpha

val IndigoAccent = Color(0xFF6366F1)
val IndigoAccentLight = Color(0xFF818CF8)
val IndigoAccentBg = Color(0x1A6366F1) // 10% alpha
val IndigoPurpleAccent = Color(0xFF8B5CF6)

// Slate Typography Colors
val TextWhite = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8) // slate-400
val TextMuted = Color(0xFF64748B) // slate-500
val TextDarkMuted = Color(0xFF475569) // slate-600

// Status & Indicators
val SuccessGreen = Color(0xFF34D399)
val WarningAmber = Color(0xFFFBBF24)
val DeadlineOrange = Color(0xFFFB923C)
val ErrorRed = Color(0xFFF87171)

val CardBorder = Color(0x1AFFFFFF)
val CardBorderHighlight = Color(0x4D6366F1)
val GlowTeal = Color(0x402DD4BF)
val GlowIndigo = Color(0x336366F1)

// Gradients
val PrimaryGradient = Brush.linearGradient(
    colors = listOf(TealAccent, IndigoAccent)
)

val PrimaryGradientHorizontal = Brush.horizontalGradient(
    colors = listOf(TealAccent, IndigoAccent)
)

val PrimaryGradientVertical = Brush.verticalGradient(
    colors = listOf(TealAccent, IndigoAccent)
)

val RecordButtonGradient = Brush.linearGradient(
    colors = listOf(TealAccent, IndigoAccent)
)

val CardGlowGradient = Brush.linearGradient(
    colors = listOf(Color(0x262DD4BF), Color(0x1A6366F1), Color(0x001A1B2E))
)
