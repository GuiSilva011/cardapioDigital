package com.example.cardapiodigital.ui.admin

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items as listItems
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.cardapiodigital.data.entity.BebidaEntity
import com.example.cardapiodigital.data.entity.CategoriaBebida
import com.example.cardapiodigital.ui.theme.AppBlack
import com.example.cardapiodigital.ui.theme.AppError
import com.example.cardapiodigital.ui.theme.AppGold
import com.example.cardapiodigital.ui.theme.AppMaxContentWidth
import com.example.cardapiodigital.ui.theme.AppOutline
import com.example.cardapiodigital.ui.theme.AppSuccess
import com.example.cardapiodigital.ui.theme.AppSurface
import com.example.cardapiodigital.ui.theme.AppSurfaceVariant
import com.example.cardapiodigital.ui.theme.AppWhite
import com.example.cardapiodigital.ui.theme.AppWindowSize
import com.example.cardapiodigital.ui.theme.appPagePadding
import com.example.cardapiodigital.ui.theme.appWindowSize
import com.example.cardapiodigital.viewmodel.BebidaViewModel
import java.io.File


/*
 * =========================================================
 * PALETA ADMIN
 * =========================================================
 */

private val AdminBackground = AppBlack
private val AdminSurface = AppSurface
private val AdminBorder = AppOutline
private val AdminText = AppWhite
private val AdminTextSecondary = AppWhite
private val AdminDark = AppGold
private val AdminGold = AppGold
private val AdminSoft = AppSurfaceVariant
private val AdminGreen = AppSuccess
private val AdminRed = AppError


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BebidasAdminScreen(
    viewModel: BebidaViewModel,
    onVoltar: () -> Unit
) {

    val bebidas by
    viewModel.bebidas.collectAsStateWithLifecycle()

    var busca by rememberSaveable {
        mutableStateOf("")
    }

    var exibirEmGrade by rememberSaveable {
        mutableStateOf(true)
    }

    var mostrarFormulario by rememberSaveable {
        mutableStateOf(false)
    }

    var bebidaEmEdicaoId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    var bebidaParaExcluirId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    val bebidaEmEdicao =
        bebidas.firstOrNull { it.id == bebidaEmEdicaoId }

    val bebidaParaExcluir =
        bebidas.firstOrNull { it.id == bebidaParaExcluirId }


    /*
     * FILTRO DA BUSCA
     */
    val bebidasFiltradas =
        bebidas.filter { bebida ->

            busca.isBlank() ||
                    bebida.nome.contains(
                        busca,
                        ignoreCase = true
                    ) ||
                    bebida.descricao.contains(
                        busca,
                        ignoreCase = true
                    )
        }


    val quantidadeAtivas =
        bebidas.count {
            it.ativo
        }


    Scaffold(
        containerColor =
            AdminBackground,

        topBar = {

            TopAppBar(
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor =
                            AdminBackground
                    ),

                title = {

                    Text(
                        text = "Bebidas",
                        color = AdminText,
                        style = MaterialTheme.typography.titleLarge
                    )
                },

                navigationIcon = {

                    TextButton(
                        onClick =
                            onVoltar
                    ) {

                        Text(
                            text = "Voltar",
                            color = AdminGold
                        )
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

            val layoutLargo =
                appWindowSize(maxWidth) != AppWindowSize.Compact

            val paddingHorizontal = appPagePadding(maxWidth)

            Column(
                modifier = Modifier
                    .widthIn(max = AppMaxContentWidth)
                    .fillMaxSize()
                    .align(Alignment.TopCenter)
                    .padding(
                        horizontal = paddingHorizontal,
                        vertical = 18.dp
                    )
            ) {

            /*
             * =================================================
             * CABEÇALHO
             * =================================================
             */

            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Column(
                    modifier =
                        Modifier.weight(1f)
                ) {

                    Text(
                        text = "Catálogo de bebidas",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AdminGold
                    )


                    Spacer(
                        modifier =
                            Modifier.height(
                                7.dp
                            )
                    )


                    Text(
                        text = "Bebidas",
                        style = MaterialTheme.typography.headlineLarge,
                        color = AdminText
                    )


                    Spacer(
                        modifier =
                            Modifier.height(
                                6.dp
                            )
                    )


                    Text(
                        text =
                            "Cadastre e mantenha o catálogo utilizado nos cardápios.",

                        fontSize = 15.sp,

                        color =
                            AdminTextSecondary
                    )
                }


                Button(
                    onClick = {

                        bebidaEmEdicaoId =
                            null

                        mostrarFormulario =
                            true
                    },

                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor =
                                AdminDark,

                            contentColor =
                                AdminBackground
                        ),

                    shape =
                        RoundedCornerShape(
                            11.dp
                        )
                ) {

                    Text(
                        text = "Nova bebida",

                        fontWeight =
                            FontWeight.SemiBold
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.height(
                        26.dp
                    )
            )


            if (layoutLargo) {

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    OutlinedTextField(
                        value =
                            busca,

                        onValueChange = {
                            busca = it
                        },

                        modifier =
                            Modifier.weight(1.35f),

                        singleLine =
                            true,

                        label = {
                            Text("Buscar bebida")
                        },

                        placeholder = {
                            Text("Nome ou descrição")
                        },

                        shape =
                            RoundedCornerShape(12.dp)
                    )


                    Spacer(
                        modifier =
                            Modifier.width(16.dp)
                    )


                    ResumoBebidasCompacto(
                        total =
                            bebidas.size,

                        ativas =
                            quantidadeAtivas,

                        modifier =
                            Modifier.weight(1f)
                    )
                }

            } else {

                Column(
                    modifier =
                        Modifier.fillMaxWidth(),

                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    OutlinedTextField(
                        value =
                            busca,

                        onValueChange = {
                            busca = it
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

                        singleLine =
                            true,

                        label = {
                            Text("Buscar bebida")
                        },

                        placeholder = {
                            Text("Nome ou descrição")
                        },

                        shape =
                            RoundedCornerShape(12.dp)
                    )


                    ResumoBebidasCompacto(
                        total =
                            bebidas.size,

                        ativas =
                            quantidadeAtivas,

                        modifier =
                            Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            ModoExibicaoCatalogo(
                exibirGrade = exibirEmGrade,
                onExibirGrade = { exibirEmGrade = true },
                onExibirLista = { exibirEmGrade = false },
                modifier = Modifier.align(Alignment.End)
            )

            Spacer(
                modifier =
                    Modifier.height(
                        20.dp
                    )
            )


            /*
             * =================================================
             * CONTEÚDO
             * =================================================
             */

            when {

                bebidas.isEmpty() -> {

                    EstadoVazioBebidas(
                        titulo =
                            "Nenhuma bebida cadastrada",

                        descricao =
                            "Cadastre a primeira bebida para começar a montar seus cardápios.",

                        onCadastrar = {

                            bebidaEmEdicaoId =
                                null

                            mostrarFormulario =
                                true
                        }
                    )
                }


                bebidasFiltradas.isEmpty() -> {

                    Box(
                        modifier =
                            Modifier.fillMaxSize(),

                        contentAlignment =
                            Alignment.Center
                    ) {

                        Column(
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Text(
                                text =
                                    "Nenhum resultado encontrado",

                                fontSize = 20.sp,

                                fontWeight =
                                    FontWeight.SemiBold,

                                color =
                                    AdminText
                            )


                            Spacer(
                                modifier =
                                    Modifier.height(
                                        6.dp
                                    )
                            )


                            Text(
                                text =
                                    "Tente pesquisar por outro nome.",

                                color =
                                    AdminTextSecondary
                            )
                        }
                    }
                }


                else -> {
                    val bebidasPorCategoria = CategoriaBebida.entries.mapNotNull { categoria ->
                        val itens = bebidasFiltradas.filter { it.categoria == categoria.name }
                        if (itens.isEmpty()) null else categoria to itens
                    }

                    if (exibirEmGrade) {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 280.dp),
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            bebidasPorCategoria.forEach { (categoria, itens) ->
                                item(
                                    key = "categoria_grade_${categoria.name}",
                                    span = { GridItemSpan(maxLineSpan) }
                                ) {
                                    CategoriaCatalogoHeader(
                                        categoria = categoria,
                                        quantidade = itens.size
                                    )
                                }

                                gridItems(
                                    items = itens,
                                    key = { bebida -> bebida.id }
                                ) { bebida ->
                                    BebidaAdminGridCard(
                                        bebida = bebida,
                                        onEditar = {
                                            bebidaEmEdicaoId = bebida.id
                                            mostrarFormulario = true
                                        },
                                        onExcluir = {
                                            bebidaParaExcluirId = bebida.id
                                        },
                                        onAlterarStatus = { novoStatus ->
                                            viewModel.alterarStatus(
                                                bebida = bebida,
                                                ativo = novoStatus
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            bebidasPorCategoria.forEach { (categoria, itens) ->
                                item(key = "categoria_lista_${categoria.name}") {
                                    CategoriaCatalogoHeader(
                                        categoria = categoria,
                                        quantidade = itens.size
                                    )
                                }

                                listItems(
                                    items = itens,
                                    key = { bebida -> bebida.id }
                                ) { bebida ->
                                    BebidaAdminCard(
                                        bebida = bebida,
                                        onEditar = {
                                            bebidaEmEdicaoId = bebida.id
                                            mostrarFormulario = true
                                        },
                                        onExcluir = {
                                            bebidaParaExcluirId = bebida.id
                                        },
                                        onAlterarStatus = { novoStatus ->
                                            viewModel.alterarStatus(
                                                bebida = bebida,
                                                ativo = novoStatus
                                            )
                                        }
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


    /*
     * =====================================================
     * FORMULÁRIO
     * =====================================================
     */

    if (mostrarFormulario) {

        FormularioBebidaDialog(
            bebida =
                bebidaEmEdicao,

            onCancelar = {

                mostrarFormulario =
                    false

                bebidaEmEdicaoId =
                    null
            },

            onSalvar = {
                    nome,
                    descricao,
                    categoria,
                    imagemUri ->

                val bebidaAtual =
                    bebidaEmEdicao


                if (bebidaAtual == null) {

                    viewModel
                        .cadastrarBebida(
                            nome =
                                nome,

                            descricao =
                                descricao,

                            categoria =
                                categoria,

                            imagemUri =
                                imagemUri
                        )

                } else {

                    viewModel
                        .editarBebida(
                            bebida =
                                bebidaAtual,

                            nome =
                                nome,

                            descricao =
                                descricao,

                            categoria =
                                categoria,

                            novaImagemUri =
                                imagemUri
                        )
                }


                mostrarFormulario =
                    false

                bebidaEmEdicaoId =
                    null
            }
        )
    }


    /*
     * =====================================================
     * CONFIRMAÇÃO DE EXCLUSÃO
     * =====================================================
     */

    bebidaParaExcluir?.let {
            bebida ->

        AlertDialog(
            onDismissRequest = {

                bebidaParaExcluirId =
                    null
            },

            properties = DialogProperties(
                usePlatformDefaultWidth = false
            ),

            modifier = Modifier
                .fillMaxWidth(0.90f)
                .widthIn(max = 440.dp),

            title = {

                Text(
                    text =
                        "Excluir bebida"
                )
            },

            text = {

                Text(
                    text =
                        "Deseja realmente excluir \"${bebida.nome}\"?\n\nA bebida também será removida dos cardápios em que estiver vinculada."
                )
            },

            confirmButton = {

                Button(
                    onClick = {

                        viewModel
                            .excluirBebida(
                                bebida
                            )

                        bebidaParaExcluirId =
                            null
                    },

                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor =
                                AdminRed,

                            contentColor =
                                Color.White
                        )
                ) {

                    Text(
                        text =
                            "Excluir"
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {

                        bebidaParaExcluirId =
                            null
                    }
                ) {

                    Text(
                        text =
                            "Cancelar"
                    )
                }
            }
        )
    }
}


@Composable
private fun ModoExibicaoCatalogo(
    exibirGrade: Boolean,
    onExibirGrade: () -> Unit,
    onExibirLista: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (exibirGrade) {
            Button(
                onClick = onExibirGrade,
                modifier = Modifier.width(104.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AdminGold,
                    contentColor = AdminBackground
                )
            ) {
                Text("Grade")
            }
        } else {
            OutlinedButton(
                onClick = onExibirGrade,
                modifier = Modifier.width(104.dp)
            ) {
                Text("Grade")
            }
        }

        if (exibirGrade) {
            OutlinedButton(
                onClick = onExibirLista,
                modifier = Modifier.width(104.dp)
            ) {
                Text("Lista")
            }
        } else {
            Button(
                onClick = onExibirLista,
                modifier = Modifier.width(104.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AdminGold,
                    contentColor = AdminBackground
                )
            ) {
                Text("Lista")
            }
        }
    }
}

@Composable
private fun CategoriaCatalogoHeader(
    categoria: CategoriaBebida,
    quantidade: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 28.dp, height = 2.dp)
                .background(AdminGold)
        )
        Column {
            Text(
                text = categoria.titulo,
                style = MaterialTheme.typography.titleLarge,
                color = AdminGold
            )
            Text(
                text = if (quantidade == 1) "1 bebida" else "${quantidade} bebidas",
                style = MaterialTheme.typography.bodyMedium,
                color = AdminTextSecondary.copy(alpha = 0.66f)
            )
        }
    }
}

@Composable
private fun BebidaAdminGridCard(
    bebida: BebidaEntity,
    onEditar: () -> Unit,
    onExcluir: () -> Unit,
    onAlterarStatus: (Boolean) -> Unit
) {
    var menuAberto by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 250.dp, max = 250.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = AdminSurface),
        border = BorderStroke(1.dp, AdminBorder)
    ) {
        Column(Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
                    .background(AdminSoft),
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
                    SemImagemAdmin()
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = bebida.nome,
                        style = MaterialTheme.typography.titleMedium,
                        color = AdminText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (bebida.descricao.isNotBlank()) {
                        Text(
                            text = bebida.descricao,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AdminTextSecondary.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (bebida.ativo) "Visível" else "Oculta",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (bebida.ativo) AdminGreen else AdminTextSecondary
                    )
                    Switch(
                        checked = bebida.ativo,
                        onCheckedChange = onAlterarStatus,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                    Spacer(Modifier.weight(1f))
                    Box {
                        TextButton(onClick = { menuAberto = true }) {
                            Text("Mais")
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
                                text = { Text("Excluir", color = AdminRed) },
                                onClick = {
                                    menuAberto = false
                                    onExcluir()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun ResumoBebidasCompacto(
    total: Int,
    ativas: Int,
    modifier: Modifier = Modifier
) {

    Card(
        modifier =
            modifier,

        shape =
            RoundedCornerShape(12.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    AdminSurface
            ),

        border =
            BorderStroke(
                1.dp,
                AdminBorder.copy(alpha = 0.7f)
            )
    ) {

        Column(
            modifier =
                Modifier.padding(
                    horizontal = 18.dp,
                    vertical = 11.dp
                )
        ) {

            Text(
                text =
                    "$total bebidas no catálogo",

                fontSize = 12.sp,

                color =
                    AdminTextSecondary
            )


            Spacer(
                modifier =
                    Modifier.height(4.dp)
            )


            Text(
                text =
                    "$ativas ativas  •  ${total - ativas} inativas",

                fontSize = 13.sp,

                fontWeight =
                    FontWeight.SemiBold,

                color =
                    AdminGreen
            )
        }
    }
}


@Composable
private fun BebidaAdminCard(
    bebida: BebidaEntity,
    onEditar: () -> Unit,
    onExcluir: () -> Unit,
    onAlterarStatus: (Boolean) -> Unit
) {

    var menuAberto by remember {
        mutableStateOf(false)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 132.dp, max = 132.dp),

        shape =
            RoundedCornerShape(
                16.dp
            ),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    AdminSurface
            ),

        border =
            BorderStroke(
                width =
                    1.dp,

                color =
                    AdminBorder
            )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    16.dp
                ),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            /*
             * FOTO
             */
            Box(
                modifier = Modifier
                    .size(
                        88.dp
                    )
                    .clip(
                        RoundedCornerShape(
                            13.dp
                        )
                    )
                    .background(
                        AdminSoft
                    ),

                contentAlignment =
                    Alignment.Center
            ) {

                val caminhoImagem =
                    bebida.imagemPath


                if (
                    !caminhoImagem
                        .isNullOrBlank()
                ) {

                    val arquivo =
                        File(
                            caminhoImagem
                        )


                    if (
                        arquivo.exists()
                    ) {

                        AsyncImage(
                            model =
                                arquivo,

                            contentDescription =
                                bebida.nome,

                            modifier =
                                Modifier.fillMaxSize(),

                            contentScale =
                                ContentScale.Crop
                        )

                    } else {

                        SemImagemAdmin()
                    }

                } else {

                    SemImagemAdmin()
                }
            }


            Spacer(
                modifier =
                    Modifier.width(
                        16.dp
                    )
            )


            /*
             * INFORMAÇÕES
             */
            Column(
                modifier =
                    Modifier.weight(1f)
            ) {

                Text(
                    text =
                        bebida.nome,

                    fontSize = 19.sp,

                    fontWeight =
                        FontWeight.SemiBold,

                    color =
                        AdminText,

                    maxLines = 1,

                    overflow =
                        TextOverflow.Ellipsis
                )


                if (
                    bebida
                        .descricao
                        .isNotBlank()
                ) {

                    Spacer(
                        modifier =
                            Modifier.height(
                                7.dp
                            )
                    )


                    Text(
                        text = CategoriaBebida
                            .fromKey(bebida.categoria)
                            .titulo,

                        fontSize = 12.sp,

                        color = AdminGold,

                        maxLines = 1,

                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text =
                            bebida.descricao,

                        fontSize = 14.sp,

                        lineHeight =
                            20.sp,

                        color =
                            AdminTextSecondary,

                        maxLines = 2,

                        overflow =
                            TextOverflow.Ellipsis
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.width(
                        16.dp
                    )
            )


            /*
             * STATUS
             */
            Column(
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Text(
                    text =
                        if (
                            bebida.ativo
                        ) {
                            "Visível"
                        } else {
                            "Oculta"
                        },

                    fontSize = 11.sp,

                    color =
                        AdminTextSecondary
                )


                Switch(
                    checked =
                        bebida.ativo,

                    onCheckedChange =
                        onAlterarStatus
                )
            }


            Spacer(
                modifier =
                    Modifier.width(
                        14.dp
                    )
            )


            Box {

                TextButton(
                    onClick = {
                        menuAberto = true
                    }
                ) {

                    Text(
                        text = "Mais",
                        color = AdminTextSecondary
                    )
                }


                DropdownMenu(
                    expanded =
                        menuAberto,

                    onDismissRequest = {
                        menuAberto = false
                    }
                ) {

                    DropdownMenuItem(
                        text = {
                            Text("Editar")
                        },

                        onClick = {
                            menuAberto = false
                            onEditar()
                        }
                    )


                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Excluir",
                                color = AdminRed
                            )
                        },

                        onClick = {
                            menuAberto = false
                            onExcluir()
                        }
                    )
                }
            }
        }
    }
}


@Composable
private fun SemImagemAdmin() {

    Text(
        text =
            "Sem foto",

        fontSize =
            11.sp,

        color =
            AdminTextSecondary
    )
}


@Composable
private fun EstadoVazioBebidas(
    titulo: String,
    descricao: String,
    onCadastrar: () -> Unit
) {

    Box(
        modifier =
            Modifier.fillMaxSize(),

        contentAlignment =
            Alignment.Center
    ) {

        Card(
            shape =
                RoundedCornerShape(
                    18.dp
                ),

            colors =
                CardDefaults.cardColors(
                    containerColor =
                        AdminSurface
                ),

            border =
                BorderStroke(
                    width =
                        1.dp,

                    color =
                        AdminBorder
                )
        ) {

            Column(
                modifier =
                    Modifier.padding(
                        40.dp
                    ),

                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Text(
                    text =
                        titulo,

                    fontSize = 21.sp,

                    fontWeight =
                        FontWeight.SemiBold,

                    color =
                        AdminText
                )


                Spacer(
                    modifier =
                        Modifier.height(
                            7.dp
                        )
                )


                Text(
                    text =
                        descricao,

                    fontSize = 14.sp,

                    color =
                        AdminTextSecondary
                )


                Spacer(
                    modifier =
                        Modifier.height(
                            22.dp
                        )
                )


                Button(
                    onClick =
                        onCadastrar,

                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor =
                                AdminDark,

                            contentColor =
                                AdminBackground
                        )
                ) {

                    Text(
                        text =
                            "+ Cadastrar bebida"
                    )
                }
            }
        }
    }
}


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

    var nome by rememberSaveable(
        bebida?.id
    ) {

        mutableStateOf(
            bebida?.nome ?: ""
        )
    }


    var descricao by rememberSaveable(
        bebida?.id
    ) {
        mutableStateOf(bebida?.descricao ?: "")
    }

    var categoria by rememberSaveable(
        bebida?.id
    ) {
        mutableStateOf(
            bebida?.categoria ?: CategoriaBebida.padrao.name
        )
    }

    var menuCategoriaAberto by rememberSaveable {
        mutableStateOf(false)
    }


    /*
     * Só representa uma NOVA imagem
     * escolhida nesta edição.
     */
    var imagemSelecionada by rememberSaveable(
        bebida?.id
    ) {

        mutableStateOf<Uri?>(
            null
        )
    }


    val seletorImagem =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts
                    .PickVisualMedia()
        ) { uri ->

            if (uri != null) {

                imagemSelecionada =
                    uri
            }
        }


    val editando =
        bebida != null


    AlertDialog(
        onDismissRequest =
            onCancelar,

        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ),

        modifier = Modifier
            .fillMaxWidth(0.92f)
            .widthIn(max = 560.dp)
            .imePadding(),

        title = {

            Column {

                Text(
                    text =
                        if (editando) {
                            "Editar bebida"
                        } else {
                            "Nova bebida"
                        },

                    fontWeight =
                        FontWeight.Bold
                )


                Spacer(
                    modifier =
                        Modifier.height(
                            4.dp
                        )
                )


                Text(
                    text =
                        if (editando) {
                            "Atualize os dados da bebida."
                        } else {
                            "Cadastre uma nova bebida no catálogo."
                        },

                    fontSize = 13.sp,

                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )
            }
        },

        text = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(
                        rememberScrollState()
                    ),

                verticalArrangement =
                    Arrangement.spacedBy(
                        15.dp
                    )
            ) {

                /*
                 * FOTO
                 */
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(
                            170.dp
                        )
                        .clip(
                            RoundedCornerShape(
                                14.dp
                            )
                        )
                        .background(
                            AdminSoft
                        ),

                    contentAlignment =
                        Alignment.Center
                ) {

                    val imagemModel =
                        imagemSelecionada
                            ?: bebida
                                ?.imagemPath
                                ?.let {
                                        caminho ->

                                    File(
                                        caminho
                                    )
                                }


                    if (
                        imagemModel != null
                    ) {

                        AsyncImage(
                            model =
                                imagemModel,

                            contentDescription =
                                "Foto da bebida",

                            modifier =
                                Modifier.fillMaxSize(),

                            contentScale =
                                ContentScale.Crop
                        )

                    } else {

                        Column(
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Text(
                                text =
                                    "Nenhuma foto selecionada",

                                fontSize = 13.sp,

                                color =
                                    AdminTextSecondary
                            )


                            Spacer(
                                modifier =
                                    Modifier.height(
                                        3.dp
                                    )
                            )


                            Text(
                                text =
                                    "A imagem será exibida no cardápio.",

                                fontSize = 11.sp,

                                color =
                                    AdminTextSecondary
                            )
                        }
                    }
                }


                OutlinedButton(
                    onClick = {

                        seletorImagem.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts
                                    .PickVisualMedia
                                    .ImageOnly
                            )
                        )
                    },

                    modifier =
                        Modifier.fillMaxWidth()
                ) {

                    Text(
                        text =
                            if (
                                imagemSelecionada != null ||
                                !bebida
                                    ?.imagemPath
                                    .isNullOrBlank()
                            ) {

                                "Trocar foto"

                            } else {

                                "Selecionar foto"
                            }
                    )
                }


                /*
                 * NOME
                 */
                OutlinedTextField(
                    value =
                        nome,

                    onValueChange = {
                        nome = it
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    label = {

                        Text(
                            text =
                                "Nome da bebida"
                        )
                    },

                    singleLine =
                        true
                )


                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = { menuCategoriaAberto = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Categoria: " +
                                CategoriaBebida.fromKey(categoria).titulo
                        )
                    }

                    DropdownMenu(
                        expanded = menuCategoriaAberto,
                        onDismissRequest = {
                            menuCategoriaAberto = false
                        }
                    ) {
                        CategoriaBebida.entries.forEach { opcao ->
                            DropdownMenuItem(
                                text = { Text(opcao.titulo) },
                                onClick = {
                                    categoria = opcao.name
                                    menuCategoriaAberto = false
                                }
                            )
                        }
                    }
                }


                /*
                 * DESCRIÇÃO
                 */
                OutlinedTextField(
                    value =
                        descricao,

                    onValueChange = {
                        descricao = it
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    label = {

                        Text(
                            text =
                                "Descrição"
                        )
                    },

                    placeholder = {

                        Text(
                            text =
                                "Ex.: Gin, água tônica e limão siciliano."
                        )
                    },

                    minLines =
                        3,

                    maxLines =
                        5
                )
            }
        },

        confirmButton = {

            Button(
                onClick = {

                    onSalvar(
                        nome,
                        descricao,
                        categoria,
                        imagemSelecionada
                    )
                },

                enabled =
                    nome.isNotBlank(),

                colors =
                    ButtonDefaults.buttonColors(
                        containerColor =
                            AdminDark,

                        contentColor =
                            AdminBackground
                    )
            ) {

                Text(
                    text =
                        if (editando) {
                            "Salvar alterações"
                        } else {
                            "Cadastrar bebida"
                        }
                )
            }
        },

        dismissButton = {

            TextButton(
                onClick =
                    onCancelar
            ) {

                Text(
                    text =
                        "Cancelar"
                )
            }
        }
    )
}
