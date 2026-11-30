package com.datara.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DataraColorScheme = lightColorScheme(
    primary = DataraBlue,
    onPrimary = Color.White,
    primaryContainer = DataraBlueLight,
    onPrimaryContainer = DataraInk,
    secondary = DataraSecondary,
    onSecondary = Color.White,
    background = DataraBackground,
    onBackground = DataraInk,
    surface = DataraSurface,
    onSurface = DataraInk,
    surfaceVariant = DataraBlueLight,
    onSurfaceVariant = DataraMuted,
    outline = DataraOutline,
    error = Color(0xFFB3261E),
    onError = Color.White
)

@Composable
fun DataraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DataraColorScheme,
        typography = DataraTypography,
        content = content
    )
}
