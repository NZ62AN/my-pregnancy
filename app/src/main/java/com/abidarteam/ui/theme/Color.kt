package com.abidarteam.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

// Pregnancy Mode (Pink)
val HotPink = Color(0xFFE14197)
val SoftPinkSurface = Color(0xFFFFF5FA)

// Baby Mode (Calm Gender-Neutral Mint Teal)
val BabyTeal = Color(0xFF00897B)
val SoftTealSurface = Color(0xFFEFFAF8)

val TrackGrey = Color(0xFF8E8E93)
val TelegramBlue = Color(0xFF26A5E4)

@Immutable
data class AppPalette(
    val primary: Color,
    val primaryDark: Color,
    val softSurface: Color,
    val accentLight: Color,
    val accentTextSoft: Color,
    val darkBackdrop: Color,
    val badgeR: Int,
    val badgeG: Int,
    val badgeB: Int
)

val PregnancyPalette = AppPalette(
    primary = HotPink,
    primaryDark = Color(0xFFB82876),
    softSurface = SoftPinkSurface,
    accentLight = Color(0xFFFFB6DB),
    accentTextSoft = Color(0xFFFFD6EB),
    darkBackdrop = Color(0xFF140E12),
    badgeR = 225,
    badgeG = 65,
    badgeB = 151
)

val BabyPalette = AppPalette(
    primary = BabyTeal,
    primaryDark = Color(0xFF00695C),
    softSurface = SoftTealSurface,
    accentLight = Color(0xFF80CBC4),
    accentTextSoft = Color(0xFFCFF3EE),
    darkBackdrop = Color(0xFF0D1716),
    badgeR = 0,
    badgeG = 137,
    badgeB = 123
)

val LocalAppPalette = staticCompositionLocalOf { PregnancyPalette }
