package com.sergio.myboxingapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Siempre oscuro y sin colores dinámicos (Material You): la app usa sus propios colores
 * aunque el móvil esté en modo claro o tenga otro fondo de pantalla.
 */
private val BoxingColors = darkColorScheme(
    primary = BoxingRed,
    onPrimary = Color.White,
    secondary = DeepBlue,
    onSecondary = Color.White,
    secondaryContainer = DeepBlue,
    onSecondaryContainer = Color.White,
    background = Night,
    onBackground = TextPrimary,
    surface = Night,
    onSurface = TextPrimary,
    surfaceVariant = NightCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = Night,
    surfaceContainerLow = NightCard,
    surfaceContainer = NightCard,
    surfaceContainerHigh = NightCard,
    surfaceContainerHighest = NightCardHigh,
    outline = Outline,
    outlineVariant = Outline,
)

@Composable
fun MyBoxingTheme(content: @Composable () -> Unit) {
    // Tipografía por defecto de Material 3 (sans-serif).
    MaterialTheme(colorScheme = BoxingColors, content = content)
}
