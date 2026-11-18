package com.example.cardapiodigital.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.cardapiodigital.data.entity.BebidaEntity
import com.example.cardapiodigital.data.entity.CategoriaBebida
import com.example.cardapiodigital.ui.theme.AppBlack
import com.example.cardapiodigital.ui.theme.AppGold
import com.example.cardapiodigital.ui.theme.AppMaxContentWidth
import com.example.cardapiodigital.ui.theme.AppMuted
import com.example.cardapiodigital.ui.theme.AppOutline
import com.example.cardapiodigital.ui.theme.AppSuccess
import com.example.cardapiodigital.ui.theme.AppSurface
import com.example.cardapiodigital.ui.theme.AppSurfaceVariant
import com.example.cardapiodigital.ui.theme.AppWhite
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

    val bebidasDasCategorias = bebidas.filter { it.categoria in categoriasSelecionadas }
    val bebidasFiltradas = bebidasDasCategorias.filter {
        busca.isBlank() ||
            it.nome.contains(busca, ignoreCase = true) ||
            it.descricao.contains(busca, ignoreCase = true)
    }
    val quantidadeVisiveis = bebidasDasCategorias.count {
        it.ativo && it.id !in bebidasExcluidas
    }

    fun cancelar() {
        viewModel.limparConfiguracaoCardapio()
        onVoltar()
    }

    Scaffold(
        containerColor = AppBlack,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppBlack),
                navigationIcon = {
                    TextButton(onClick = ::cancelar) {
                        Text("Voltar", color = AppGold)
                    }
                },
                title = {
                    Text(
                        text = "Montar cardápio",
                        color = AppWhite,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            )
        },
        bottomBar = {
            BarraSalvarCardapio(
                categoriasSelecionadas = categoriasSelecionadas.size,
                bebidasVisiveis = quantidadeVisiveis,
                onCancelar = ::cancelar,
                onSalvar = {
                    viewModel.salvarConfiguracaoCardapio(cardapioId) {
                        viewModel.limparConfiguracaoCardapio()
                        onVoltar()
                    }
                }
            )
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
                    vertical = 20.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(width = 3.dp, height = 76.dp)
                                .background(AppGold)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(
                                text = nomeCardapio,
                                style = MaterialTheme.typography.headlineLarge,
                                color = AppWhite
                            )
                            Text(
                                text = "Escolha categorias e ajuste as bebidas que serão mostradas.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AppWhite.copy(alpha = 0.68f)
                            )
                        }
                    }
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = "Categorias",
                        style = MaterialTheme.typography.titleLarge,
                        color = AppGold
                    )
                }

                items(CategoriaBebida.entries, key = { it.name }) { categoria ->
                    CategoriaSelecaoCard(
                        categoria = categoria,
                        selecionada = categoria.name in categoriasSelecionadas,
                        quantidadeBebidas = bebidas.count {
                            it.categoria == categoria.name && it.ativo
                        },
                        onAlterarSelecao = {
                            viewModel.alterarSelecaoCategoria(
                                categoria = categoria.name,
                                selecionada = categoria.name !in categoriasSelecionadas
                            )
                        }
                    )
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        HorizontalDivider(color = AppOutline)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = "Bebidas selecionadas",
                                style = MaterialTheme.typography.titleLarge,
                                color = AppGold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${quantidadeVisiveis} de ${bebidasDasCategorias.size} visíveis",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AppSuccess
                            )
                        }
                        OutlinedTextField(
                            value = busca,
                            onValueChange = { busca = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Buscar bebida") },
                            placeholder = { Text("Nome ou descrição") },
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                if (categoriasSelecionadas.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EstadoVazioSelecao(
                            "Nenhuma categoria selecionada",
                            "Selecione uma categoria para configurar as bebidas desta festa."
                        )
                    }
                } else if (bebidasFiltradas.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EstadoVazioSelecao(
                            "Nenhuma bebida encontrada",
                            "Ajuste a busca ou cadastre bebidas nas categorias escolhidas."
                        )
                    }
                } else {
                    items(bebidasFiltradas, key = { it.id }) { bebida ->
                        val habilitada = bebida.ativo && bebida.id !in bebidasExcluidas
                        BebidaSelecaoCard(
                            bebida = bebida,
                            habilitadaNoCardapio = habilitada,
                            onAlterarDisponibilidade = {
                                if (bebida.ativo) {
                                    viewModel.alterarDisponibilidadeBebida(
                                        bebidaId = bebida.id,
                                        habilitada = !habilitada
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoriaSelecaoCard(
    categoria: CategoriaBebida,
    selecionada: Boolean,
    quantidadeBebidas: Int,
    onAlterarSelecao: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onAlterarSelecao),
        colors = CardDefaults.cardColors(
            containerColor = if (selecionada) AppSuccess.copy(alpha = 0.10f) else AppSurface
        ),
        border = BorderStroke(1.dp, if (selecionada) AppSuccess else AppOutline),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = selecionada,
                onCheckedChange = { onAlterarSelecao() }
            )
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = categoria.titulo,
                    color = AppWhite,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${quantidadeBebidas} bebidas ativas",
                    color = AppMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text(
                text = if (selecionada) "Incluída" else "Adicionar",
                color = if (selecionada) AppSuccess else AppMuted,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun BebidaSelecaoCard(
    bebida: BebidaEntity,
    habilitadaNoCardapio: Boolean,
    onAlterarDisponibilidade: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = bebida.ativo, onClick = onAlterarDisponibilidade),
        colors = CardDefaults.cardColors(containerColor = AppSurface),
        border = BorderStroke(1.dp, if (habilitadaNoCardapio) AppGold else AppOutline),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(AppSurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                val arquivo = bebida.imagemPath?.let(::File)
                if (arquivo?.exists() == true) {
                    AsyncImage(
                        model = arquivo,
                        contentDescription = bebida.nome,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text("Sem foto", style = MaterialTheme.typography.labelMedium, color = AppMuted)
                }
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = bebida.nome,
                    color = AppWhite,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = CategoriaBebida.fromKey(bebida.categoria).titulo,
                    color = AppMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
                if (!bebida.ativo) {
                    Text("Inativa no catálogo", color = AppMuted, style = MaterialTheme.typography.labelMedium)
                }
            }
            Checkbox(
                checked = habilitadaNoCardapio,
                enabled = bebida.ativo,
                onCheckedChange = { onAlterarDisponibilidade() }
            )
        }
    }
}

@Composable
private fun EstadoVazioSelecao(titulo: String, descricao: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AppSurface),
        border = BorderStroke(1.dp, AppOutline),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(titulo, color = AppGold, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text(descricao, color = AppMuted, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun BarraSalvarCardapio(
    categoriasSelecionadas: Int,
    bebidasVisiveis: Int,
    onCancelar: () -> Unit,
    onSalvar: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppSurface)
    ) {
        val compact = maxWidth < 600.dp
        if (compact) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${categoriasSelecionadas} categorias • ${bebidasVisiveis} bebidas visíveis",
                    color = AppWhite,
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onCancelar) { Text("Cancelar") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onSalvar,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppGold,
                            contentColor = AppBlack
                        )
                    ) {
                        Text("Salvar")
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .widthIn(max = AppMaxContentWidth)
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(horizontal = 28.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${categoriasSelecionadas} categorias • ${bebidasVisiveis} bebidas visíveis",
                    color = AppWhite,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = onCancelar) { Text("Cancelar") }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onSalvar,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppGold,
                        contentColor = AppBlack
                    )
                ) {
                    Text("Salvar cardápio")
                }
            }
        }
    }
}
