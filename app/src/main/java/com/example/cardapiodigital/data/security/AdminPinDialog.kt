package com.example.cardapiodigital.data.security

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

/*
 * Diálogos seguem o padrão Material 3: cores do tema,
 * ações como botões de texto e erro exibido no próprio campo.
 */

@Composable
fun AdminAccessDialog(
    pinConfigurado: Boolean,
    onDismiss: () -> Unit,
    onValidarPin: (String) -> Boolean,
    onCriarPin: (String) -> Unit,
    onAcessoLiberado: () -> Unit
) {
    var pin by
    rememberSaveable {
        mutableStateOf("")
    }

    var confirmacaoPin by
    rememberSaveable {
        mutableStateOf("")
    }

    var mensagemErro by
    rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val confirmar = {
        mensagemErro = null

        if (!AdminPinStore.pinValido(pin)) {
            mensagemErro =
                "Digite um PIN com ${AdminPinStore.PIN_LENGTH} números."
        } else if (!pinConfigurado && pin != confirmacaoPin) {
            mensagemErro =
                "Os dois PINs não são iguais."
        } else if (pinConfigurado && !onValidarPin(pin)) {
            pin = ""
            mensagemErro =
                "PIN incorreto. Tente novamente."
        } else {
            if (!pinConfigurado) {
                onCriarPin(pin)
            }

            onAcessoLiberado()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,

        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ),

        modifier = Modifier
            .fillMaxWidth(0.92f)
            .widthIn(max = 480.dp)
            .imePadding(),

        title = {
            Text(
                text =
                    if (pinConfigurado) {
                        "Acesso administrativo"
                    } else {
                        "Criar PIN administrativo"
                    }
            )
        },

        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement =
                    Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text =
                        if (pinConfigurado) {
                            "Digite o PIN para abrir o painel."
                        } else {
                            "No primeiro acesso, crie um PIN de ${AdminPinStore.PIN_LENGTH} números. Ele ficará salvo somente neste tablet."
                        }
                )

                PinField(
                    value = pin,
                    onValueChange = {
                        pin = it
                        mensagemErro = null
                    },
                    label =
                        if (pinConfigurado) {
                            "PIN"
                        } else {
                            "Novo PIN"
                        },
                    erro = if (pinConfigurado) mensagemErro else null,
                    imeAction =
                        if (pinConfigurado) {
                            ImeAction.Done
                        } else {
                            ImeAction.Next
                        },
                    onDone = confirmar
                )

                if (!pinConfigurado) {
                    PinField(
                        value =
                            confirmacaoPin,
                        onValueChange = {
                            confirmacaoPin = it
                            mensagemErro = null
                        },
                        label =
                            "Confirmar PIN",
                        erro = mensagemErro,
                        imeAction =
                            ImeAction.Done,
                        onDone =
                            confirmar
                    )
                }
            }
        },

        confirmButton = {
            TextButton(
                onClick = confirmar,

                enabled =
                    if (pinConfigurado) {
                        pin.length == AdminPinStore.PIN_LENGTH
                    } else {
                        pin.length == AdminPinStore.PIN_LENGTH &&
                                confirmacaoPin.length == AdminPinStore.PIN_LENGTH
                    }
            ) {
                Text(
                    text =
                        if (pinConfigurado) {
                            "Entrar"
                        } else {
                            "Criar e entrar"
                        }
                )
            }
        },

        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun AlterarAdminPinDialog(
    onDismiss: () -> Unit,
    onAlterarPin: (
        pinAtual: String,
        novoPin: String
    ) -> Boolean,
    onPinAlterado: () -> Unit
) {
    var pinAtual by
    rememberSaveable {
        mutableStateOf("")
    }

    var novoPin by
    rememberSaveable {
        mutableStateOf("")
    }

    var confirmacaoPin by
    rememberSaveable {
        mutableStateOf("")
    }

    var mensagemErro by
    rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val confirmar = {
        mensagemErro = null

        when {
            !AdminPinStore.pinValido(pinAtual) ||
                    !AdminPinStore.pinValido(novoPin) -> {
                mensagemErro =
                    "Todos os PINs devem ter ${AdminPinStore.PIN_LENGTH} números."
            }

            novoPin != confirmacaoPin -> {
                mensagemErro =
                    "A confirmação não corresponde ao novo PIN."
            }

            novoPin == pinAtual -> {
                mensagemErro =
                    "Escolha um PIN diferente do atual."
            }

            !onAlterarPin(
                pinAtual,
                novoPin
            ) -> {
                pinAtual = ""
                mensagemErro =
                    "O PIN atual está incorreto."
            }

            else -> {
                onPinAlterado()
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,

        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ),

        modifier = Modifier
            .fillMaxWidth(0.92f)
            .widthIn(max = 480.dp)
            .imePadding(),

        title = {
            Text("Alterar PIN")
        },

        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement =
                    Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text =
                        "Confirme o PIN atual antes de cadastrar um novo."
                )

                PinField(
                    value = pinAtual,
                    onValueChange = {
                        pinAtual = it
                        mensagemErro = null
                    },
                    label = "PIN atual",
                    imeAction = ImeAction.Next
                )

                PinField(
                    value = novoPin,
                    onValueChange = {
                        novoPin = it
                        mensagemErro = null
                    },
                    label = "Novo PIN",
                    imeAction = ImeAction.Next
                )

                PinField(
                    value = confirmacaoPin,
                    onValueChange = {
                        confirmacaoPin = it
                        mensagemErro = null
                    },
                    label = "Confirmar novo PIN",
                    erro = mensagemErro,
                    imeAction = ImeAction.Done,
                    onDone = confirmar
                )
            }
        },

        confirmButton = {
            TextButton(
                onClick = confirmar,

                enabled =
                    pinAtual.length == AdminPinStore.PIN_LENGTH &&
                            novoPin.length == AdminPinStore.PIN_LENGTH &&
                            confirmacaoPin.length == AdminPinStore.PIN_LENGTH
            ) {
                Text("Salvar novo PIN")
            }
        },

        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun PinField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    imeAction: ImeAction,
    erro: String? = null,
    onDone: () -> Unit = {}
) {
    OutlinedTextField(
        value = value,

        onValueChange = { novoValor ->
            if (
                novoValor.length <= AdminPinStore.PIN_LENGTH &&
                novoValor.all { caractere ->
                    caractere.isDigit()
                }
            ) {
                onValueChange(novoValor)
            }
        },

        modifier =
            Modifier.fillMaxWidth(),

        label = {
            Text(label)
        },

        singleLine = true,

        isError = erro != null,

        supportingText = erro?.let { mensagem ->
            {
                Text(
                    text = mensagem,
                    color = MaterialTheme.colorScheme.error
                )
            }
        },

        visualTransformation =
            PasswordVisualTransformation(),

        keyboardOptions =
            KeyboardOptions(
                keyboardType =
                    KeyboardType.NumberPassword,
                imeAction =
                    imeAction
            ),

        keyboardActions =
            KeyboardActions(
                onDone = {
                    onDone()
                }
            )
    )
}
