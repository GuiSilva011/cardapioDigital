package com.example.cardapiodigital.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.cardapiodigital.R
import com.example.cardapiodigital.ui.theme.AppBlack
import com.example.cardapiodigital.ui.theme.AppGold
import com.example.cardapiodigital.ui.theme.AppMaxContentWidth
import com.example.cardapiodigital.ui.theme.AppOutline
import com.example.cardapiodigital.ui.theme.AppSurface
import com.example.cardapiodigital.ui.theme.AppWhite
import com.example.cardapiodigital.ui.theme.AppWindowSize
import com.example.cardapiodigital.ui.theme.CardapioDigitalTheme
import com.example.cardapiodigital.ui.theme.appPagePadding
import com.example.cardapiodigital.ui.theme.appWindowSize

@Composable
fun AdminHomeScreen(
    onAbrirBebidas: () -> Unit,
    onAbrirCardapios: () -> Unit,
    onVoltarMenu: () -> Unit,
    onExibirCardapio: () -> Unit,
    onAlterarPin: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBlack)
    ) {
        val windowSize = appWindowSize(maxWidth)
        val expanded = windowSize == AppWindowSize.Expanded
        val pagePadding = appPagePadding(maxWidth)

        Column(
            modifier = Modifier
                .widthIn(max = AppMaxContentWidth)
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = pagePadding, vertical = if (expanded) 36.dp else 24.dp),
            verticalArrangement = Arrangement.spacedBy(if (expanded) 32.dp else 24.dp)
        ) {
            AdminHeader(
                expanded = expanded,
                onVoltarMenu = onVoltarMenu,
                onExibirCardapio = onExibirCardapio,
                onAlterarPin = onAlterarPin
            )

            Text(
                text = "Escolha o que precisa ajustar hoje.",
                style = MaterialTheme.typography.headlineMedium,
                color = AppWhite
            )

            if (expanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    AdminActionCard(
                        title = "Bebidas",
                        description = "Cuide das fotos, descrições, categorias e disponibilidade do catálogo.",
                        imageRes = R.drawable.bg_bebidas,
                        emphasis = true,
                        onClick = onAbrirBebidas,
                        modifier = Modifier.weight(1f)
                    )
                    AdminActionCard(
                        title = "Cardápios",
                        description = "Monte a seleção de cada festa e escolha o cardápio exibido.",
                        imageRes = R.drawable.bg_cardapio,
                        emphasis = false,
                        onClick = onAbrirCardapios,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AdminActionCard(
                        title = "Bebidas",
                        description = "Cuide das fotos, descrições, categorias e disponibilidade do catálogo.",
                        imageRes = R.drawable.bg_bebidas,
                        emphasis = true,
                        onClick = onAbrirBebidas
                    )
                    AdminActionCard(
                        title = "Cardápios",
                        description = "Monte a seleção de cada festa e escolha o cardápio exibido.",
                        imageRes = R.drawable.bg_cardapio,
                        emphasis = false,
                        onClick = onAbrirCardapios
                    )
                }
            }

        }
    }
}

@Composable
private fun AdminHeader(
    expanded: Boolean,
    onVoltarMenu: () -> Unit,
    onExibirCardapio: () -> Unit,
    onAlterarPin: () -> Unit
) {
    if (expanded) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeaderText(Modifier.weight(1f))
            HeaderActions(
                onVoltarMenu = onVoltarMenu,
                onExibirCardapio = onExibirCardapio,
                onAlterarPin = onAlterarPin,
                modifier = Modifier.width(450.dp)
            )
        }
    } else {
        Column(
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            HeaderText()
            HeaderActions(
                onVoltarMenu = onVoltarMenu,
                onExibirCardapio = onExibirCardapio,
                onAlterarPin = onAlterarPin,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun HeaderText(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = 3.dp, height = 64.dp)
                .background(AppGold)
        )
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                text = "Painel administrativo",
                style = MaterialTheme.typography.bodyMedium,
                color = AppGold
            )
            Text(
                text = "Gerenciamento",
                style = MaterialTheme.typography.headlineLarge,
                color = AppWhite
            )
        }
    }
}

@Composable
private fun HeaderActions(
    onVoltarMenu: () -> Unit,
    onExibirCardapio: () -> Unit,
    onAlterarPin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onVoltarMenu) {
            Icon(painterResource(R.drawable.arrow_back), "Voltar ao menu", Modifier.size(24.dp), tint = AppGold)
        }
        IconButton(onClick = onAlterarPin) {
            Icon(
                painter = painterResource(R.drawable.pin),
                contentDescription = "Alterar PIN",
                modifier = Modifier.size(24.dp),
                tint = AppGold
            )
        }
        Button(
            onClick = onExibirCardapio,
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppGold,
                contentColor = AppBlack
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Ver cardápio")
        }
    }
}

@Composable
private fun AdminActionCard(
    title: String,
    description: String,
    imageRes: Int,
    emphasis: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 280.dp, max = 280.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(
            topStart = if (emphasis) 3.dp else 18.dp,
            topEnd = 18.dp,
            bottomEnd = 18.dp,
            bottomStart = 18.dp
        ),
        colors = CardDefaults.cardColors(containerColor = AppSurface),
        border = BorderStroke(1.dp, if (emphasis) AppGold else AppOutline)
    ) {
        Box(Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(imageRes),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                AppBlack.copy(alpha = 0.97f),
                                AppBlack.copy(alpha = 0.82f),
                                AppBlack.copy(alpha = if (emphasis) 0.28f else 0.52f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = AppGold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppWhite.copy(alpha = 0.82f),
                    modifier = Modifier
                        .padding(top = 8.dp, bottom = 18.dp)
                        .fillMaxWidth(0.72f)
                )
                Text(
                    text = "Abrir ${title.lowercase()}",
                    style = MaterialTheme.typography.labelLarge,
                    color = AppGold
                )
            }
        }
    }
}

@Preview(name = "Painel administrativo - telefone", widthDp = 360, heightDp = 800)
@Composable
private fun AdminHomePhonePreview() {
    CardapioDigitalTheme {
        AdminHomeScreen({}, {}, {}, {}, {})
    }
}

@Preview(name = "Painel administrativo - paisagem", widthDp = 1280, heightDp = 800)
@Composable
private fun AdminHomeLandscapePreview() {
    CardapioDigitalTheme {
        AdminHomeScreen({}, {}, {}, {}, {})
    }
}

@Preview(name = "Painel administrativo - retrato", widthDp = 800, heightDp = 1280)
@Composable
private fun AdminHomePortraitPreview() {
    CardapioDigitalTheme {
        AdminHomeScreen({}, {}, {}, {}, {})
    }
}
