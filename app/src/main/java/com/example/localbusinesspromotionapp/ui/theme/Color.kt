package com.example.localbusinesspromotionapp.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Scoped 17-Screen MVP Refined Design Palette
val NavyGradientStart = Color(0xFF12122B)
val NavyGradientEnd = Color(0xFF1A1A3D)
val PrimaryOrange = Color(0xFFF0632E)
val PrimaryOrangeHover = Color(0xFFD8521F)
val PrimaryOrangeBg = Color(0x26F0632E) // ~15% Opacity Orange Tint behind icon tiles

val ChampagneGold = Color(0xFFD4AF37) // Reserved strictly for FEATURED/PREMIUM badges

val NavyIconTile = Color(0xFF12122B)
val BackgroundCream = Color(0xFFFBF7F0) // Warm Ivory
val CardWhite = Color(0xFFFFFFFF)
val CardBorder = Color(0xFFE5E7EB)

val TextDarkGray = Color(0xFF111827)
val TextMutedGray = Color(0xFF6B7280)
val TextLightGray = Color(0xFF9CA3AF)
val LiveEmerald = Color(0xFF10B981)

// Shared Brush Gradient for Deep Navy Headers
val NavyHeaderGradient = Brush.verticalGradient(
    colors = listOf(NavyGradientStart, NavyGradientEnd)
)

// Legacy Aliases for Backwards Compatibility
val LocalBoostOrange = PrimaryOrange
val LocalBoostHeaderBg = Color(0xFFFDF2F0)
val LocalBoostDarkBg = NavyGradientStart
val LocalBoostBg = BackgroundCream
val PrimaryBlue = NavyGradientStart
val SecondaryOrange = PrimaryOrange
val ElectricEmber = PrimaryOrange
val CyberEmerald = LiveEmerald
val DeepObsidian = NavyGradientStart
val DeepObsidianCard = Color(0xFF181B20)
val WarmCreamBg = BackgroundCream
val PureWhite = CardWhite
val FrostedCardBorder = CardBorder
val CharcoalObsidian = TextDarkGray
val SlateGray = TextMutedGray
