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

// iOS 26-inspired visual language: soft system surfaces, layered glass and KEFSI emerald.
private val Emerald = Color(0xFF16865B)
private val LightBackground = Color(0xFFF4F5F7)
private val LightSurface = Color(0xFFFFFFFF)
private val LightSurfaceVariant = Color(0xFFE9ECEF)
private val LightInk = Color(0xFF17191C)
private val LightMuted = Color(0xFF747B84)
private val DarkBackground = Color(0xFF1C1C1E)
private val DarkSurface = Color(0xFF28282B)
private val DarkSurfaceVariant = Color(0xFF38383C)
private val DarkInk = Color(0xFFF5F5F7)
private val DarkMuted = Color(0xFFB0B0B8)
private val Mint = Color(0xFF78D6A7)

private val LightColors = lightColorScheme(
    primary = Emerald, onPrimary = Color.White,
    primaryContainer = Color(0xFFD9F1E4), onPrimaryContainer = Color(0xFF103D29),
    secondary = Color(0xFF47745C), onSecondary = Color.White,
    background = LightBackground, surface = LightSurface, surfaceVariant = LightSurfaceVariant,
    onBackground = LightInk, onSurface = LightInk, onSurfaceVariant = LightMuted,
    outline = Color(0xFFD9DDE2), outlineVariant = Color(0xFFE8EAED)
)

private val DarkColors = darkColorScheme(
    primary = Mint, onPrimary = Color(0xFF103D29),
    primaryContainer = Color(0xFF315C45), onPrimaryContainer = Color(0xFFE0F4E7),
    secondary = Color(0xFFA8D7BA), onSecondary = Color(0xFF183B29),
    background = DarkBackground, surface = DarkSurface, surfaceVariant = DarkSurfaceVariant,
    onBackground = DarkInk, onSurface = DarkInk, onSurfaceVariant = DarkMuted,
    outline = Color(0xFF505056), outlineVariant = Color(0xFF3B3B40)
)

private val KefsiTypography = Typography(
    headlineLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 39.sp, letterSpacing = (-0.8).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 27.sp, lineHeight = 34.sp, letterSpacing = (-0.55).sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 23.sp, lineHeight = 30.sp, letterSpacing = (-0.3).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 27.sp, letterSpacing = (-0.2).sp),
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
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, typography = KefsiTypography, content = content)
}
