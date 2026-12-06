package com.example.cardapiodigital.ui.cardapio

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.cardapiodigital.R
import com.example.cardapiodigital.data.entity.BebidaEntity
import com.example.cardapiodigital.data.entity.CategoriaBebida
import com.example.cardapiodigital.ui.theme.AppBlack
import com.example.cardapiodigital.ui.theme.AppGold
import com.example.cardapiodigital.ui.theme.AppGoldSoft
import com.example.cardapiodigital.ui.theme.AppMaxContentWidth
import com.example.cardapiodigital.ui.theme.AppSurface
import com.example.cardapiodigital.ui.theme.AppSurfaceVariant
import com.example.cardapiodigital.ui.theme.AppWhite
import com.example.cardapiodigital.ui.theme.AppWindowSize
import com.example.cardapiodigital.ui.theme.appPagePadding
import com.example.cardapiodigital.ui.theme.appWindowSize
import com.example.cardapiodigital.viewmodel.CardapioViewModel
import java.io.File


/*
 * =========================================================
 * PALETA EXCLUSIVA DO CARDÁPIO PÚBLICO
 * =========================================================
 *
 * Não estamos alterando o Theme.kt.
 * Portanto o painel administrativo continua intacto.
 */

private val PretoPrincipal = AppBlack
private val PretoCard = AppSurface
private val PretoSecundario = AppSurfaceVariant
private val Branco = AppWhite
private val Dourado = AppGold
private val DouradoSuave = AppGoldSoft
private val FonteTitulosCardapio = FontFamily(Font(R.font.dm_serif_display_regular))


