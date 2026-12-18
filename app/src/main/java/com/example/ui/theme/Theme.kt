package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp

private val CyberDarkColorScheme = darkColorScheme(
    primary = CyberCyan,
    onPrimary = CyberObsidian,
    primaryContainer = CyberCyanDark,
    onPrimaryContainer = CyberTextPrimary,
    secondary = CyberEmerald,
    onSecondary = CyberObsidian,
    secondaryContainer = CyberEmeraldDark,
    onSecondaryContainer = CyberTextPrimary,
    tertiary = CyberViolet,
    onTertiary = CyberTextPrimary,
    background = CyberObsidian,
    onBackground = CyberTextPrimary,
    surface = CyberMidnight,
    onSurface = CyberTextPrimary,
    surfaceVariant = CyberSurface,
    onSurfaceVariant = CyberTextSecondary,
    surfaceContainerLow = CyberMidnight,
    surfaceContainer = CyberSurface,
    surfaceContainerHigh = CyberSurfaceHigh,
    outline = CyberBorder,
    outlineVariant = CyberBorder.copy(alpha = 0.5f),
    error = CyberCrimson,
    onError = CyberTextPrimary,
    errorContainer = CyberCrimsonDark,
    onErrorContainer = CyberTextPrimary
)

val CyberShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CyberSentryTheme(
    isPolish: Boolean = false,
    content: @Composable () -> Unit
) {
    val typography = remember(isPolish) { cyberTypography(isPolish) }
    MaterialTheme(
        colorScheme = CyberDarkColorScheme,
        typography = typography,
        shapes = CyberShapes,
        content = content
    )
}
