package com.vinit.eesto.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ColorSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF18203D)

private val EestoColorScheme = darkColorScheme(
    primary = GoldAccent,
    onPrimary = ObsidianBg,
    secondary = CyanGlow,
    onSecondary = ObsidianBg,
    tertiary = EmeraldGlow,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = MidnightSurface,
    onSurface = TextPrimary,
    surfaceVariant = ColorSurfaceVariant,
    onSurfaceVariant = TextSecondary
)

@Composable
fun EestoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EestoColorScheme,
        typography = Typography,
        content = content
    )
}
