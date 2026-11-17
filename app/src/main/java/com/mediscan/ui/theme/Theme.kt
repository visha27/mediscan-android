package com.mediscan.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = TealPrimary,
    onPrimary = SlateBackground,
    primaryContainer = TealDark,
    onPrimaryContainer = TealLight,
    secondary = SkySecondary,
    onSecondary = TextPrimary,
    background = SlateBackground,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateBorder,
    onSurfaceVariant = TextSecondary,
    error = RedDanger,
    onError = TextPrimary
)

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = TextPrimary,
    primaryContainer = TealLight,
    onPrimaryContainer = TealDark,
    secondary = SkySecondary,
    onSecondary = TextPrimary,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightBorder,
    onSurfaceVariant = LightTextSecondary,
    error = RedDanger,
    onError = TextPrimary
)

@Composable
fun MediScanTheme(
    darkTheme: Boolean = true, // Default to sleek dark medical theme
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
