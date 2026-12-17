package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.model.AppThemeId

@Immutable
data class ArcadiaPalette(
    val id: AppThemeId,
    val isDark: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentSecondary: Color,
    val coinGold: Color,
    val navBarBg: Color,
    val heroGradientStart: Color,
    val heroGradientEnd: Color
)

val LocalArcadiaPalette = staticCompositionLocalOf {
    paletteForTheme(AppThemeId.DARK_NEON)
}

fun paletteForTheme(themeId: AppThemeId): ArcadiaPalette = when (themeId) {
    AppThemeId.DARK_NEON -> ArcadiaPalette(
        id = themeId,
        isDark = true,
        bgTop = NeonBgTop,
        bgMid = NeonBgMid,
        bgBottom = NeonBgBottom,
        surface = NeonSurface,
        surfaceAlt = NeonSurfaceAlt,
        border = NeonBorder,
        textPrimary = NeonTextPrimary,
        textSecondary = NeonTextSecondary,
        accent = NeonAccentPink,
        accentSecondary = NeonAccentPurple,
        coinGold = NeonGold,
        navBarBg = Color(0xEE1D143A),
        heroGradientStart = Color(0xFF9B3BFF),
        heroGradientEnd = Color(0xFFEA3E95)
    )
    AppThemeId.PURPLE -> ArcadiaPalette(
        id = themeId,
        isDark = true,
        bgTop = RoyalBgTop,
        bgMid = RoyalBgMid,
        bgBottom = RoyalBgBottom,
        surface = RoyalSurface,
        surfaceAlt = RoyalSurfaceAlt,
        border = RoyalBorder,
        textPrimary = Color.White,
        textSecondary = Color(0xFFD0C2F0),
        accent = RoyalAccent,
        accentSecondary = Color(0xFFB465FF),
        coinGold = NeonGold,
        navBarBg = Color(0xEE2B1654),
        heroGradientStart = Color(0xFF7B2CBF),
        heroGradientEnd = Color(0xFFFF4D9E)
    )
    AppThemeId.LIGHT -> ArcadiaPalette(
        id = themeId,
        isDark = false,
        bgTop = LightBgTop,
        bgMid = LightBgMid,
        bgBottom = LightBgBottom,
        surface = LightSurface,
        surfaceAlt = LightSurfaceAlt,
        border = LightBorder,
        textPrimary = LightTextPrimary,
        textSecondary = LightTextSecondary,
        accent = LightAccentPink,
        accentSecondary = Color(0xFF7D3BFF),
        coinGold = Color(0xFFF5B400),
        navBarBg = Color(0xF5FFFFFF),
        heroGradientStart = Color(0xFF8A34FF),
        heroGradientEnd = Color(0xFFEC3D93)
    )
    AppThemeId.CYBER_EMERALD -> ArcadiaPalette(
        id = themeId,
        isDark = true,
        bgTop = CyberEmeraldBgTop,
        bgMid = Color(0xFF06161A),
        bgBottom = CyberEmeraldBgBottom,
        surface = CyberEmeraldSurface,
        surfaceAlt = Color(0xFF153C45),
        border = CyberEmeraldBorder,
        textPrimary = Color.White,
        textSecondary = Color(0xFF9CD4DB),
        accent = CyberEmeraldAccent,
        accentSecondary = Color(0xFF00B8FF),
        coinGold = NeonGold,
        navBarBg = Color(0xEE0D2930),
        heroGradientStart = Color(0xFF00B894),
        heroGradientEnd = Color(0xFF0099FF)
    )
    AppThemeId.MIDNIGHT_GOLD -> ArcadiaPalette(
        id = themeId,
        isDark = true,
        bgTop = MidnightGoldBgTop,
        bgMid = Color(0xFF140E05),
        bgBottom = MidnightGoldBgBottom,
        surface = MidnightGoldSurface,
        surfaceAlt = Color(0xFF3A2811),
        border = MidnightGoldBorder,
        textPrimary = Color.White,
        textSecondary = Color(0xFFE0C89F),
        accent = MidnightGoldAccent,
        accentSecondary = Color(0xFFFF7833),
        coinGold = NeonGold,
        navBarBg = Color(0xEE261B0C),
        heroGradientStart = Color(0xFFFF9800),
        heroGradientEnd = Color(0xFFE63E6D)
    )
    AppThemeId.SUNSET_DRIVE -> ArcadiaPalette(
        id = themeId,
        isDark = true,
        bgTop = SunsetDriveBgTop,
        bgMid = Color(0xFF1F0922),
        bgBottom = SunsetDriveBgBottom,
        surface = SunsetDriveSurface,
        surfaceAlt = Color(0xFF4F1D4C),
        border = SunsetDriveBorder,
        textPrimary = Color.White,
        textSecondary = Color(0xFFE8B4DF),
        accent = SunsetDriveAccent,
        accentSecondary = Color(0xFFFF2A85),
        coinGold = NeonGold,
        navBarBg = Color(0xEE361234),
        heroGradientStart = Color(0xFFFF5E62),
        heroGradientEnd = Color(0xFFB721FF)
    )
}

@Composable
fun ArcadiaTheme(
    themeId: AppThemeId = AppThemeId.DARK_NEON,
    content: @Composable () -> Unit
) {
    val palette = paletteForTheme(themeId)
    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.accent,
            secondary = palette.accentSecondary,
            background = palette.bgMid,
            surface = palette.surface,
            surfaceVariant = palette.surfaceAlt,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            secondary = palette.accentSecondary,
            background = palette.bgMid,
            surface = palette.surface,
            surfaceVariant = palette.surfaceAlt,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border
        )
    }

    CompositionLocalProvider(LocalArcadiaPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ArcadiaTypography,
            content = content
        )
    }
}
