package com.example.cardapiodigital.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AppColorScheme = darkColorScheme(
    primary = AppGold,
    onPrimary = AppBlack,
    primaryContainer = AppSurfaceVariant,
    onPrimaryContainer = AppChampagne,
    secondary = AppChampagne,
    onSecondary = AppBlack,
    tertiary = AppSuccess,
    onTertiary = AppBlack,
    background = AppBlack,
    onBackground = AppWhite,
    surface = AppSurface,
    onSurface = AppWhite,
    surfaceVariant = AppSurfaceVariant,
    onSurfaceVariant = AppChampagne,
    error = AppError,
    onError = AppBlack,
    outline = AppOutline,
    outlineVariant = AppSurfaceVariant
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun CardapioDigitalTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
