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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.tiotecpreventivo.data.catalogo.Categoria
import cl.duoc.tiotecpreventivo.ui.components.GrupoOpciones
import cl.duoc.tiotecpreventivo.ui.components.MensajeError
import cl.duoc.tiotecpreventivo.ui.components.TextoConCarga
import cl.duoc.tiotecpreventivo.ui.theme.TioTecPreventivoTheme
import cl.duoc.tiotecpreventivo.viewmodel.EditarSolicitudUiState

// #pantalla editar solicitud (TT-40)
@Composable
fun EditarSolicitudScreen(
    uiState: EditarSolicitudUiState,
    modifier: Modifier = Modifier,
    onAliasChange: (String) -> Unit = {},
    onCategoriaChange: (Categoria) -> Unit = {},
    onGuardar: () -> Unit = {},
    onReintentar: () -> Unit = {},
    onVolver: () -> Unit = {}
) {
    val snackbar = remember { SnackbarHostState() }
    // Muestra la confirmación y, al cerrarse, vuelve al detalle.
    LaunchedEffect(uiState.guardada) {
        if (uiState.guardada) {
            snackbar.showSnackbar("Solicitud actualizada.")
            onVolver()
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
            when {
                uiState.cargando -> CircularProgressIndicator()

                uiState.errorCarga != null -> {
                    MensajeError(uiState.errorCarga)
                    Button(onClick = onReintentar) { Text("Reintentar") }
                    OutlinedButton(onClick = onVolver) { Text("Volver") }
                }

                else -> {
                    val habilitado = !uiState.guardando && !uiState.guardada
                    OutlinedTextField(
                        value = uiState.alias,
                        onValueChange = onAliasChange,
                        label = { Text("Alias ficticio") },
                        singleLine = true,
                        enabled = habilitado,
                        isError = uiState.errorAlias != null,
                        supportingText = { Text(uiState.errorAlias ?: "Entre 2 y 30 caracteres.") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Categoría", style = MaterialTheme.typography.titleMedium)
                    GrupoOpciones(
                        opciones = Categoria.entries,
                        seleccionada = uiState.categoria,
                        etiqueta = { it.nombre },
                        habilitado = habilitado,
                        onSeleccionar = onCategoriaChange
                    )
                    MensajeError(uiState.errorCategoria)
                    Button(onClick = onGuardar, enabled = habilitado, modifier = Modifier.fillMaxWidth()) {
                        TextoConCarga(texto = "Guardar cambios", cargando = uiState.guardando)
                    }
                    MensajeError(uiState.errorGuardado)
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
}

@Preview(showBackground = true)
@Composable
fun EditarSolicitudPreview() {
    TioTecPreventivoTheme {
        EditarSolicitudScreen(
            uiState = EditarSolicitudUiState(cargando = false, alias = "Prueba", categoria = Categoria.RESPALDOS)
        )
    }
}
