package com.hyperxtechservice.magnoservice.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Primary = Color(0xFF1B5E20)
private val PrimaryContainer = Color(0xFFA5D6A7)
private val Secondary = Color(0xFF37474F)

private val LightColors = lightColorScheme(
    primary = Primary,
    primaryContainer = PrimaryContainer,
    secondary = Secondary
)

private val DarkColors = darkColorScheme(
    primary = PrimaryContainer,
    secondary = Secondary
)

@Composable
fun MagnoServiceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = MagnoServiceTypography,
        content = content
    )
}
