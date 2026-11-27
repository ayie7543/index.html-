package com.example.sgss360.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = Emerald500,
    onPrimary = Slate950,
    primaryContainer = Emerald950,
    onPrimaryContainer = Emerald400,
    secondary = Blue600,
    onSecondary = White,
    secondaryContainer = Slate800,
    onSecondaryContainer = Blue400,
    tertiary = Amber500,
    onTertiary = Slate950,
    background = Slate950,
    onBackground = Slate100,
    surface = Slate900,
    onSurface = Slate100,
    surfaceVariant = Slate800,
    onSurfaceVariant = Slate400,
    outline = Slate700,
    outlineVariant = Slate800,
    error = Rose500,
    onError = White
)

private val LightColorScheme = lightColorScheme(
    primary = Emerald600,
    onPrimary = White,
    primaryContainer = Emerald50,
    onPrimaryContainer = Emerald600,
    secondary = Blue600,
    onSecondary = White,
    secondaryContainer = Slate100,
    onSecondaryContainer = Blue600,
    tertiary = Amber500,
    onTertiary = Slate950,
    background = Slate100,
    onBackground = Slate900,
    surface = White,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate500,
    outline = Slate200,
    outlineVariant = Slate200,
    error = Rose600,
    onError = White
)

private val SgssShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SgssTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = SgssTypography,
        shapes = SgssShapes,
        content = content
    )
}