@Composable
fun CardapioPublicoScreen(
    viewModel: CardapioViewModel,
    onVoltarMenu: () -> Unit
) {

    val cardapioAtivo by
    viewModel
        .cardapioAtivo
        .collectAsStateWithLifecycle()

    val bebidas by
    viewModel
        .bebidasCardapioAtivo
        .collectAsStateWithLifecycle()

    var bebidaSelecionadaId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    val bebidaSelecionada =
        bebidas.firstOrNull { it.id == bebidaSelecionadaId }

    BackHandler(
        enabled = bebidaSelecionadaId != null
    ) {
        bebidaSelecionadaId = null
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val espacamentoHorizontal =
            when {
                maxWidth >= 1200.dp -> 48.dp
                maxWidth >= 720.dp -> 32.dp
                else -> 20.dp
            }


        AnimatedContent(
            targetState =
                bebidaSelecionada,

            transitionSpec = {

                if (targetState != null) {

                    (
                            slideInHorizontally(
                                animationSpec = tween(320)
                            ) { largura ->
                                largura / 5
                            } +
                                    fadeIn(
                                        animationSpec = tween(
                                            durationMillis = 260,
                                            delayMillis = 40
                                        )
                                    )
                            ) togetherWith
                            (
                                    slideOutHorizontally(
                                        animationSpec = tween(220)
                                    ) { largura ->
                                        -largura / 6
                                    } +
                                            fadeOut(
                                                animationSpec = tween(180)
                                            )
                                    )

                } else {

                    (
                            slideInHorizontally(
                                animationSpec = tween(300)
                            ) { largura ->
                                -largura / 5
                            } +
                                    fadeIn(
                                        animationSpec = tween(
                                            durationMillis = 240,
                                            delayMillis = 30
                                        )
                                    )
                            ) togetherWith
                            (
                                    slideOutHorizontally(
                                        animationSpec = tween(220)
                                    ) { largura ->
                                        largura / 6
                                    } +
                                            fadeOut(
                                                animationSpec = tween(180)
                                            )
                                    )
                }
            },

            label =
                "transicao_cardapio_detalhe"
        ) { bebidaEmDetalhe ->

            if (bebidaEmDetalhe == null) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            PretoPrincipal
                        )
                ) {

                    /*
                     * CABEÇALHO
                     */
                    CardapioHeader(
                        nomeCardapio =
                            cardapioAtivo?.nome
                                ?: "Cardápio",

                        onVoltarMenu =
                            onVoltarMenu
                    )


                    /*
                     * CONTEÚDO
                     */
                    when {

                        cardapioAtivo == null -> {

                            EstadoVazio(
                                titulo =
                                    "Nenhum cardápio ativo",

                                descricao =
                                    "Selecione um cardápio no painel administrativo."
                            )
                        }


                        bebidas.isEmpty() -> {

                            EstadoVazio(
                                titulo =
                                    "Cardápio em preparação",

                                descricao =
                                    "As bebidas deste cardápio ainda não foram adicionadas."
                            )
                        }


                        else -> {

                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 260.dp),

                                modifier = Modifier
                                    .widthIn(max = AppMaxContentWidth)
                                    .fillMaxSize()
                                    .align(Alignment.CenterHorizontally),

                                contentPadding =
                                    PaddingValues(
                                        start =
                                            espacamentoHorizontal,

                                        end =
                                            espacamentoHorizontal,

                                        top = 18.dp,
                                        bottom = 48.dp
                                    ),

                                horizontalArrangement =
                                    Arrangement.spacedBy(
                                        22.dp
                                    ),

                                verticalArrangement =
                                    Arrangement.spacedBy(
                                        26.dp
                                    )
                            ) {

                                val bebidasPorCategoria = bebidas.groupBy { it.categoria }
                                val categoriasVisiveis = CategoriaBebida.entries.filter {
                                    it.name in bebidasPorCategoria
                                }

                                categoriasVisiveis.forEach { categoria ->
                                    item(
                                        key = "categoria_${categoria.name}",
                                        span = { GridItemSpan(maxLineSpan) }
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 12.dp, bottom = 2.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(
                                                text = categoria.titulo,
                                                color = Dourado,
                                                style = MaterialTheme.typography.headlineMedium,
                                                fontFamily = FonteTitulosCardapio,
                                                textAlign = TextAlign.Center
                                            )
                                            Box(
                                                Modifier
                                                    .size(width = 112.dp, height = 2.dp)
                                                    .background(DouradoSuave)
                                            )
                                        }
                                    }

                                    items(
                                        items = bebidasPorCategoria.getValue(categoria.name),
                                        key = { bebida -> bebida.id }
                                    ) { bebida ->
                                        BebidaCard(
                                            bebida = bebida,
                                            onClick = {
                                                if (bebidaSelecionadaId == null) {
                                                    bebidaSelecionadaId = bebida.id
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

            } else {

                DetalheBebidaScreen(
                    bebida = bebidaEmDetalhe,

                    onVoltar = {
                        bebidaSelecionadaId = null
                    }
                )
            }
        }
    }
}


@Composable
private fun CardapioHeader(
    nomeCardapio: String,
    onVoltarMenu: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .background(PretoPrincipal)
    ) {
        val windowSize = appWindowSize(maxWidth)
        val compact = windowSize == AppWindowSize.Compact

        Column(
            modifier = Modifier
                .widthIn(max = AppMaxContentWidth)
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(
                    horizontal = appPagePadding(maxWidth),
                    vertical = if (compact) 20.dp else 30.dp
                ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = nomeCardapio,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 48.dp),
                    style = MaterialTheme.typography.headlineLarge,
                    fontFamily = FonteTitulosCardapio,
                    color = Dourado,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                VoltarMenu(onVoltarMenu)
            }

            Box(
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(width = 240.dp, height = 2.dp)
                    .background(Dourado)
            )
        }
    }
}

@Composable
private fun BebidaCard(
    bebida: BebidaEntity,
    onClick: () -> Unit
) {

    val interactionSource =
        remember {
            MutableInteractionSource()
        }

    val pressionado by
    interactionSource
        .collectIsPressedAsState()

    val escala by
    animateFloatAsState(
        targetValue =
            if (pressionado) {
                0.97f
            } else {
                1f
            },

        animationSpec =
            tween(120),

        label =
            "pressionar_card_bebida"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(escala)
            .clickable(
                interactionSource =
                    interactionSource,

                indication =
                    null,

                onClick = onClick
            ),

        shape = RoundedCornerShape(
            topStart = 3.dp,
            topEnd = 16.dp,
            bottomEnd = 16.dp,
            bottomStart = 16.dp
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = if (pressionado) 3.dp else 8.dp
        ),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    PretoCard
            ),

        border =
            BorderStroke(
                width = 1.dp,
                color =
                    Color(
                        0xFF252525
                    )
            )
    ) {

        Column {

            /*
             * IMAGEM
             */
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(
                        1.18f
                    )
                    .background(
                        PretoSecundario
                    ),

                contentAlignment =
                    Alignment.Center
            ) {

                ImagemBebida(
                    bebida = bebida,
                    modifier = Modifier.fillMaxSize()
                )


                /*
                 * DETALHE DOURADO
                 * ABAIXO DA FOTO
                 */
                Box(
                    modifier = Modifier
                        .align(
                            Alignment.BottomStart
                        )
                        .fillMaxWidth()
                        .height(
                            2.dp
                        )
                        .background(
                            DouradoSuave
                        )
                )
            }


            /*
             * CONTEÚDO
             */
            Column(
                modifier =
                    Modifier.padding(
                        start = 20.dp,
                        end = 20.dp,
                        top = 20.dp,
                        bottom = 22.dp
                    )
            ) {

                Text(
                    text =
                        bebida.nome,

                    fontSize = 22.sp,

                    lineHeight = 28.sp,

                    fontWeight =
                        FontWeight.SemiBold,

                    color = Dourado,

                    maxLines = 2,

                    overflow =
                        TextOverflow.Ellipsis
                )


            }
        }
    }
}


