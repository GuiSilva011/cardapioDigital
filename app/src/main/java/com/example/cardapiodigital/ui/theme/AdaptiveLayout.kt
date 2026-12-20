package com.example.cardapiodigital.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class AppWindowSize {
    Compact,
    Medium,
    Expanded
}

fun appWindowSize(width: Dp): AppWindowSize = when {
    width < 600.dp -> AppWindowSize.Compact
    width < 840.dp -> AppWindowSize.Medium
    else -> AppWindowSize.Expanded
}

fun appPagePadding(width: Dp): Dp = when (appWindowSize(width)) {
    // Margens recomendadas pelo Material 3 para cada classe de janela.
    AppWindowSize.Compact -> 16.dp
    AppWindowSize.Medium -> 24.dp
    AppWindowSize.Expanded -> 24.dp
}

val AppMaxContentWidth = 1320.dp
