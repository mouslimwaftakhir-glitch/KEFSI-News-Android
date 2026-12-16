package com.kefsi.news.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Forest = Color(0xFF1D6B49)
private val Mint = Color(0xFFB6DCC4)
private val Ink = Color(0xFF18251E)
private val LightBg = Color(0xFFF5F7F5)
private val DarkBg = Color(0xFF101713)
private val DarkSurface = Color(0xFF19231D)

private val LightColors = lightColorScheme(
    primary = Forest, onPrimary = Color.White, primaryContainer = Color(0xFFDCEFE2), onPrimaryContainer = Color(0xFF123D29),
    secondary = Color(0xFF587464), background = LightBg, surface = Color.White, surfaceVariant = Color(0xFFE9EFEA),
    onBackground = Ink, onSurface = Ink, outline = Color(0xFFDCE4DE)
)
private val DarkColors = darkColorScheme(
    primary = Mint, onPrimary = Color(0xFF173B29), primaryContainer = Color(0xFF244A35), onPrimaryContainer = Color(0xFFD8F1E0),
    secondary = Color(0xFFA9C9B4), background = DarkBg, surface = DarkSurface, surfaceVariant = Color(0xFF26332B),
    onBackground = Color(0xFFE8F0EA), onSurface = Color(0xFFE8F0EA), outline = Color(0xFF35463B)
)

@Composable
fun KefsiNewsTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, typography = androidx.compose.material3.Typography(), content = content)
}
