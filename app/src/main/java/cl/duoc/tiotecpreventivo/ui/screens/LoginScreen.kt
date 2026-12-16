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
import cl.duoc.tiotecpreventivo.viewmodel.LoginUiState

// #pantalla de inicio de sesion
@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    uiState: LoginUiState = LoginUiState(),
    onCorreoChange: (String) -> Unit = {},
    onContrasenaChange: (String) -> Unit = {},
    onIniciarSesion: () -> Unit = {},
    onIrARegistro: () -> Unit = {},
    onOlvideContrasena: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "TíoTec Preventivo", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Inicia sesión para ver tus dispositivos, evaluaciones y solicitudes.",
            style = MaterialTheme.typography.bodyLarge
        )

        // #campo correo con validacion
        CampoFormulario(
            valor = uiState.correo,
            onValorChange = onCorreoChange,
            etiqueta = "Correo",
            error = uiState.errorCorreo,
            ayuda = "Usa un correo ficticio, por ejemplo nombre@tiotec.cl.",
            habilitado = !uiState.enviando,
            tipoTeclado = KeyboardType.Email
        )

        // #campo contrasena con validacion
        CampoContrasena(
            valor = uiState.contrasena,
            onValorChange = onContrasenaChange,
            etiqueta = "Contraseña",
            error = uiState.errorContrasena,
            ayuda = "La que usaste al registrarte.",
            habilitado = !uiState.enviando,
            accionTeclado = ImeAction.Done
        )

        MensajeError(uiState.errorGeneral)

        Button(
            // #boton iniciar sesion
            onClick = onIniciarSesion,
            enabled = !uiState.enviando,
            modifier = Modifier.fillMaxWidth()
        ) {
            TextoConCarga(texto = "Iniciar sesión", cargando = uiState.enviando, textoCargando = "Ingresando…")
        }

        TextButton(
            // #boton ir a recuperar contrasena (TT-37)
            onClick = onOlvideContrasena,
            enabled = !uiState.enviando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("¿Olvidaste tu contraseña?")
        }

        TextButton(
            // #boton ir a registro
            onClick = onIrARegistro,
            enabled = !uiState.enviando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("¿No tienes cuenta? Regístrate")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginPreview() {
    TioTecPreventivoTheme {
        LoginScreen(uiState = LoginUiState(errorCorreo = "Ingresa un correo válido, por ejemplo nombre@tiotec.cl."))
    }
}
