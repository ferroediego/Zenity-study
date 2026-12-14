package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Brand Palette (Bento / Linear / Notion High-Performance Dark & Light)
val DeepNavyBackground = Color(0xFF0F172A)
val SlateCardSurface = Color(0xFF1E293B)
val SlateElevatedSurface = Color(0xFF26354D)
val SlateBorderDark = Color(0xFF334155)

val LightBackground = Color(0xFFF8FAFC)
val LightCardSurface = Color(0xFFFFFFFF)
val LightElevatedSurface = Color(0xFFF1F5F9)
val LightBorder = Color(0xFFE2E8F0)

// Accents
val VibrantIndigo = Color(0xFF6366F1)
val IndigoLight = Color(0xFF818CF8)
val IndigoContainerDark = Color(0xFF1E1B4B)
val IndigoContainerLight = Color(0xFFE0E7FF)

val EmeraldAccent = Color(0xFF10B981)
val EmeraldLight = Color(0xFF34D399)
val EmeraldContainerDark = Color(0xFF064E3B)
val EmeraldContainerLight = Color(0xFFD1FAE5)

val AmberAccent = Color(0xFFF59E0B)
val AmberLight = Color(0xFFFBBF24)
val AmberContainerDark = Color(0xFF451A03)
val AmberContainerLight = Color(0xFFFEF3C7)

val RoseError = Color(0xFFEF4444)
val RoseLight = Color(0xFFF87171)

val TextPrimaryDark = Color(0xFFF8FAFC)
val TextSecondaryDark = Color(0xFF94A3B8)
val TextPrimaryLight = Color(0xFF0F172A)
val TextSecondaryLight = Color(0xFF475569)

// Preset Subject Colors
val SubjectColorPresets = listOf(
    "#6366F1", // Indigo
    "#10B981", // Emerald
    "#F59E0B", // Amber
    "#EC4899", // Pink
    "#06B6D4", // Cyan
    "#8B5CF6", // Violet
    "#F97316", // Orange
    "#14B8A6", // Teal
    "#3B82F6", // Blue
    "#EF4444"  // Red
)

fun parseHexColor(hex: String, fallback: Color = VibrantIndigo): Color {
    return try {
        val clean = hex.trim().removePrefix("#")
        val longVal = clean.toLong(16)
        if (clean.length == 6) {
            Color(longVal or 0xFF000000L)
        } else if (clean.length == 8) {
            Color(longVal)
        } else {
            fallback
        }
    } catch (_: Exception) {
        fallback
    }
}