@Composable
private fun DetalheBebidaScreen(
    bebida: BebidaEntity,
    onVoltar: () -> Unit
) {

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                PretoPrincipal
            )
    ) {

        val layoutLargo =
            maxWidth >= 900.dp && maxWidth > maxHeight
        val alturaMaximaFoto = maxOf(320.dp, maxHeight * 0.55f)


        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = if (maxWidth >= 720.dp) 32.dp else 20.dp,
                    end = if (maxWidth >= 720.dp) 32.dp else 20.dp,
                    top = 20.dp,
                    bottom = 18.dp
                )
        ) {

            OutlinedIconButton(
                onClick = onVoltar,
                border = BorderStroke(1.dp, DouradoSuave.copy(alpha = 0.45f)),
                colors = IconButtonDefaults.outlinedIconButtonColors(contentColor = Dourado)
            ) {
                Icon(
                    painter = painterResource(R.drawable.arrow_back),
                    contentDescription = "Voltar ao cardápio",
                    modifier = Modifier.size(22.dp)
                )
            }


            Spacer(
                modifier =
                    Modifier.height(20.dp)
            )


            if (layoutLargo) {

                Row(
                    modifier =
                        Modifier.fillMaxSize(),

                    horizontalArrangement =
                        Arrangement.spacedBy(36.dp)
                ) {

                    FotoDetalheBebida(
                        bebida = bebida,
                        modifier = Modifier.weight(0.42f).fillMaxHeight()
                    )


                    Column(
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight()
                            .verticalScroll(
                                rememberScrollState()
                            )
                            .padding(
                                top = 16.dp,
                                bottom = 12.dp
                            ),

                        verticalArrangement =
                            Arrangement.Top
                    ) {

                        TituloBebida(
                            nome = bebida.nome
                        )


                        Spacer(
                            modifier =
                                Modifier.height(28.dp)
                        )


                        DescricaoBebidaCard(
                            bebida = bebida
                        )
                    }
                }

            } else {

                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(
                                rememberScrollState()
                            )
                ) {

                    TituloBebida(
                        nome = bebida.nome
                    )


                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )


                    FotoDetalheBebida(
                        bebida = bebida,
                        modifier = Modifier.fillMaxWidth().heightIn(max = alturaMaximaFoto)
                    )


                    Spacer(
                        modifier =
                            Modifier.height(18.dp)
                    )


                    DescricaoBebidaCard(
                        bebida = bebida
                    )

                    Spacer(
                        modifier =
                            Modifier.height(24.dp)
                    )
                }
            }
        }
    }
}


@Composable
private fun TituloBebida(
    nome: String
) {

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .wrapContentWidth(Alignment.CenterHorizontally)
                .width(IntrinsicSize.Max)
    ) {

        Text(
            text =
                nome,

            fontSize = 36.sp,

            lineHeight = 43.sp,

            modifier = Modifier.fillMaxWidth(),

            textAlign = TextAlign.Center,

            fontFamily = FonteTitulosCardapio,

            color =
                Dourado,

            maxLines = 2,

            overflow =
                TextOverflow.Ellipsis
        )


        Spacer(
            modifier =
                Modifier.height(12.dp)
        )


        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    DouradoSuave
                )
        )
    }
}


