package cl.duoc.tiotecpreventivo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.tiotecpreventivo.ui.components.CampoContrasena
import cl.duoc.tiotecpreventivo.ui.components.CampoFormulario
import cl.duoc.tiotecpreventivo.ui.components.MensajeError
import cl.duoc.tiotecpreventivo.ui.components.TextoConCarga
import cl.duoc.tiotecpreventivo.ui.theme.TioTecPreventivoTheme
import cl.duoc.tiotecpreventivo.viewmodel.PasoRecuperacion
import cl.duoc.tiotecpreventivo.viewmodel.RecuperacionUiState

// #pantalla de recuperacion de contrasena (TT-37)
@Composable
fun RecuperacionScreen(
    modifier: Modifier = Modifier,
    uiState: RecuperacionUiState = RecuperacionUiState(),
    onCorreoChange: (String) -> Unit = {},
    onCodigoChange: (String) -> Unit = {},
    onNuevaChange: (String) -> Unit = {},
    onRepetirChange: (String) -> Unit = {},
    onPedirCodigo: () -> Unit = {},
    onConfirmar: () -> Unit = {},
    onVolverAPedir: () -> Unit = {},
    onVolverALogin: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Recuperar contraseña", style = MaterialTheme.typography.headlineMedium)

        when (uiState.paso) {
            PasoRecuperacion.PEDIR_CODIGO -> {
                Text(
                    text = "Escribe el correo de tu cuenta y te daremos un código de 6 dígitos.",
                    style = MaterialTheme.typography.bodyLarge
                )

                // #campo correo para pedir el codigo
                CampoFormulario(
                    valor = uiState.correo,
                    onValorChange = onCorreoChange,
                    etiqueta = "Correo",
                    error = uiState.errorCorreo,
                    ayuda = "El correo con el que te registraste.",
                    habilitado = !uiState.enviando,
                    tipoTeclado = KeyboardType.Email,
                    accionTeclado = ImeAction.Done
                )

                MensajeError(uiState.errorGeneral)

                Button(
                    // #boton pedir codigo
                    onClick = onPedirCodigo,
                    enabled = !uiState.enviando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextoConCarga(texto = "Pedir código", cargando = uiState.enviando, textoCargando = "Enviando…")
                }
            }

            PasoRecuperacion.INGRESAR_CODIGO -> {
                uiState.aviso?.let { Text(text = it, style = MaterialTheme.typography.bodyLarge) }

                // #codigo de demostracion (la app no envia correos)
                uiState.codigoDemo?.let { codigo ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "Código de demostración: $codigo", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "En un sistema real este código llegaría por correo. Vale 10 minutos.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                // #campo codigo de 6 digitos
                CampoFormulario(
                    valor = uiState.codigo,
                    onValorChange = onCodigoChange,
                    etiqueta = "Código",
                    error = uiState.errorCodigo,
                    ayuda = "6 dígitos.",
                    habilitado = !uiState.enviando,
                    tipoTeclado = KeyboardType.NumberPassword
                )

                CampoContrasena(
                    valor = uiState.nueva,
                    onValorChange = onNuevaChange,
                    etiqueta = "Contraseña nueva",
                    error = uiState.errorNueva,
                    ayuda = "De 8 a 64 caracteres, con letras y números.",
                    habilitado = !uiState.enviando
                )

                CampoContrasena(
                    valor = uiState.repetir,
                    onValorChange = onRepetirChange,
                    etiqueta = "Repite la contraseña nueva",
                    error = uiState.errorRepetir,
                    ayuda = "Debe ser igual a la anterior.",
                    habilitado = !uiState.enviando,
                    accionTeclado = ImeAction.Done
                )

                MensajeError(uiState.errorGeneral)

                Button(
                    // #boton cambiar contrasena
                    onClick = onConfirmar,
                    enabled = !uiState.enviando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextoConCarga(texto = "Cambiar contraseña", cargando = uiState.enviando)
                }

                TextButton(
                    // #boton pedir otro codigo
                    onClick = onVolverAPedir,
                    enabled = !uiState.enviando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Pedir otro código")
                }
            }

            PasoRecuperacion.LISTO -> {
                Text(
                    text = "Listo, cambiamos tu contraseña. Ya puedes iniciar sesión con la nueva.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        TextButton(
            // #boton volver al login
            onClick = onVolverALogin,
            enabled = !uiState.enviando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (uiState.paso == PasoRecuperacion.LISTO) "Ir a iniciar sesión" else "Volver a iniciar sesión")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RecuperacionPreview() {
    TioTecPreventivoTheme {
        RecuperacionScreen(
            uiState = RecuperacionUiState(
                paso = PasoRecuperacion.INGRESAR_CODIGO,
                aviso = "Si la cuenta existe, te enviamos un código.",
                codigoDemo = "123456"
            )
        )
    }
}
