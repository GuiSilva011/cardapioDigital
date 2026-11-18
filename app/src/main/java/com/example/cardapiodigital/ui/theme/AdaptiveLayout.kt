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
    AppWindowSize.Compact -> 18.dp
    AppWindowSize.Medium -> 28.dp
    AppWindowSize.Expanded -> 44.dp
}

val AppMaxContentWidth = 1320.dp
