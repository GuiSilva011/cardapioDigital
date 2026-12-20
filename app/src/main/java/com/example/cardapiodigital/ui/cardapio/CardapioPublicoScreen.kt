package com.example.cardapiodigital.ui.cardapio

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.cardapiodigital.R
import com.example.cardapiodigital.data.entity.BebidaEntity
import com.example.cardapiodigital.data.entity.CategoriaBebida
import com.example.cardapiodigital.data.entity.ingredientes
import com.example.cardapiodigital.ui.theme.AppMaxContentWidth
import com.example.cardapiodigital.ui.theme.appPagePadding
import com.example.cardapiodigital.viewmodel.CardapioViewModel
import java.io.File

@Composable
fun CardapioPublicoScreen(
    viewModel: CardapioViewModel,
    onVoltarMenu: () -> Unit
) {
    val cardapioAtivo by viewModel.cardapioAtivo.collectAsStateWithLifecycle()
    val bebidas by viewModel.bebidasCardapioAtivo.collectAsStateWithLifecycle()

    var bebidaSelecionadaId by rememberSaveable { mutableStateOf<Long?>(null) }
    val bebidaSelecionada = bebidas.firstOrNull { it.id == bebidaSelecionadaId }

    BackHandler(enabled = bebidaSelecionadaId != null) {
        bebidaSelecionadaId = null
    }

    // Transição de eixo X do Material Motion entre lista e detalhe.
    AnimatedContent(
        targetState = bebidaSelecionada,
        transitionSpec = {
            val direcao = if (targetState != null) 1 else -1
            (slideInHorizontally(tween(300)) { largura -> direcao * largura / 5 } +
                fadeIn(tween(240, delayMillis = 40))) togetherWith
                (slideOutHorizontally(tween(220)) { largura -> -direcao * largura / 6 } +
                    fadeOut(tween(180)))
        },
        label = "transicao_cardapio_detalhe"
    ) { bebidaEmDetalhe ->
        if (bebidaEmDetalhe == null) {
            ListaCardapio(
                nomeCardapio = cardapioAtivo?.nome ?: "Cardápio",
                semCardapioAtivo = cardapioAtivo == null,
                bebidas = bebidas,
                onVoltarMenu = onVoltarMenu,
                onAbrirBebida = { bebida ->
                    if (bebidaSelecionadaId == null) bebidaSelecionadaId = bebida.id
                }
            )
        } else {
            DetalheBebidaScreen(
                bebida = bebidaEmDetalhe,
                onVoltar = { bebidaSelecionadaId = null }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListaCardapio(
    nomeCardapio: String,
    semCardapioAtivo: Boolean,
    bebidas: List<BebidaEntity>,
    onVoltarMenu: () -> Unit,
    onAbrirBebida: (BebidaEntity) -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = nomeCardapio,
                        style = MaterialTheme.typography.headlineSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = { BotaoVoltar("Voltar ao menu", onVoltarMenu) }
            )
        }
    ) { paddingValues ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                semCardapioAtivo -> EstadoVazio(
                    titulo = "Nenhum cardápio ativo",
                    descricao = "Selecione um cardápio no painel administrativo."
                )

                bebidas.isEmpty() -> EstadoVazio(
                    titulo = "Cardápio em preparação",
                    descricao = "As bebidas deste cardápio ainda não foram adicionadas."
                )

                else -> {
                    // Agrupamento só é refeito quando a lista de bebidas muda.
                    val bebidasPorCategoria = remember(bebidas) { bebidas.groupBy { it.categoria } }
                    val categoriasVisiveis = remember(bebidasPorCategoria) {
                        CategoriaBebida.entries.filter { it.name in bebidasPorCategoria }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 240.dp),
                        modifier = Modifier
                            .widthIn(max = AppMaxContentWidth)
                            .fillMaxSize()
                            .align(Alignment.TopCenter),
                        contentPadding = PaddingValues(
                            start = appPagePadding(maxWidth),
                            end = appPagePadding(maxWidth),
                            top = 8.dp,
                            bottom = 32.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        categoriasVisiveis.forEach { categoria ->
                            item(
                                key = "categoria_${categoria.name}",
                                span = { GridItemSpan(maxLineSpan) },
                                contentType = "cabecalho"
                            ) {
                                Text(
                                    text = categoria.titulo,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 16.dp)
                                )
                            }

                            items(
                                items = bebidasPorCategoria.getValue(categoria.name),
                                key = { bebida -> bebida.id },
                                contentType = { "bebida" }
                            ) { bebida ->
                                BebidaCard(bebida = bebida, onClick = { onAbrirBebida(bebida) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BebidaCard(
    bebida: BebidaEntity,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        ImagemBebida(
            bebida = bebida,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.18f)
        )
        Text(
            text = bebida.nome,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetalheBebidaScreen(
    bebida: BebidaEntity,
    onVoltar: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = { BotaoVoltar("Voltar ao cardápio", onVoltar) }
            )
        }
    ) { paddingValues ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val layoutLargo = maxWidth >= 900.dp && maxWidth > maxHeight
            val alturaMaximaFoto = maxOf(320.dp, maxHeight * 0.55f)
            val margem = appPagePadding(maxWidth)

            if (layoutLargo) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = margem, end = margem, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    FotoDetalheBebida(
                        bebida = bebida,
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight()
                    )
                    Column(
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        TituloBebida(bebida.nome)
                        DescricaoBebidaCard(bebida)
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = margem, end = margem, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    TituloBebida(bebida.nome)
                    FotoDetalheBebida(
                        bebida = bebida,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = alturaMaximaFoto)
                    )
                    DescricaoBebidaCard(bebida)
                }
            }
        }
    }
}

@Composable
private fun TituloBebida(nome: String) {
    Text(
        text = nome,
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun DescricaoBebidaCard(bebida: BebidaEntity) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Ingredientes",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            val ingredientes = remember(bebida.descricao) { bebida.ingredientes() }
            if (ingredientes.isEmpty()) {
                Text(
                    text = "Sem descrição cadastrada.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                // Um ingrediente por linha, com marcador.
                ingredientes.forEach { ingrediente ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = ingrediente,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

/*
 * Foto do card sem acessar o disco durante a composição: "Sem imagem" fica
 * por baixo e a foto carregada pelo Coil o cobre quando existe.
 */
@Composable
private fun ImagemBebida(bebida: BebidaEntity, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center
    ) {
        SemFoto()
        val caminho = bebida.imagemPath
        if (!caminho.isNullOrBlank()) {
            AsyncImage(
                model = File(caminho),
                contentDescription = bebida.nome,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}

private fun BebidaEntity.arquivoDaFoto(): File? =
    imagemPath?.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.isFile }

@Composable
private fun FotoDetalheBebida(bebida: BebidaEntity, modifier: Modifier = Modifier) {
    // Verifica o arquivo uma vez por foto, não a cada recomposição.
    val arquivo = remember(bebida.imagemPath) { bebida.arquivoDaFoto() }
    var fotoAberta by rememberSaveable(bebida.id, bebida.imagemPath) { mutableStateOf(false) }
    var proporcao by remember(arquivo) { mutableStateOf<Float?>(null) }
    var erroAoCarregar by remember(arquivo) { mutableStateOf(false) }
    val ampliar = stringResource(R.string.ampliar_foto_bebida)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (arquivo == null || erroAoCarregar) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                shape = MaterialTheme.shapes.medium
            ) {
                Box(Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
                    SemFoto()
                }
            }
        } else {
            val fotoCarregada = proporcao != null
            Box(
                modifier = Modifier
                    .aspectRatio(proporcao ?: 1f)
                    .clip(MaterialTheme.shapes.large)
                    .then(
                        if (fotoCarregada) {
                            Modifier.clickable(onClickLabel = ampliar) { fotoAberta = true }
                        } else {
                            Modifier
                        }
                    )
            ) {
                AsyncImage(
                    model = arquivo,
                    contentDescription = bebida.nome,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Fit,
                    onSuccess = { estado ->
                        val imagem = estado.result.image
                        if (imagem.width > 0 && imagem.height > 0) {
                            proporcao = imagem.width.toFloat() / imagem.height
                        }
                    },
                    onError = { erroAoCarregar = true }
                )
                if (fotoCarregada) {
                    Surface(
                        color = MaterialTheme.colorScheme.inverseSurface,
                        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = ampliar,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }

    if (arquivo != null && !erroAoCarregar && fotoAberta) {
        FotoBebidaAmpliada(arquivo, bebida.nome) { fotoAberta = false }
    }
}

private const val ZoomMaximoFoto = 4f

/*
 * Visualizador de foto em tela cheia. Fundo preto, como nos visualizadores
 * de imagem do Android, para a foto ficar em destaque nos dois temas.
 */
@Composable
private fun FotoBebidaAmpliada(arquivo: File, nome: String, onFechar: () -> Unit) {
    var zoom by remember { mutableStateOf(1f) }
    var deslocamento by remember { mutableStateOf(Offset.Zero) }
    var area by remember { mutableStateOf(IntSize.Zero) }
    var proporcaoFoto by remember { mutableStateOf(1f) }

    fun ajustarZoom(fator: Float, foco: Offset = Offset.Zero, arrasto: Offset = Offset.Zero) {
        if (area.width == 0 || area.height == 0) return

        val novoZoom = (zoom * fator).coerceIn(1f, ZoomMaximoFoto)
        val larguraFoto = minOf(area.width.toFloat(), area.height * proporcaoFoto)
        val alturaFoto = larguraFoto / proporcaoFoto
        val limiteX = ((larguraFoto * novoZoom - area.width) / 2).coerceAtLeast(0f)
        val limiteY = ((alturaFoto * novoZoom - area.height) / 2).coerceAtLeast(0f)
        val novoDeslocamento = foco + (deslocamento - foco) * (novoZoom / zoom) + arrasto
        deslocamento = Offset(
            novoDeslocamento.x.coerceIn(-limiteX, limiteX),
            novoDeslocamento.y.coerceIn(-limiteY, limiteY)
        )
        zoom = novoZoom
    }

    Dialog(
        onDismissRequest = onFechar,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            TextButton(
                onClick = onFechar,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(horizontal = 12.dp)
            ) {
                Text(stringResource(R.string.fechar_foto_bebida), color = Color.White)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds()
                    .onSizeChanged {
                        area = it
                        ajustarZoom(1f)
                    }
                    .pointerInput(Unit) {
                        detectTransformGestures { centro, arrasto, fator, _ ->
                            val centroArea = Offset(size.width / 2f, size.height / 2f)
                            ajustarZoom(fator, centro - centroArea, arrasto)
                        }
                    }
            ) {
                AsyncImage(
                    model = arquivo,
                    contentDescription = nome,
                    contentScale = ContentScale.Fit,
                    onSuccess = { estado ->
                        val imagem = estado.result.image
                        if (imagem.width > 0 && imagem.height > 0) {
                            proporcaoFoto = imagem.width.toFloat() / imagem.height
                            ajustarZoom(1f)
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = zoom
                            scaleY = zoom
                            translationX = deslocamento.x
                            translationY = deslocamento.y
                        }
                )
            }
        }
    }
}

@Composable
private fun SemFoto() {
    Text(
        text = "Sem imagem",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun EstadoVazio(
    titulo: String,
    descricao: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(48.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Text(
                text = descricao,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BotaoVoltar(descricao: String, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            painter = painterResource(R.drawable.arrow_back),
            contentDescription = descricao,
            modifier = Modifier.size(24.dp)
        )
    }
}
