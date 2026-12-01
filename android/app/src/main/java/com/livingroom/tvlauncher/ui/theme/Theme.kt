package com.livingroom.tvlauncher.ui.theme

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

object TvPalette {
    val BgBase = Color(0xFF07090D)
    val TextPrimary = Color(0xF5FFFFFF)
    val TextSecondary = Color(0xBDFFFFFF)
    val TextMuted = Color(0x80FFFFFF)
    val GlassBg = Color(0x5C12161E)
    val GlassModalBg = Color(0xCC12161E)
    val GlassBorder = Color(0x24FFFFFF)
    val GlassSheen = Color(0x2EFFFFFF)
    val TileFocusedBg = Color(0xF2FFFFFF)
    val TileFocusedInk = Color(0xFF0F172A)
}

private val LauncherColorScheme = darkColorScheme(
    primary = Color.White,
    onPrimary = Color(0xFF0F172A),
    background = TvPalette.BgBase,
    surface = Color(0xFF12161E),
    onBackground = TvPalette.TextPrimary,
    onSurface = TvPalette.TextPrimary
)

@Suppress("DEPRECATION")
private val CleanTextStyle = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Normal,
    fontSize = 9.sp,
    lineHeight = TextUnit.Unspecified,
    letterSpacing = 0.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = false)
)

private val LauncherTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraLight,
        fontSize = 66.sp,
        letterSpacing = (-2.8).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp
    ),
    titleMedium = CleanTextStyle,
    titleSmall = CleanTextStyle,
    bodyLarge = CleanTextStyle,
    bodyMedium = CleanTextStyle,
    bodySmall = CleanTextStyle,
    labelLarge = CleanTextStyle,
    labelMedium = CleanTextStyle,
    labelSmall = CleanTextStyle
)

@Composable
fun HisenseTvTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LauncherColorScheme,
        typography = LauncherTypography
    ) {
        CompositionLocalProvider(LocalTextStyle provides CleanTextStyle) {
            content()
        }
    }
}
