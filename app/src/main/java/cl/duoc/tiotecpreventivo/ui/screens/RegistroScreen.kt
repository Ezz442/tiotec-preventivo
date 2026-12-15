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
import cl.duoc.tiotecpreventivo.viewmodel.RegistroUiState

// #pantalla de registro de usuario
@Composable
fun RegistroScreen(
    modifier: Modifier = Modifier,
    uiState: RegistroUiState = RegistroUiState(),
    onNombreChange: (String) -> Unit = {},
    onCorreoChange: (String) -> Unit = {},
    onContrasenaChange: (String) -> Unit = {},
    onRepetirChange: (String) -> Unit = {},
    onRegistrar: () -> Unit = {},
    onIrALogin: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Crear cuenta", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Usa datos ficticios: no ingreses tu correo ni tu contraseña reales.",
            style = MaterialTheme.typography.bodyLarge
        )

        // #campo nombre con validacion
        CampoFormulario(
            valor = uiState.nombre,
            onValorChange = onNombreChange,
            etiqueta = "Nombre",
            error = uiState.errorNombre,
            ayuda = "Entre 2 y 40 caracteres.",
            habilitado = !uiState.enviando
        )

        // #campo correo con validacion
        CampoFormulario(
            valor = uiState.correo,
            onValorChange = onCorreoChange,
            etiqueta = "Correo",
            error = uiState.errorCorreo,
            ayuda = "Por ejemplo nombre@tiotec.cl.",
            habilitado = !uiState.enviando,
            tipoTeclado = KeyboardType.Email
        )

        // #campo contrasena con validacion
        CampoContrasena(
            valor = uiState.contrasena,
            onValorChange = onContrasenaChange,
            etiqueta = "Contraseña",
            error = uiState.errorContrasena,
            ayuda = "De 8 a 64 caracteres, con letras y números.",
            habilitado = !uiState.enviando
        )

        // #campo repetir contrasena con validacion
        CampoContrasena(
            valor = uiState.repetir,
            onValorChange = onRepetirChange,
            etiqueta = "Repetir contraseña",
            error = uiState.errorRepetir,
            ayuda = "Escríbela otra vez.",
            habilitado = !uiState.enviando,
            accionTeclado = ImeAction.Done
        )

        MensajeError(uiState.errorGeneral)

        Button(
            // #boton crear cuenta
            onClick = onRegistrar,
            enabled = !uiState.enviando,
            modifier = Modifier.fillMaxWidth()
        ) {
            TextoConCarga(texto = "Crear cuenta", cargando = uiState.enviando, textoCargando = "Creando cuenta…")
        }

        TextButton(
            // #boton volver al login
            onClick = onIrALogin,
            enabled = !uiState.enviando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("¿Ya tienes cuenta? Inicia sesión")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegistroPreview() {
    TioTecPreventivoTheme {
        RegistroScreen(uiState = RegistroUiState(errorRepetir = "Las contraseñas no coinciden."))
    }
}
