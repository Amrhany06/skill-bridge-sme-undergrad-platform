package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = DarkAccent,
    onPrimary = Color.White,
    background = DarkBackground,
    onBackground = DarkPrimaryText,
    surface = DarkCardBg,
    onSurface = DarkPrimaryText,
    surfaceVariant = DarkSecondaryBg,
    onSurfaceVariant = DarkSecondaryText,
    outline = DarkBorder,
    error = DarkError,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = LightAccent,
    onPrimary = Color.White,
    background = LightBackground,
    onBackground = LightPrimaryText,
    surface = Color.White,
    onSurface = LightPrimaryText,
    surfaceVariant = LightSecondaryBg,
    onSurfaceVariant = LightSecondaryText,
    outline = LightBorder,
    error = LightError,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
