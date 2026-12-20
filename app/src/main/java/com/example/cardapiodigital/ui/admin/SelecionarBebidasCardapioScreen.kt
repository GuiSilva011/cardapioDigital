package com.example.cardapiodigital.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.cardapiodigital.R
import com.example.cardapiodigital.data.entity.BebidaEntity
import com.example.cardapiodigital.data.entity.CategoriaBebida
import com.example.cardapiodigital.ui.theme.AppMaxContentWidth
import com.example.cardapiodigital.ui.theme.appPagePadding
import com.example.cardapiodigital.viewmodel.CardapioViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelecionarBebidasCardapioScreen(
    cardapioId: Long,
    nomeCardapio: String,
    viewModel: CardapioViewModel,
    onVoltar: () -> Unit
) {
    val bebidas by viewModel.bebidasDisponiveis.collectAsStateWithLifecycle()
    val categoriasSelecionadas by viewModel.categoriasSelecionadas.collectAsStateWithLifecycle()
    val bebidasExcluidas by viewModel.bebidasExcluidas.collectAsStateWithLifecycle()
    var busca by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(cardapioId) {
        viewModel.carregarConfiguracaoCardapio(cardapioId)
    }

    // Cálculos derivados só são refeitos quando as entradas mudam.
    val quantidadePorCategoria = remember(bebidas) {
        bebidas.groupingBy { it.categoria }.eachCount()
    }
    val bebidasDasCategorias = remember(bebidas, categoriasSelecionadas) {
        bebidas.filter { it.categoria in categoriasSelecionadas }
    }
    val bebidasFiltradas = remember(bebidasDasCategorias, busca) {
        bebidasDasCategorias.filter {
            busca.isBlank() ||
                it.nome.contains(busca, ignoreCase = true) ||
                it.descricao.contains(busca, ignoreCase = true)
        }
    }
    val quantidadeVisiveis = remember(bebidasDasCategorias, bebidasExcluidas) {
        bebidasDasCategorias.count { it.id !in bebidasExcluidas }
    }

    fun cancelar() {
        viewModel.limparConfiguracaoCardapio()
        onVoltar()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = ::cancelar) {
                        Icon(
                            painter = painterResource(R.drawable.arrow_back),
                            contentDescription = "Voltar",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                title = {
                    Column {
                        Text("Montar cardápio")
                        Text(
                            text = nomeCardapio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            )
        },
        bottomBar = {
            BottomAppBar {
                Text(
                    text = "${categoriasSelecionadas.size} categorias • $quantidadeVisiveis bebidas visíveis",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                TextButton(onClick = ::cancelar) { Text("Cancelar") }
                Button(
                    onClick = {
                        viewModel.salvarConfiguracaoCardapio(cardapioId) {
                            viewModel.limparConfiguracaoCardapio()
                            onVoltar()
                        }
                    },
                    modifier = Modifier.padding(start = 8.dp, end = 16.dp)
                ) {
                    Text("Salvar")
                }
            }
        }
    ) { paddingValues ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 280.dp),
                modifier = Modifier
                    .widthIn(max = AppMaxContentWidth)
                    .fillMaxSize()
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(
                    horizontal = appPagePadding(maxWidth),
                    vertical = 16.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }, contentType = TipoTexto) {
                    Text(
                        text = "Escolha categorias e ajuste as bebidas que serão mostradas.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                item(span = { GridItemSpan(maxLineSpan) }, contentType = TipoTexto) {
                    TituloSecao("Categorias")
                }

                items(
                    CategoriaBebida.entries,
                    key = { it.name },
                    contentType = { TipoCategoria }
                ) { categoria ->
                    CategoriaSelecaoCard(
                        categoria = categoria,
                        selecionada = categoria.name in categoriasSelecionadas,
                        quantidadeBebidas = quantidadePorCategoria[categoria.name] ?: 0,
                        onAlterarSelecao = {
                            viewModel.alterarSelecaoCategoria(
                                categoria = categoria.name,
                                selecionada = categoria.name !in categoriasSelecionadas
                            )
                        }
                    )
                }

                item(span = { GridItemSpan(maxLineSpan) }, contentType = TipoBusca) {
                    Column(
                        modifier = Modifier.padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TituloSecao("Bebidas selecionadas", Modifier.weight(1f))
                            Text(
                                text = "$quantidadeVisiveis de ${bebidasDasCategorias.size} visíveis",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedTextField(
                            value = busca,
                            onValueChange = { busca = it },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.search),
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            label = { Text("Buscar bebida") },
                            placeholder = { Text("Nome ou descrição") },
                            singleLine = true
                        )
                    }
                }

                if (categoriasSelecionadas.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }, contentType = TipoTexto) {
                        EstadoVazioSelecao(
                            "Nenhuma categoria selecionada",
                            "Selecione uma categoria para configurar as bebidas desta festa."
                        )
                    }
                } else if (bebidasFiltradas.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }, contentType = TipoTexto) {
                        EstadoVazioSelecao(
                            "Nenhuma bebida encontrada",
                            "Ajuste a busca ou cadastre bebidas nas categorias escolhidas."
                        )
                    }
                } else {
                    items(
                        bebidasFiltradas,
                        key = { it.id },
                        contentType = { TipoBebida }
                    ) { bebida ->
                        val habilitada = bebida.id !in bebidasExcluidas
                        BebidaSelecaoCard(
                            bebida = bebida,
                            habilitadaNoCardapio = habilitada,
                            onAlterarDisponibilidade = {
                                viewModel.alterarDisponibilidadeBebida(
                                    bebidaId = bebida.id,
                                    habilitada = !habilitada
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

private const val TipoTexto = "texto"
private const val TipoBusca = "busca"
private const val TipoCategoria = "categoria"
private const val TipoBebida = "bebida"

@Composable
private fun TituloSecao(texto: String, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
    )
}

/*
 * Item de lista com caixa de seleção; a linha inteira é clicável,
 * como recomenda o Material 3.
 */
@Composable
private fun ItemSelecionavel(
    selecionado: Boolean,
    onAlterar: () -> Unit,
    headline: String,
    supporting: String,
    leading: (@Composable () -> Unit)? = null
) {
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .toggleable(
                value = selecionado,
                role = Role.Checkbox,
                onValueChange = { onAlterar() }
            )
    ) {
        ListItem(
            colors = ListItemDefaults.colors(
                containerColor = if (selecionado) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.surface
                }
            ),
            leadingContent = leading,
            headlineContent = {
                Text(headline, maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
            supportingContent = { Text(supporting) },
            trailingContent = {
                Checkbox(checked = selecionado, onCheckedChange = null)
            }
        )
    }
}

@Composable
private fun CategoriaSelecaoCard(
    categoria: CategoriaBebida,
    selecionada: Boolean,
    quantidadeBebidas: Int,
    onAlterarSelecao: () -> Unit
) {
    ItemSelecionavel(
        selecionado = selecionada,
        onAlterar = onAlterarSelecao,
        headline = categoria.titulo,
        supporting = if (quantidadeBebidas == 1) "1 bebida ativa" else "$quantidadeBebidas bebidas ativas"
    )
}

@Composable
private fun BebidaSelecaoCard(
    bebida: BebidaEntity,
    habilitadaNoCardapio: Boolean,
    onAlterarDisponibilidade: () -> Unit
) {
    ItemSelecionavel(
        selecionado = habilitadaNoCardapio,
        onAlterar = onAlterarDisponibilidade,
        headline = bebida.nome,
        supporting = CategoriaBebida.fromKey(bebida.categoria).titulo,
        leading = {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                // Sem acesso ao disco na composição: a foto do Coil cobre o texto quando existe.
                Text(
                    text = "Sem foto",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
    )
}

@Composable
private fun EstadoVazioSelecao(titulo: String, descricao: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
        Text(
            text = descricao,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
