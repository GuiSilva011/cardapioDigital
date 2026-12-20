package com.example.cardapiodigital.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.cardapiodigital.R
import com.example.cardapiodigital.ui.theme.AppMaxContentWidth
import com.example.cardapiodigital.ui.theme.AppWindowSize
import com.example.cardapiodigital.ui.theme.CardapioDigitalTheme
import com.example.cardapiodigital.ui.theme.appPagePadding
import com.example.cardapiodigital.ui.theme.appWindowSize

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHomeScreen(
    onAbrirBebidas: () -> Unit,
    onAbrirCardapios: () -> Unit,
    onVoltarMenu: () -> Unit,
    onExibirCardapio: () -> Unit,
    onAlterarPin: () -> Unit
) {
    // Em telas estreitas o botão "Ver cardápio" sai da barra para não espremer o título.
    val telaCompacta = LocalConfiguration.current.screenWidthDp < 600

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Gerenciamento",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVoltarMenu) {
                        Icon(
                            painter = painterResource(R.drawable.arrow_back),
                            contentDescription = "Voltar ao menu",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onAlterarPin) {
                        Icon(
                            painter = painterResource(R.drawable.pin),
                            contentDescription = "Alterar PIN",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    if (!telaCompacta) {
                        FilledTonalButton(
                            onClick = onExibirCardapio,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text("Ver cardápio")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val expanded = appWindowSize(maxWidth) == AppWindowSize.Expanded
            val pagePadding = appPagePadding(maxWidth)

            Column(
                modifier = Modifier
                    .widthIn(max = AppMaxContentWidth)
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = pagePadding, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Escolha o que precisa ajustar hoje.",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (telaCompacta) {
                    FilledTonalButton(
                        onClick = onExibirCardapio,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ver cardápio")
                    }
                }

                if (expanded) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        CardBebidas(onAbrirBebidas, Modifier.weight(1f))
                        CardCardapios(onAbrirCardapios, Modifier.weight(1f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        CardBebidas(onAbrirBebidas)
                        CardCardapios(onAbrirCardapios)
                    }
                }
            }
        }
    }
}

@Composable
private fun CardBebidas(onClick: () -> Unit, modifier: Modifier = Modifier) {
    AdminActionCard(
        title = "Bebidas",
        description = "Cuide das fotos, descrições, categorias e disponibilidade do catálogo.",
        imageRes = R.drawable.bg_bebidas,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
private fun CardCardapios(onClick: () -> Unit, modifier: Modifier = Modifier) {
    AdminActionCard(
        title = "Cardápios",
        description = "Monte a seleção de cada festa e escolha o cardápio exibido.",
        imageRes = R.drawable.bg_cardapio,
        onClick = onClick,
        modifier = modifier
    )
}

/*
 * Card Material 3 com mídia no topo, título, texto de apoio e ação.
 */
@Composable
private fun AdminActionCard(
    title: String,
    description: String,
    imageRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        ) {
            // As fotos de fundo são muito grandes; o Coil reduz para o tamanho
            // do card e decodifica fora da thread principal.
            AsyncImage(
                model = imageRes,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(
                onClick = onClick,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Abrir ${title.lowercase()}")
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
