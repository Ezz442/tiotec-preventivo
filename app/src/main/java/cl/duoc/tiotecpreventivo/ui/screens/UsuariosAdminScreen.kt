package cl.duoc.tiotecpreventivo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.tiotecpreventivo.domain.CuentaUsuario
import cl.duoc.tiotecpreventivo.domain.RolUsuario
import cl.duoc.tiotecpreventivo.ui.components.MensajeError
import cl.duoc.tiotecpreventivo.ui.theme.TioTecPreventivoTheme
import cl.duoc.tiotecpreventivo.viewmodel.UsuariosAdminUiState

// #pantalla de gestion de usuarios (solo administrador, TT-38)
@Composable
fun UsuariosAdminScreen(
    uiState: UsuariosAdminUiState,
    /** Id de la cuenta que está mirando la pantalla: no puede eliminarse a sí misma. */
    actorId: Long,
    modifier: Modifier = Modifier,
    onFiltrar: (RolUsuario?) -> Unit = {},
    onCambiarRol: (CuentaUsuario, RolUsuario) -> Unit = { _, _ -> },
    onAlternarActivo: (CuentaUsuario) -> Unit = {},
    onPedirEliminar: (CuentaUsuario) -> Unit = {},
    onConfirmarEliminar: () -> Unit = {},
    onCancelarEliminar: () -> Unit = {},
    onReintentar: () -> Unit = {},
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
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "Gestión de usuarios", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "Cambia el rol, desactiva o elimina cuentas. Debe quedar al menos un administrador activo.",
                style = MaterialTheme.typography.bodyMedium
            )

            // #filtro por rol
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = uiState.filtroRol == null,
                        onClick = { onFiltrar(null) },
                        label = { Text("Todos") }
                    )
                }
                items(RolUsuario.entries) { rol ->
                    FilterChip(
                        selected = uiState.filtroRol == rol,
                        onClick = { onFiltrar(rol) },
                        label = { Text(rol.etiqueta) }
                    )
                }
            }

            MensajeError(uiState.errorOperacion)

            when {
                uiState.cargando -> {
                    CircularProgressIndicator()
                    Text("Cargando usuarios…")
                }

                uiState.errorCarga != null -> {
                    MensajeError(uiState.errorCarga)
                    Button(onClick = onReintentar) { Text("Reintentar") }
                }

                uiState.visibles.isEmpty() -> Text("No hay usuarios con ese rol.")

                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(uiState.visibles, key = { it.id }) { cuenta ->
                        TarjetaCuenta(
                            cuenta = cuenta,
                            esUnoMismo = cuenta.id == actorId,
                            ocupada = uiState.operandoId != null,
                            onCambiarRol = { rol -> onCambiarRol(cuenta, rol) },
                            onAlternarActivo = { onAlternarActivo(cuenta) },
                            onEliminar = { onPedirEliminar(cuenta) }
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbar,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }

    // #confirmar la eliminacion de una cuenta
    uiState.cuentaPorEliminar?.let { cuenta ->
        AlertDialog(
            onDismissRequest = onCancelarEliminar,
            title = { Text("Eliminar cuenta") },
            text = { Text("Se eliminará la cuenta de ${cuenta.nombre} (${cuenta.correo}). No se puede deshacer.") },
            confirmButton = { Button(onClick = onConfirmarEliminar) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = onCancelarEliminar) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun TarjetaCuenta(
    cuenta: CuentaUsuario,
    esUnoMismo: Boolean,
    ocupada: Boolean,
    onCambiarRol: (RolUsuario) -> Unit,
    onAlternarActivo: () -> Unit,
    onEliminar: () -> Unit
) {
    var menuAbierto by remember(cuenta.id) { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (esUnoMismo) "${cuenta.nombre} (tú)" else cuenta.nombre,
                style = MaterialTheme.typography.titleMedium
            )
            Text(text = cuenta.correo, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "${cuenta.rol.etiqueta} · ${if (cuenta.activo) "Activa" else "Desactivada"}",
                style = MaterialTheme.typography.bodyMedium
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box {
                    // #boton cambiar rol
                    OutlinedButton(onClick = { menuAbierto = true }, enabled = !ocupada) {
                        Text("Cambiar rol")
                    }
                    DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                        RolUsuario.entries.forEach { rol ->
                            DropdownMenuItem(
                                text = { Text(rol.etiqueta) },
                                onClick = {
                                    menuAbierto = false
                                    onCambiarRol(rol)
                                }
                            )
                        }
                    }
                }

                // #boton activar o desactivar
                OutlinedButton(onClick = onAlternarActivo, enabled = !ocupada) {
                    Text(if (cuenta.activo) "Desactivar" else "Activar")
                }

                // #boton eliminar usuario
                OutlinedButton(onClick = onEliminar, enabled = !ocupada && !esUnoMismo) {
                    Text("Eliminar")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun UsuariosAdminPreview() {
    TioTecPreventivoTheme {
        UsuariosAdminScreen(
            uiState = UsuariosAdminUiState(
                cargando = false,
                cuentas = listOf(
                    CuentaUsuario(1, "Admin Alicia", "admin@tiotec.cl", RolUsuario.ADMINISTRADOR, true),
                    CuentaUsuario(4, "Usuario Ursula", "usuario@tiotec.cl", RolUsuario.USUARIO, true)
                )
            ),
            actorId = 1
        )
    }
}
