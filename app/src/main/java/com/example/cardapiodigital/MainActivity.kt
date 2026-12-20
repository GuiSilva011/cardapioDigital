package com.example.cardapiodigital

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cardapiodigital.data.security.AdminAccessDialog
import com.example.cardapiodigital.data.security.AdminPinStore
import com.example.cardapiodigital.data.security.AlterarAdminPinDialog
import com.example.cardapiodigital.ui.admin.AdminHomeScreen
import com.example.cardapiodigital.ui.admin.BebidasAdminScreen
import com.example.cardapiodigital.ui.admin.CardapiosAdminScreen
import com.example.cardapiodigital.ui.admin.SelecionarBebidasCardapioScreen
import com.example.cardapiodigital.ui.cardapio.CardapioPublicoScreen
import com.example.cardapiodigital.ui.theme.AppMaxContentWidth
import com.example.cardapiodigital.ui.theme.AppWindowSize
import com.example.cardapiodigital.ui.theme.CardapioDigitalTheme
import com.example.cardapiodigital.ui.theme.appPagePadding
import com.example.cardapiodigital.ui.theme.appWindowSize
import com.example.cardapiodigital.viewmodel.BebidaViewModel
import com.example.cardapiodigital.viewmodel.CardapioViewModel


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CardapioDigitalTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AplicativoCardapio()
                }
            }
        }
    }
}


