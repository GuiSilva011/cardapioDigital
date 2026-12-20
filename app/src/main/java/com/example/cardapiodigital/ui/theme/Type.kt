package com.example.cardapiodigital.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.example.cardapiodigital.R

/*
 * Escala tipográfica padrão do Material 3 (tamanhos, pesos e espaçamentos).
 *
 * Apenas os estilos de destaque (display e headline) usam a fonte da marca,
 * DM Serif Display, como o Material recomenda para expressar identidade.
 * Títulos, corpo e rótulos ficam na fonte do sistema (Roboto).
 */
val MarcaFontFamily = FontFamily(Font(R.font.dm_serif_display_regular))

private val Base = Typography()

val Typography = Typography(
    displayLarge = Base.displayLarge.copy(fontFamily = MarcaFontFamily),
    displayMedium = Base.displayMedium.copy(fontFamily = MarcaFontFamily),
    displaySmall = Base.displaySmall.copy(fontFamily = MarcaFontFamily),
    headlineLarge = Base.headlineLarge.copy(fontFamily = MarcaFontFamily),
    headlineMedium = Base.headlineMedium.copy(fontFamily = MarcaFontFamily),
    headlineSmall = Base.headlineSmall.copy(fontFamily = MarcaFontFamily),
)
