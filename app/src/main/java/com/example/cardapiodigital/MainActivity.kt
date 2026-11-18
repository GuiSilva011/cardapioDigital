package com.example.cardapiodigital

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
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

private val MenuBackground = Color(0xFF080705)
private val MenuCard = Color(0xFF15120E)
private val MenuGold = Color(0xFFD0A85C)
private val MenuGoldSoft = Color(0xFF9A7E49)
private val MenuWhite = Color(0xFFF7F2E8)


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
                },

                onAbrirAdministracao = {
                    mostrarDialogAcessoAdmin = true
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
            .background(MenuBackground)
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
                        vertical = if (useColumns) 40.dp else 26.dp
                    )
                ),
            verticalArrangement = Arrangement.spacedBy(
                if (useColumns) 38.dp else 28.dp
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = if (useColumns) 88.dp else 72.dp)
                        .background(MenuGold)
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        text = "Carta da casa",
                        style = if (useColumns) {
                            MaterialTheme.typography.displayMedium
                        } else {
                            MaterialTheme.typography.headlineLarge
                        },
                        color = MenuGold
                    )
                    Text(
                        text = "Escolha entre apresentar o cardápio ou gerenciar o catálogo.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MenuWhite.copy(alpha = 0.78f)
                    )
                }
            }

            if (useColumns) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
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
                    verticalArrangement = Arrangement.spacedBy(14.dp)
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
    val container = if (principal) MenuGold else MenuCard
    val titleColor = if (principal) MenuBackground else MenuGold
    val bodyColor = if (principal) MenuBackground.copy(alpha = 0.76f) else MenuWhite.copy(alpha = 0.74f)

    Card(
        modifier = modifier
            .heightIn(min = 260.dp, max = 260.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(
            topStart = if (principal) 4.dp else 18.dp,
            topEnd = 18.dp,
            bottomEnd = 18.dp,
            bottomStart = 18.dp
        ),
        colors = CardDefaults.cardColors(containerColor = container),
        border = if (principal) {
            null
        } else {
            BorderStroke(1.dp, MenuGoldSoft.copy(alpha = 0.55f))
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(26.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .background(
                        color = if (principal) {
                            MenuBackground.copy(alpha = 0.10f)
                        } else {
                            MenuGold.copy(alpha = 0.10f)
                        },
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = imagemRes),
                    contentDescription = null,
                    modifier = Modifier.size(58.dp),
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(titleColor)
                )
            }
            Text(
                text = titulo,
                style = MaterialTheme.typography.headlineMedium,
                color = titleColor
            )
            Text(
                text = descricao,
                style = MaterialTheme.typography.bodyLarge,
                color = bodyColor
            )
        }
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
