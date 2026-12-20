package com.example.cardapiodigital.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/*
 * Esquema Material 3 com a paleta original do app (preto, dourado e champanhe).
 * O app é sempre escuro: essa é a estética da carta de bebidas.
 *
 * background = preto da página; surface = cards e barras;
 * surfaceContainer* = níveis de elevação (diálogos, menus, cards preenchidos).
 */
private val AppColorScheme = darkColorScheme(
    primary = AppGold,
    onPrimary = AppBlack,
    primaryContainer = AppSurfaceVariant,
    onPrimaryContainer = AppChampagne,
    inversePrimary = AppGoldSoft,
    secondary = AppChampagne,
    onSecondary = AppBlack,
    secondaryContainer = AppSecondaryContainer,
    onSecondaryContainer = AppChampagne,
    tertiary = AppSuccess,
    onTertiary = AppBlack,
    tertiaryContainer = AppSuccessContainer,
    onTertiaryContainer = AppSuccessOnContainer,
    background = AppBlack,
    onBackground = AppWhite,
    surface = AppSurface,
    onSurface = AppWhite,
    surfaceVariant = AppSurfaceVariant,
    onSurfaceVariant = AppChampagne,
    surfaceTint = AppGold,
    inverseSurface = AppWhite,
    inverseOnSurface = AppSurface,
    error = AppError,
    onError = AppBlack,
    errorContainer = AppErrorContainer,
    onErrorContainer = AppErrorOnContainer,
    outline = AppOutline,
    outlineVariant = AppSurfaceVariant,
    scrim = Color.Black,
    surfaceDim = AppBlack,
    surfaceBright = AppSurfaceBright,
    surfaceContainerLowest = AppSurfaceLowest,
    surfaceContainerLow = AppSurface,
    surfaceContainer = AppSurfaceContainer,
    surfaceContainerHigh = AppSurfaceHigh,
    surfaceContainerHighest = AppSurfaceVariant,
)

@Composable
fun CardapioDigitalTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = Typography,
        content = content
    )
}