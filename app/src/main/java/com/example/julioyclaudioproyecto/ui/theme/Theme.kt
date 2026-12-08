package com.example.julioyclaudioproyecto.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Navy,
    onPrimary = Color.White,
    primaryContainer = NavyContainer,
    onPrimaryContainer = NavyDark,
    secondary = Teal,
    onSecondary = Color.White,
    secondaryContainer = TealContainer,
    onSecondaryContainer = Color(0xFF00201C),
    tertiary = Orange,
    onTertiary = Color.White,
    tertiaryContainer = OrangeContainer,
    onTertiaryContainer = Color(0xFF331200),
    background = SurfaceLight,
    surface = SurfaceLight
)

private val DarkColors = darkColorScheme(
    primary = NavyLight,
    onPrimary = NavyDark,
    primaryContainer = Navy,
    onPrimaryContainer = NavyContainer,
    secondary = TealLight,
    secondaryContainer = Color(0xFF005047),
    tertiary = OrangeLight,
    tertiaryContainer = Color(0xFF7A3A00),
    background = SurfaceDark,
    surface = SurfaceDark
)

/**
 * Tema Material 3 con los colores propios de la app.
 * No se usan los colores dinámicos del sistema para mantener la identidad visual del equipo.
 */
@Composable
fun JulioyClaudioProyectoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
