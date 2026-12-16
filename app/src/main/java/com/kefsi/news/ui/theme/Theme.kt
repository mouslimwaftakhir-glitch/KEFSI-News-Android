package com.kefsi.news.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// KEFSI News visual system: editorial ivory surfaces and a restrained emerald accent.
private val Emerald = Color(0xFF16865B)
private val EmeraldDeep = Color(0xFF106746)
private val LightBackground = Color(0xFFF6F8F6)
private val LightSurface = Color(0xFFFFFFFF)
private val LightSurfaceVariant = Color(0xFFEAF1EC)
private val LightInk = Color(0xFF17251D)
private val LightMuted = Color(0xFF68776E)

// The dark theme is deliberately charcoal/graphite, never pure black.
private val DarkBackground = Color(0xFF252A27)
private val DarkSurface = Color(0xFF2D332F)
private val DarkSurfaceVariant = Color(0xFF39413B)
private val DarkInk = Color(0xFFEAF0EB)
private val DarkMuted = Color(0xFFB0BDB4)
private val Mint = Color(0xFF78C99F)

private val LightColors = lightColorScheme(
    primary = Emerald,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEFE3),
    onPrimaryContainer = Color(0xFF123D29),
    secondary = Color(0xFF47745C),
    onSecondary = Color.White,
    background = LightBackground,
    surface = LightSurface,
    surfaceVariant = LightSurfaceVariant,
    onBackground = LightInk,
    onSurface = LightInk,
    onSurfaceVariant = LightMuted,
    outline = Color(0xFFD9E3DC),
    outlineVariant = Color(0xFFE8EEE9)
)

private val DarkColors = darkColorScheme(
    primary = Mint,
    onPrimary = Color(0xFF123D29),
    primaryContainer = Color(0xFF315C45),
    onPrimaryContainer = Color(0xFFE0F4E7),
    secondary = Color(0xFFA8D7BA),
    onSecondary = Color(0xFF183B29),
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onBackground = DarkInk,
    onSurface = DarkInk,
    onSurfaceVariant = DarkMuted,
    outline = Color(0xFF4B5750),
    outlineVariant = Color(0xFF3D4841)
)

private val KefsiTypography = Typography(
    headlineLarge = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, lineHeight = 38.sp, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 33.sp, letterSpacing = (-0.35).sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 30.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 27.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 23.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 27.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 22.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 15.sp)
)

@Composable
fun KefsiNewsTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = KefsiTypography,
        content = content
    )
}
