@file:Suppress("unused")

package com.pkg.daysprint.ui.theme

import androidx.compose.ui.graphics.Color

// DaySprint Dark Palette
val DarkBg = Color(0xFF080D12)
val DarkSurface = Color(0xFF111820)
val DarkElevated = Color(0xFF18222D)
val DarkSubtleBorder = Color(0xFF27323D)

// DaySprint Light Palette
val LightBg = Color(0xFFF4F6F9)
val LightSurface = Color(0xFFFFFFFF)
val LightElevated = Color(0xFFE9EEF4)
val LightSubtleBorder = Color(0xFFD3DCE6)

// Primary & Accents (Dark)
val EmeraldPrimary = Color(0xFF36D879)
val EmeraldGlow = Color(0x3336D879)
val OrangeAccent = Color(0xFFFFAA45)
val RedAccent = Color(0xFFFF6464)
val BlueAccent = Color(0xFF5DB8FF)
val PurpleAccent = Color(0xFFA259FF)

// Primary & Accents (Light)
val LightEmeraldPrimary = Color(0xFF16A34A)
val LightOrangeAccent = Color(0xFFD97706)
val LightRedAccent = Color(0xFFDC2626)
val LightBlueAccent = Color(0xFF0284C7)

// Text Colors (Dark)
val TextPrimary = Color(0xFFF5F7FA)
val TextSecondary = Color(0xFFA8B2C0)
val TextMuted = Color(0xFF627285)

// Text Colors (Light)
val LightTextPrimary = Color(0xFF0F172A)
val LightTextSecondary = Color(0xFF475569)
val LightTextMuted = Color(0xFF64748B)

// Category Colors
val CategoryPersonalColor = Color(0xFF36D879)
val CategoryWorkColor = Color(0xFFFFAA45)
val CategoryStudyColor = Color(0xFFA259FF)
val CategoryHealthColor = Color(0xFF5DB8FF)
val CategoryFinanceColor = Color(0xFFFF5252)
val CategoryOtherColor = Color(0xFF8E9AA8)

fun getCategoryColor(category: String): Color {
    return when (category.lowercase()) {
        "personal" -> CategoryPersonalColor
        "work" -> CategoryWorkColor
        "study", "learning" -> CategoryStudyColor
        "health" -> CategoryHealthColor
        "finance" -> CategoryFinanceColor
        else -> CategoryOtherColor
    }
}