@Composable
fun AplicativoCardapio() {

    val context =
        LocalContext.current

    val adminPinStore =
        remember {
            AdminPinStore(
                context.applicationContext
            )
        }

    /*
     * VIEWMODELS
     */
    val bebidaViewModel: BebidaViewModel =
        viewModel()

    val cardapioViewModel: CardapioViewModel =
        viewModel()


    /*
     * TELA ATUAL
     */
    var telaAtual by rememberSaveable {
        mutableStateOf("inicio")
    }

    var adminDesbloqueado by rememberSaveable {
        mutableStateOf(false)
    }

    var pinConfigurado by rememberSaveable {
        mutableStateOf(
            adminPinStore.possuiPin()
        )
    }

    var mostrarDialogAcessoAdmin by rememberSaveable {
        mutableStateOf(false)
    }

    var mostrarDialogAlterarPin by rememberSaveable {
        mutableStateOf(false)
    }


    /*
     * CARDÁPIO SELECIONADO PARA
     * GERENCIAMENTO DAS BEBIDAS
     */
    var cardapioSelecionadoId by rememberSaveable {
        mutableStateOf(0L)
    }

    var cardapioSelecionadoNome by rememberSaveable {
        mutableStateOf("")
    }


    /*
     * NAVEGAÇÃO
     */
    BackHandler(
        enabled =
            telaAtual != "inicio"
    ) {

        telaAtual =
            when (telaAtual) {
                "bebidas",
                "cardapios" -> "admin"

                "selecionar_bebidas" -> "cardapios"

                "admin" -> {
                    adminDesbloqueado = false
                    "inicio"
                }

                else -> "inicio"
            }
    }


    when (telaAtual) {

        /*
         * =================================================
         * TELA INICIAL
         * =================================================
         */
        "inicio" -> {

            TelaInicial(

                /*
                 * A opção Visualizar cardápio
                 * abre a tela pública.
                 */
                onAbrirCardapio = {
                    telaAtual = "cardapio_publico"
                },

                onAbrirAdministracao = {
                    mostrarDialogAcessoAdmin = true
                }
            )
        }


        /*
         * =================================================
         * CARDÁPIO PÚBLICO
         * =================================================
         *
         * Essa é a tela que o cliente verá.
         */
        "cardapio_publico" -> {

            CardapioPublicoScreen(
                viewModel = cardapioViewModel,

                onVoltarMenu = {
                    telaAtual = "inicio"
                }
            )
        }


        /*
         * =================================================
         * HOME ADMINISTRATIVA
         * =================================================
         */
        "admin" -> {

            AdminHomeScreen(

                onAbrirBebidas = {
                    telaAtual = "bebidas"
                },

                onAbrirCardapios = {
                    telaAtual = "cardapios"
                },

                onVoltarMenu = {
                    adminDesbloqueado = false
                    telaAtual = "inicio"
                },

                onExibirCardapio = {
                    adminDesbloqueado = false
                    telaAtual = "cardapio_publico"
                },

                onAlterarPin = {
                    mostrarDialogAlterarPin = true
                }
            )
        }


        /*
         * =================================================
         * GERENCIAMENTO DE BEBIDAS
         * =================================================
         */
        "bebidas" -> {

            BebidasAdminScreen(
                viewModel = bebidaViewModel,

                onVoltar = {
                    telaAtual = "admin"
                }
            )
        }


        /*
         * =================================================
         * GERENCIAMENTO DE CARDÁPIOS
         * =================================================
         */
        "cardapios" -> {

            CardapiosAdminScreen(
                viewModel = cardapioViewModel,

                onVoltar = {
                    telaAtual = "admin"
                },

                onGerenciarBebidas = { cardapio ->

                    cardapioSelecionadoId =
                        cardapio.id

                    cardapioSelecionadoNome =
                        cardapio.nome

                    telaAtual =
                        "selecionar_bebidas"
                }
            )
        }


        /*
         * =================================================
         * SELEÇÃO DAS BEBIDAS DO CARDÁPIO
         * =================================================
         */
        "selecionar_bebidas" -> {

            SelecionarBebidasCardapioScreen(
                cardapioId =
                    cardapioSelecionadoId,

                nomeCardapio =
                    cardapioSelecionadoNome,

                viewModel =
                    cardapioViewModel,

                onVoltar = {
                    telaAtual = "cardapios"
                }
            )
        }
    }

    if (mostrarDialogAcessoAdmin) {
        AdminAccessDialog(
            pinConfigurado =
                pinConfigurado,

            onDismiss = {
                mostrarDialogAcessoAdmin = false
            },

            onValidarPin = { pin ->
                adminPinStore.validarPin(pin)
            },

            onCriarPin = { pin ->
                adminPinStore.salvarPin(pin)
                pinConfigurado = true

                Toast.makeText(
                    context,
                    "PIN administrativo criado.",
                    Toast.LENGTH_SHORT
                ).show()
            },

            onAcessoLiberado = {
                adminDesbloqueado = true
                mostrarDialogAcessoAdmin = false
                telaAtual = "admin"
            }
        )
    }

    if (
        mostrarDialogAlterarPin &&
        adminDesbloqueado
    ) {
        AlterarAdminPinDialog(
            onDismiss = {
                mostrarDialogAlterarPin = false
            },

            onAlterarPin = { pinAtual, novoPin ->
                if (
                    adminPinStore.validarPin(
                        pinAtual
                    )
                ) {
                    adminPinStore.salvarPin(
                        novoPin
                    )

                    true
                } else {
                    false
                }
            },

            onPinAlterado = {
                mostrarDialogAlterarPin = false

                Toast.makeText(
                    context,
                    "PIN alterado com sucesso.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }
}


@Composable
private fun TelaInicial(
    onAbrirCardapio: () -> Unit,
    onAbrirAdministracao: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val windowSize = appWindowSize(maxWidth)
        val horizontalPadding = appPagePadding(maxWidth)
        val useColumns = windowSize != AppWindowSize.Compact

        Column(
            modifier = Modifier
                .widthIn(max = AppMaxContentWidth)
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(
                    PaddingValues(
                        horizontal = horizontalPadding,
                        vertical = if (useColumns) 40.dp else 24.dp
                    )
                ),
            verticalArrangement = Arrangement.spacedBy(
                if (useColumns) 32.dp else 24.dp
            )
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Carta da casa",
                    style = if (useColumns) {
                        MaterialTheme.typography.displaySmall
                    } else {
                        MaterialTheme.typography.headlineLarge
                    },
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Escolha entre apresentar o cardápio ou gerenciar o catálogo.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (useColumns) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    OpcaoInicial(
                        titulo = "Abrir o cardápio",
                        descricao = "Apresente a seleção ativa aos convidados.",
                        imagemRes = R.drawable.cardapio_bebida,
                        principal = true,
                        modifier = Modifier.weight(1f),
                        onClick = onAbrirCardapio
                    )
                    OpcaoInicial(
                        titulo = "Administrar",
                        descricao = "Edite bebidas, festas e o PIN de acesso.",
                        imagemRes = R.drawable.admin,
                        principal = false,
                        modifier = Modifier.weight(1f),
                        onClick = onAbrirAdministracao
                    )
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OpcaoInicial(
                        titulo = "Abrir o cardápio",
                        descricao = "Apresente a seleção ativa aos convidados.",
                        imagemRes = R.drawable.cardapio_bebida,
                        principal = true,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onAbrirCardapio
                    )
                    OpcaoInicial(
                        titulo = "Administrar",
                        descricao = "Edite bebidas, festas e o PIN de acesso.",
                        imagemRes = R.drawable.admin,
                        principal = false,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onAbrirAdministracao
                    )
                }
            }

        }
    }
}

@Composable
private fun OpcaoInicial(
    titulo: String,
    descricao: String,
    imagemRes: Int,
    principal: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val conteudo: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(
                        color = if (principal) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        shape = MaterialTheme.shapes.large
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = imagemRes),
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(
                        if (principal) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        }
                    )
                )
            }
            Text(
                text = titulo,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = descricao,
                style = MaterialTheme.typography.bodyLarge,
                color = if (principal) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }

    // Ação principal usa um card preenchido; a secundária, um card com contorno.
    if (principal) {
        Card(
            onClick = onClick,
            modifier = modifier.heightIn(min = 240.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        ) { conteudo() }
    } else {
        OutlinedCard(
            onClick = onClick,
            modifier = modifier.heightIn(min = 240.dp)
        ) { conteudo() }
    }
}


@Preview(
    name = "Telefone",
    widthDp = 360,
    heightDp = 800,
    showBackground = true
)
@Composable
private fun TelaInicialPhonePreview() {
    CardapioDigitalTheme {
        TelaInicial(
            onAbrirCardapio = {},
            onAbrirAdministracao = {}
        )
    }
}

@Preview(
    name = "Tablet",
    widthDp = 1280,
    heightDp = 800,
    showBackground = true
)
@Composable
private fun TelaInicialTabletPreview() {

    CardapioDigitalTheme {

        TelaInicial(
            onAbrirCardapio = {},
            onAbrirAdministracao = {}
        )
    }
}


@Preview(
    name = "Tablet vertical",
    widthDp = 800,
    heightDp = 1280,
    showBackground = true
)
@Composable
private fun TelaInicialVerticalPreview() {

    CardapioDigitalTheme {

        TelaInicial(
            onAbrirCardapio = {},
            onAbrirAdministracao = {}
        )
    }
}
