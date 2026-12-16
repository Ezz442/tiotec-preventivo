package cl.duoc.tiotecpreventivo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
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
import cl.duoc.tiotecpreventivo.viewmodel.CuentaUiState

// #pantalla "Mi cuenta": editar datos y cambiar contrasena (TT-37)
@Composable
fun CuentaScreen(
    modifier: Modifier = Modifier,
    uiState: CuentaUiState = CuentaUiState(),
    onNombreChange: (String) -> Unit = {},
    onCorreoChange: (String) -> Unit = {},
    onGuardarDatos: () -> Unit = {},
    onActualChange: (String) -> Unit = {},
    onNuevaChange: (String) -> Unit = {},
    onRepetirChange: (String) -> Unit = {},
    onCambiarContrasena: () -> Unit = {},
    onConsumirMensaje: () -> Unit = {}
) {
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let { mensaje ->
            snackbar.showSnackbar(mensaje)
            onConsumirMensaje()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Mi cuenta", style = MaterialTheme.typography.headlineMedium)

            Text(text = "Tus datos de acceso", style = MaterialTheme.typography.titleMedium)

            // #campo nombre de la cuenta
            CampoFormulario(
                valor = uiState.nombre,
                onValorChange = onNombreChange,
                etiqueta = "Nombre",
                error = uiState.errorNombre,
                ayuda = "Usa un nombre de prueba, entre 2 y 40 caracteres.",
                habilitado = !uiState.guardandoDatos
            )

            // #campo correo de la cuenta
            CampoFormulario(
                valor = uiState.correo,
                onValorChange = onCorreoChange,
                etiqueta = "Correo",
                error = uiState.errorCorreo,
                ayuda = "Es el que usas para iniciar sesión.",
                habilitado = !uiState.guardandoDatos,
                tipoTeclado = KeyboardType.Email,
                accionTeclado = ImeAction.Done
            )

            MensajeError(uiState.errorDatos)

            Button(
                // #boton guardar datos de la cuenta
                onClick = onGuardarDatos,
                enabled = !uiState.guardandoDatos,
                modifier = Modifier.fillMaxWidth()
            ) {
                TextoConCarga(texto = "Guardar datos", cargando = uiState.guardandoDatos)
            }

            HorizontalDivider()

            Text(text = "Cambiar contraseña", style = MaterialTheme.typography.titleMedium)

            CampoContrasena(
                valor = uiState.actual,
                onValorChange = onActualChange,
                etiqueta = "Contraseña actual",
                error = uiState.errorActual,
                ayuda = "La que usas ahora.",
                habilitado = !uiState.cambiandoContrasena
            )

            CampoContrasena(
                valor = uiState.nueva,
                onValorChange = onNuevaChange,
                etiqueta = "Contraseña nueva",
                error = uiState.errorNueva,
                ayuda = "De 8 a 64 caracteres, con letras y números.",
                habilitado = !uiState.cambiandoContrasena
            )

            CampoContrasena(
                valor = uiState.repetir,
                onValorChange = onRepetirChange,
                etiqueta = "Repite la contraseña nueva",
                error = uiState.errorRepetir,
                ayuda = "Debe ser igual a la anterior.",
                habilitado = !uiState.cambiandoContrasena,
                accionTeclado = ImeAction.Done
            )

            MensajeError(uiState.errorContrasena)

            Button(
                // #boton cambiar contrasena
                onClick = onCambiarContrasena,
                enabled = !uiState.cambiandoContrasena,
                modifier = Modifier.fillMaxWidth()
            ) {
                TextoConCarga(texto = "Cambiar contraseña", cargando = uiState.cambiandoContrasena)
            }
        }

        SnackbarHost(
            hostState = snackbar,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CuentaPreview() {
    TioTecPreventivoTheme {
        CuentaScreen(uiState = CuentaUiState(nombre = "Ana Pérez", correo = "ana@tiotec.cl"))
    }
}
