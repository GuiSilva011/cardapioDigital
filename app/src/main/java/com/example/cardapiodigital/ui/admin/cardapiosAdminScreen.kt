package com.example.cardapiodigital.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cardapiodigital.R
import com.example.cardapiodigital.data.entity.CardapioEntity
import com.example.cardapiodigital.ui.theme.AppMaxContentWidth
import com.example.cardapiodigital.ui.theme.appPagePadding
import com.example.cardapiodigital.viewmodel.CardapioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardapiosAdminScreen(
    viewModel: CardapioViewModel,
    onVoltar: () -> Unit,
    onGerenciarBebidas: (CardapioEntity) -> Unit
) {
    val cardapios by viewModel.cardapios.collectAsStateWithLifecycle()

    var busca by rememberSaveable { mutableStateOf("") }
    var mostrarFormulario by rememberSaveable { mutableStateOf(false) }
    var cardapioEmEdicaoId by rememberSaveable { mutableStateOf<Long?>(null) }
    var cardapioParaExcluirId by rememberSaveable { mutableStateOf<Long?>(null) }

    val cardapioEmEdicao = cardapios.firstOrNull { it.id == cardapioEmEdicaoId }
    val cardapioParaExcluir = cardapios.firstOrNull { it.id == cardapioParaExcluirId }

    val cardapiosFiltrados = remember(cardapios, busca) {
        cardapios.filter { it.nome.contains(busca, ignoreCase = true) }
    }

    val abrirCadastro = {
        cardapioEmEdicaoId = null
        mostrarFormulario = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cardápios") },
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(
                            painter = painterResource(R.drawable.arrow_back),
                            contentDescription = "Voltar",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (cardapios.isNotEmpty()) {
                ExtendedFloatingActionButton(onClick = abrirCadastro) {
                    Text("Novo cardápio")
                }
            }
        }
    ) { paddingValues ->

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val paddingHorizontal = appPagePadding(maxWidth)

            Column(
                modifier = Modifier
                    .widthIn(max = AppMaxContentWidth)
                    .fillMaxSize()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = paddingHorizontal)
            ) {
                Text(
                    text = "Escolha categorias, ajuste as bebidas de cada festa e defina o cardápio exibido.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = busca,
                    onValueChange = { busca = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.search),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = { Text("Buscar cardápio") },
                    placeholder = { Text("Nome do cardápio") },
                    singleLine = true
                )

                when {
                    cardapios.isEmpty() -> {
                        EstadoVazioCardapios(
                            titulo = "Nenhum cardápio cadastrado",
                            descricao = "Crie um cardápio para começar a organizar as categorias da festa.",
                            onCadastrar = abrirCadastro
                        )
                    }

                    cardapiosFiltrados.isEmpty() -> {
                        EstadoVazioCardapios(
                            titulo = "Nenhum cardápio encontrado",
                            descricao = "Tente pesquisar por outro nome.",
                            onCadastrar = null
                        )
                    }

                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 300.dp),
                            modifier = Modifier.fillMaxSize(),
                            // Espaço no fim da lista para o FAB não cobrir o último item.
                            contentPadding = PaddingValues(bottom = 96.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(
                                items = cardapiosFiltrados,
                                key = { it.id },
                                contentType = { "cardapio" }
                            ) { cardapio ->
                                CardapioAdminCard(
                                    cardapio = cardapio,
                                    onAtivar = { viewModel.ativarCardapio(cardapio.id) },
                                    onGerenciarBebidas = { onGerenciarBebidas(cardapio) },
                                    onEditar = {
                                        cardapioEmEdicaoId = cardapio.id
                                        mostrarFormulario = true
                                    },
                                    onExcluir = {
                                        if (!cardapio.fixo) {
                                            cardapioParaExcluirId = cardapio.id
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarFormulario) {
        FormularioCardapioDialog(
            cardapio = cardapioEmEdicao,
            onCancelar = {
                mostrarFormulario = false
                cardapioEmEdicaoId = null
            },
            onSalvar = { nome ->
                val cardapioAtual = cardapioEmEdicao
                if (cardapioAtual == null) {
                    viewModel.criarCardapio(nome)
                } else {
                    viewModel.editarCardapio(cardapioAtual, nome)
                }
                mostrarFormulario = false
                cardapioEmEdicaoId = null
            }
        )
    }

    cardapioParaExcluir?.let { cardapio ->
        AlertDialog(
            onDismissRequest = { cardapioParaExcluirId = null },
            title = { Text("Excluir cardápio?") },
            text = {
                Text(
                    "\"${cardapio.nome}\" será removido. As bebidas continuam no catálogo."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.excluirCardapio(cardapio)
                        cardapioParaExcluirId = null
                    }
                ) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { cardapioParaExcluirId = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

/*
 * O cardápio ativo usa um card preenchido (secondaryContainer) para se destacar;
 * os demais usam card com contorno.
 */
@Composable
private fun CardapioAdminCard(
    cardapio: CardapioEntity,
    onAtivar: () -> Unit,
    onGerenciarBebidas: () -> Unit,
    onEditar: () -> Unit,
    onExcluir: () -> Unit
) {
    val conteudo: @Composable ColumnScope.() -> Unit = {
        CardapioAdminCardConteudo(
            cardapio = cardapio,
            onAtivar = onAtivar,
            onGerenciarBebidas = onGerenciarBebidas,
            onEditar = onEditar,
            onExcluir = onExcluir
        )
    }

    if (cardapio.ativo) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            ),
            content = conteudo
        )
    } else {
        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            content = conteudo
        )
    }
}

@Composable
private fun CardapioAdminCardConteudo(
    cardapio: CardapioEntity,
    onAtivar: () -> Unit,
    onGerenciarBebidas: () -> Unit,
    onEditar: () -> Unit,
    onExcluir: () -> Unit
) {
    var menuAberto by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 16.dp, end = 4.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = cardapio.nome,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (cardapio.fixo || cardapio.ativo) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (cardapio.ativo) {
                            RotuloCardapio(
                                texto = "Ativo",
                                container = MaterialTheme.colorScheme.tertiaryContainer,
                                conteudo = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                        if (cardapio.fixo) {
                            RotuloCardapio(
                                texto = "Fixo",
                                container = MaterialTheme.colorScheme.primaryContainer,
                                conteudo = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            Box {
                IconButton(onClick = { menuAberto = true }) {
                    Icon(
                        painter = painterResource(R.drawable.edit),
                        contentDescription = "Opções do cardápio",
                        modifier = Modifier.size(24.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuAberto,
                    onDismissRequest = { menuAberto = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Editar") },
                        onClick = {
                            menuAberto = false
                            onEditar()
                        }
                    )
                    if (!cardapio.fixo) {
                        DropdownMenuItem(
                            text = { Text("Excluir", color = MaterialTheme.colorScheme.error) },
                            onClick = {
                                menuAberto = false
                                onExcluir()
                            }
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.padding(end = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalButton(onClick = onGerenciarBebidas) {
                Text("Configurar categorias")
            }
            Spacer(Modifier.weight(1f))
            if (!cardapio.ativo) {
                TextButton(onClick = onAtivar) {
                    Text("Ativar")
                }
            }
        }
    }
}

/*
 * Rótulo de status com cor tonal do tema.
 */
@Composable
private fun RotuloCardapio(
    texto: String,
    container: Color,
    conteudo: Color
) {
    Surface(
        color = container,
        contentColor = conteudo,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun EstadoVazioCardapios(
    titulo: String,
    descricao: String,
    onCadastrar: (() -> Unit)?
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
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
            if (onCadastrar != null) {
                Button(
                    onClick = onCadastrar,
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text("Criar cardápio")
                }
            }
        }
    }
}

@Composable
private fun FormularioCardapioDialog(
    cardapio: CardapioEntity?,
    onCancelar: () -> Unit,
    onSalvar: (nome: String) -> Unit
) {
    var nome by rememberSaveable(cardapio?.id) { mutableStateOf(cardapio?.nome ?: "") }
    val editando = cardapio != null

    AlertDialog(
        onDismissRequest = onCancelar,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .widthIn(max = 560.dp)
            .imePadding(),
        title = {
            Text(if (editando) "Editar cardápio" else "Novo cardápio")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = when {
                        cardapio?.fixo == true -> "Você está alterando as informações do cardápio fixo."
                        editando -> "Atualize as informações deste cardápio."
                        else -> "Crie um cardápio de categorias e bebidas para a festa."
                    }
                )

                OutlinedTextField(
                    value = nome,
                    onValueChange = { nome = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nome do cardápio") },
                    placeholder = { Text("Ex.: Casamento João e Maria") },
                    supportingText = if (cardapio?.fixo == true) {
                        { Text("O cardápio fixo faz parte da estrutura padrão do aplicativo e não pode ser excluído.") }
                    } else {
                        null
                    },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSalvar(nome.trim()) },
                enabled = nome.isNotBlank()
            ) {
                Text(if (editando) "Salvar" else "Criar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) {
                Text("Cancelar")
            }
        }
    )
}
