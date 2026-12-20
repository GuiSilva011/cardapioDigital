package com.example.cardapiodigital.ui.admin

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.cardapiodigital.R
import com.example.cardapiodigital.data.entity.BebidaEntity
import com.example.cardapiodigital.data.entity.CategoriaBebida
import com.example.cardapiodigital.data.entity.resumoIngredientes
import com.example.cardapiodigital.ui.theme.AppMaxContentWidth
import com.example.cardapiodigital.ui.theme.appPagePadding
import com.example.cardapiodigital.viewmodel.BebidaViewModel
import java.io.File
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items as listItems

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BebidasAdminScreen(
    viewModel: BebidaViewModel,
    onVoltar: () -> Unit
) {
    val bebidas by viewModel.bebidas.collectAsStateWithLifecycle()

    var busca by rememberSaveable { mutableStateOf("") }
    var exibirEmGrade by rememberSaveable { mutableStateOf(true) }
    var mostrarFormulario by rememberSaveable { mutableStateOf(false) }
    var bebidaEmEdicaoId by rememberSaveable { mutableStateOf<Long?>(null) }
    var bebidaParaExcluirId by rememberSaveable { mutableStateOf<Long?>(null) }

    val bebidaEmEdicao = bebidas.firstOrNull { it.id == bebidaEmEdicaoId }
    val bebidaParaExcluir = bebidas.firstOrNull { it.id == bebidaParaExcluirId }

    // Filtro e agrupamento só são refeitos quando a lista ou a busca mudam.
    val bebidasFiltradas = remember(bebidas, busca) {
        bebidas.filter { bebida ->
            busca.isBlank() ||
                bebida.nome.contains(busca, ignoreCase = true) ||
                bebida.descricao.contains(busca, ignoreCase = true)
        }
    }
    val bebidasPorCategoria = remember(bebidasFiltradas) {
        val porCategoria = bebidasFiltradas.groupBy { it.categoria }
        CategoriaBebida.entries.mapNotNull { categoria ->
            porCategoria[categoria.name]?.let { itens -> categoria to itens }
        }
    }

    val abrirCadastro = {
        bebidaEmEdicaoId = null
        mostrarFormulario = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bebidas") },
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
            if (bebidas.isNotEmpty()) {
                ExtendedFloatingActionButton(onClick = abrirCadastro) {
                    Text("Nova bebida")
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
                    text = "Cadastre e mantenha o catálogo utilizado nos cardápios.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = busca,
                        onValueChange = { busca = it },
                        modifier = Modifier.weight(1f),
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

                    ModoExibicaoCatalogo(
                        exibirGrade = exibirEmGrade,
                        onExibirGrade = { exibirEmGrade = true },
                        onExibirLista = { exibirEmGrade = false }
                    )
                }

                when {
                    bebidas.isEmpty() -> {
                        EstadoVazioBebidas(
                            titulo = "Nenhuma bebida cadastrada",
                            descricao = "Cadastre a primeira bebida para começar a montar seus cardápios.",
                            onCadastrar = abrirCadastro
                        )
                    }

                    bebidasFiltradas.isEmpty() -> {
                        EstadoVazioBebidas(
                            titulo = "Nenhum resultado encontrado",
                            descricao = "Tente pesquisar por outro nome.",
                            onCadastrar = null
                        )
                    }

                    else -> {
                        // Espaço no fim da lista para o FAB não cobrir o último item.
                        val paddingConteudo = PaddingValues(bottom = 96.dp)

                        if (exibirEmGrade) {
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 280.dp),
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = paddingConteudo,
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                bebidasPorCategoria.forEach { (categoria, itens) ->
                                    item(
                                        key = "categoria_grade_${categoria.name}",
                                        span = { GridItemSpan(maxLineSpan) },
                                        contentType = TipoCabecalho
                                    ) {
                                        CategoriaCatalogoHeader(categoria, itens.size)
                                    }

                                    gridItems(
                                        items = itens,
                                        key = { it.id },
                                        contentType = { TipoBebida }
                                    ) { bebida ->
                                        BebidaAdminGridCard(
                                            bebida = bebida,
                                            onEditar = {
                                                bebidaEmEdicaoId = bebida.id
                                                mostrarFormulario = true
                                            },
                                            onExcluir = { bebidaParaExcluirId = bebida.id }
                                        )
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = paddingConteudo,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                bebidasPorCategoria.forEach { (categoria, itens) ->
                                    item(
                                        key = "categoria_lista_${categoria.name}",
                                        contentType = TipoCabecalho
                                    ) {
                                        CategoriaCatalogoHeader(categoria, itens.size)
                                    }

                                    listItems(
                                        items = itens,
                                        key = { it.id },
                                        contentType = { TipoBebida }
                                    ) { bebida ->
                                        BebidaAdminCard(
                                            bebida = bebida,
                                            onEditar = {
                                                bebidaEmEdicaoId = bebida.id
                                                mostrarFormulario = true
                                            },
                                            onExcluir = { bebidaParaExcluirId = bebida.id }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarFormulario) {
        FormularioBebidaDialog(
            bebida = bebidaEmEdicao,
            onCancelar = {
                mostrarFormulario = false
                bebidaEmEdicaoId = null
            },
            onSalvar = { nome, descricao, categoria, imagemUri ->
                val bebidaAtual = bebidaEmEdicao

                if (bebidaAtual == null) {
                    viewModel.cadastrarBebida(
                        nome = nome,
                        descricao = descricao,
                        categoria = categoria,
                        imagemUri = imagemUri
                    )
                } else {
                    viewModel.editarBebida(
                        bebida = bebidaAtual,
                        nome = nome,
                        descricao = descricao,
                        categoria = categoria,
                        novaImagemUri = imagemUri
                    )
                }

                mostrarFormulario = false
                bebidaEmEdicaoId = null
            }
        )
    }

    bebidaParaExcluir?.let { bebida ->
        AlertDialog(
            onDismissRequest = { bebidaParaExcluirId = null },
            title = { Text("Excluir bebida?") },
            text = {
                Text(
                    "\"${bebida.nome}\" também será removida dos cardápios em que estiver vinculada."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.excluirBebida(bebida)
                        bebidaParaExcluirId = null
                    }
                ) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { bebidaParaExcluirId = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

/*
 * Alternância grade/lista com botões segmentados do Material 3.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModoExibicaoCatalogo(
    exibirGrade: Boolean,
    onExibirGrade: () -> Unit,
    onExibirLista: () -> Unit,
    modifier: Modifier = Modifier
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier) {
        SegmentedButton(
            selected = exibirGrade,
            onClick = onExibirGrade,
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            icon = {}
        ) {
            Icon(
                painter = painterResource(R.drawable.grid),
                contentDescription = "Grade",
                modifier = Modifier.size(18.dp)
            )
        }
        SegmentedButton(
            selected = !exibirGrade,
            onClick = onExibirLista,
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            icon = {}
        ) {
            Icon(
                painter = painterResource(R.drawable.list),
                contentDescription = "Lista",
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun CategoriaCatalogoHeader(
    categoria: CategoriaBebida,
    quantidade: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 4.dp)
    ) {
        Text(
            text = categoria.titulo,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = if (quantidade == 1) "1 bebida" else "$quantidade bebidas",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MenuOpcoesBebida(
    onEditar: () -> Unit,
    onExcluir: () -> Unit
) {
    var menuAberto by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { menuAberto = true }) {
            Icon(
                painter = painterResource(R.drawable.edit),
                contentDescription = "Opções da bebida",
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

private const val TipoCabecalho = "cabecalho"
private const val TipoBebida = "bebida"

/*
 * Foto da bebida sem acessar o disco durante a composição: o texto "Sem foto"
 * fica por baixo e a imagem (carregada pelo Coil em segundo plano) o cobre
 * quando existe. Se o arquivo não existir, o Coil falha e o texto aparece.
 */
@Composable
private fun FotoBebida(
    bebida: BebidaEntity,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center
    ) {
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

@Composable
private fun BebidaAdminGridCard(
    bebida: BebidaEntity,
    onEditar: () -> Unit,
    onExcluir: () -> Unit
) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        FotoBebida(
            bebida = bebida,
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        )

        Row(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bebida.nome,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = bebida.resumoIngredientes().ifBlank { " " },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            MenuOpcoesBebida(onEditar = onEditar, onExcluir = onExcluir)
        }
    }
}

/*
 * Item de lista Material 3: foto, categoria, nome e descrição.
 */
@Composable
private fun BebidaAdminCard(
    bebida: BebidaEntity,
    onEditar: () -> Unit,
    onExcluir: () -> Unit
) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        ListItem(
            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
            leadingContent = {
                FotoBebida(
                    bebida = bebida,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(MaterialTheme.shapes.medium)
                )
            },
            overlineContent = {
                Text(CategoriaBebida.fromKey(bebida.categoria).titulo)
            },
            headlineContent = {
                Text(
                    text = bebida.nome,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            supportingContent = if (bebida.descricao.isNotBlank()) {
                {
                    Text(
                        text = bebida.resumoIngredientes(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                null
            },
            trailingContent = {
                MenuOpcoesBebida(onEditar = onEditar, onExcluir = onExcluir)
            }
        )
    }
}

@Composable
private fun EstadoVazioBebidas(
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
                androidx.compose.material3.Button(
                    onClick = onCadastrar,
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text("Cadastrar bebida")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormularioBebidaDialog(
    bebida: BebidaEntity?,
    onCancelar: () -> Unit,
    onSalvar: (
        nome: String,
        descricao: String,
        categoria: String,
        imagemUri: Uri?
    ) -> Unit
) {
    var nome by rememberSaveable(bebida?.id) { mutableStateOf(bebida?.nome ?: "") }
    var descricao by rememberSaveable(bebida?.id) { mutableStateOf(bebida?.descricao ?: "") }
    var categoria by rememberSaveable(bebida?.id) {
        mutableStateOf(bebida?.categoria ?: CategoriaBebida.padrao.name)
    }
    var menuCategoriaAberto by rememberSaveable { mutableStateOf(false) }

    // Só representa uma NOVA imagem escolhida nesta edição.
    var imagemSelecionada by rememberSaveable(bebida?.id) { mutableStateOf<Uri?>(null) }

    val seletorImagem = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) imagemSelecionada = uri
    }

    val editando = bebida != null

    AlertDialog(
        onDismissRequest = onCancelar,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .widthIn(max = 560.dp)
            .imePadding(),
        title = {
            Text(if (editando) "Editar bebida" else "Nova bebida")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = if (editando) {
                        "Atualize os dados da bebida."
                    } else {
                        "Cadastre uma nova bebida no catálogo."
                    }
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    contentAlignment = Alignment.Center
                ) {
                    val imagemModel = imagemSelecionada
                        ?: bebida?.imagemPath?.let { caminho -> File(caminho) }

                    if (imagemModel != null) {
                        AsyncImage(
                            model = imagemModel,
                            contentDescription = "Foto da bebida",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Nenhuma foto selecionada",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "A imagem será exibida no cardápio.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        seletorImagem.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (imagemSelecionada != null || !bebida?.imagemPath.isNullOrBlank()) {
                            "Trocar foto"
                        } else {
                            "Selecionar foto"
                        }
                    )
                }

                OutlinedTextField(
                    value = nome,
                    onValueChange = { nome = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nome da bebida") },
                    singleLine = true
                )

                // Campo de seleção (exposed dropdown menu) do Material 3.
                ExposedDropdownMenuBox(
                    expanded = menuCategoriaAberto,
                    onExpandedChange = { menuCategoriaAberto = it }
                ) {
                    OutlinedTextField(
                        value = CategoriaBebida.fromKey(categoria).titulo,
                        onValueChange = {},
                        readOnly = true,
                        singleLine = true,
                        label = { Text("Categoria") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuCategoriaAberto)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = menuCategoriaAberto,
                        onDismissRequest = { menuCategoriaAberto = false }
                    ) {
                        CategoriaBebida.entries.forEach { opcao ->
                            DropdownMenuItem(
                                text = { Text(opcao.titulo) },
                                onClick = {
                                    categoria = opcao.name
                                    menuCategoriaAberto = false
                                },
                                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = descricao,
                    onValueChange = { descricao = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Ingredientes") },
                    placeholder = { Text("Gin\nÁgua tônica\nLimão siciliano") },
                    supportingText = { Text("Um ingrediente por linha.") },
                    minLines = 3,
                    maxLines = 8
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSalvar(nome, descricao, categoria, imagemSelecionada) },
                enabled = nome.isNotBlank()
            ) {
                Text(if (editando) "Salvar" else "Cadastrar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) {
                Text("Cancelar")
            }
        }
    )
}
