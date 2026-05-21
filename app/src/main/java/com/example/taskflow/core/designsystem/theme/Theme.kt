package com.example.taskflow.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF2758D6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE6FF),
    onPrimaryContainer = Color(0xFF091848),
    secondary = Color(0xFF0F766E),
    onSecondary = Color.White,
    tertiary = Color(0xFF9A3412),
    background = Color(0xFFF3F7FC),
    onBackground = Color(0xFF17212B),
    surface = Color.White,
    onSurface = Color(0xFF17212B),
    surfaceVariant = Color(0xFFE8EEF7),
    onSurfaceVariant = Color(0xFF5A6472),
    error = Color(0xFFB3261E)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9FB8FF),
    onPrimary = Color(0xFF0D1D53),
    secondary = Color(0xFF7EE0D6),
    tertiary = Color(0xFFFFB69B),
    background = Color(0xFF111823),
    onBackground = Color(0xFFE8EEF7),
    surface = Color(0xFF182230),
    onSurface = Color(0xFFE8EEF7),
    surfaceVariant = Color(0xFF243041),
    onSurfaceVariant = Color(0xFFC2C9D6),
    error = Color(0xFFFFB4AB)
)

@Composable
fun TaskFlowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors: ColorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = TaskFlowTypography,
        content = content
    )
}