@Composable
private fun DescricaoBebidaCard(
    bebida: BebidaEntity
) {

    Card(
        modifier =
            Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(14.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    PretoCard
            ),

        border =
            BorderStroke(
                width = 1.dp,
                color = DouradoSuave.copy(alpha = 0.55f)
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 20.dp,
                    vertical = 18.dp
                )
        ) {

            Text(
                text =
                    "DESCRIÇÃO DA BEBIDA",

                fontSize = 15.sp,

                letterSpacing = 1.sp,

                fontWeight =
                    FontWeight.Bold,

                color =
                    Dourado
            )


            Spacer(
                modifier =
                    Modifier.height(9.dp)
            )


            Text(
                text =
                    bebida.descricao
                        .ifBlank {
                            "Sem descrição cadastrada."
                        },

                fontSize = 17.sp,

                lineHeight = 25.sp,

                color =
                    Branco
            )
        }
    }
}


@Composable
private fun ImagemBebida(bebida: BebidaEntity, modifier: Modifier = Modifier) {
    val arquivo = bebida.arquivoDaFoto()
    Box(
        modifier = modifier.background(PretoSecundario),
        contentAlignment = Alignment.Center
    ) {
        if (arquivo == null) {
            SemFoto()
        } else {
            AsyncImage(
                model = arquivo,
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
    val arquivo = bebida.arquivoDaFoto()
    var fotoAberta by rememberSaveable(bebida.id, bebida.imagemPath) { mutableStateOf(false) }
    var proporcao by remember(arquivo) { mutableStateOf<Float?>(null) }
    var erroAoCarregar by remember(arquivo) { mutableStateOf(false) }
    val ampliar = stringResource(R.string.ampliar_foto_bebida)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (arquivo == null || erroAoCarregar) {
            Box(
                modifier = Modifier
                    .background(PretoSecundario, RoundedCornerShape(12.dp))
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                SemFoto()
            }
        } else {
            val fotoCarregada = proporcao != null
            Box(
                modifier = Modifier
                    .aspectRatio(proporcao ?: 1f)
                    .clip(RoundedCornerShape(18.dp))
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
                    Text(
                        text = ampliar,
                        color = Branco,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .background(PretoPrincipal.copy(alpha = 0.88f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }

    if (arquivo != null && !erroAoCarregar && fotoAberta) {
        FotoBebidaAmpliada(arquivo, bebida.nome) { fotoAberta = false }
    }
}

private const val ZoomMaximoFoto = 4f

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
                .background(PretoPrincipal)
        ) {
            TextButton(
                onClick = onFechar,
                modifier = Modifier.align(Alignment.End).padding(horizontal = 12.dp)
            ) {
                Text(stringResource(R.string.fechar_foto_bebida), color = Dourado)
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

    Column(
        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Text(
            text = "SEM IMAGEM",

            fontSize = 11.sp,

            letterSpacing =
                1.5.sp,

            fontWeight =
                FontWeight.Medium,

            color = Branco
        )
    }
}


@Composable
private fun EstadoVazio(
    titulo: String,
    descricao: String
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                PretoPrincipal
            ),

        contentAlignment =
            Alignment.Center
    ) {

        Column(
            horizontalAlignment =
                Alignment.CenterHorizontally,

            modifier =
                Modifier.padding(
                    48.dp
                )
        ) {

            /*
             * DETALHE
             */
            Box(
                modifier = Modifier
                    .fillMaxWidth(
                        0.08f
                    )
                    .height(
                        2.dp
                    )
                    .background(
                        Dourado
                    )
            )


            Spacer(
                modifier =
                    Modifier.height(
                        22.dp
                    )
            )


            Text(
                text =
                    titulo,

                fontSize = 27.sp,

                fontWeight =
                    FontWeight.SemiBold,

                color = Dourado,

                textAlign =
                    TextAlign.Center
            )


            Spacer(
                modifier =
                    Modifier.height(
                        10.dp
                    )
            )


            Text(
                text =
                    descricao,

                fontSize = 16.sp,

                lineHeight = 23.sp,

                color = Branco,

                textAlign =
                    TextAlign.Center
            )
        }
    }
}


@Composable
private fun VoltarMenu(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(painterResource(R.drawable.arrow_back), "Voltar ao menu", Modifier.size(24.dp), tint = Dourado)
    }
}
