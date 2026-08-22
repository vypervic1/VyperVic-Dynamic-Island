package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Apple iOS 26 Spatial & Prismatic Liquid Glass Palette
val AppleCanvasDark = Color(0xFF020306)
val AppleCardGlassDark = Color(0xD80D0F16)
val AppleCardGlassLight = Color(0x28FFFFFF)
val AppleGlassBorder = Color(0x38FFFFFF)
val AppleGlassBorderHighlight = Color(0x7AFFFFFF)
val AppleGlassSurface = Color(0xF406080E)

// iOS 26 Prismatic Refraction Accents
val IOS26PrismaticCyan = Color(0xFF00F5FF)
val IOS26PrismaticMagenta = Color(0xFFFF2A85)
val IOS26PrismaticViolet = Color(0xFF9D4EDD)
val IOS26PrismaticGold = Color(0xFFFFD166)
val IOS26ElectricEmerald = Color(0xFF00F5A0)
val IOS26RadiantCoral = Color(0xFFFF5E7E)

// iOS 26 Dynamic Spatial Palette
val AppleBlue = Color(0xFF0A84FF)
val AppleGreen = Color(0xFF30D158)
val AppleRed = Color(0xFFFF453A)
val AppleOrange = Color(0xFFFF9F0A)
val AppleYellow = Color(0xFFFFD60A)
val ApplePurple = Color(0xFFBF5AF2)
val AppleIndigo = Color(0xFF5E5CE6)
val ApplePink = Color(0xFFFF375F)
val AppleTeal = Color(0xFF64D2FF)
val AppleMint = Color(0xFF63E6E2)

// Glassmorphism Themes
val GlassPresetObsidian = Color(0xF404060A)
val GlassPresetIce = Color(0xD01E2330)
val GlassPresetSapphire = Color(0xDF081324)
val GlassPresetEmerald = Color(0xDF041D12)
val GlassPresetAmethyst = Color(0xDF180B24)
val GlassPresetAmber = Color(0xDF241506)

// Text tokens
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xC7FFFFFF)
val TextTertiary = Color(0x8AFFFFFF)
val TextMuted = Color(0x4DFFFFFF)

// iOS 26 Prismatic Shimmer Gradients
fun ios26PrismaticBorderBrush(accent: Color = AppleBlue): Brush {
    return Brush.linearGradient(
        listOf(
            accent.copy(alpha = 0.85f),
            IOS26PrismaticCyan.copy(alpha = 0.6f),
            Color.White.copy(alpha = 0.4f),
            IOS26PrismaticMagenta.copy(alpha = 0.5f),
            accent.copy(alpha = 0.3f)
        )
    )
}

fun ios26SurfaceGradient(baseColor: Color = GlassPresetObsidian): Brush {
    return Brush.verticalGradient(
        listOf(
            baseColor.copy(alpha = 0.95f),
            baseColor.copy(alpha = 0.88f),
            Color(0xFF020408).copy(alpha = 0.98f)
        )
    )
}
