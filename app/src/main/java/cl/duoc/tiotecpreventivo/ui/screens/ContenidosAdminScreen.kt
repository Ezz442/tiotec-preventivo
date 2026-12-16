package cl.duoc.tiotecpreventivo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.tiotecpreventivo.data.catalogo.Categoria
import cl.duoc.tiotecpreventivo.data.catalogo.Contenido
import cl.duoc.tiotecpreventivo.ui.components.GrupoOpciones
import cl.duoc.tiotecpreventivo.ui.components.MensajeError
import cl.duoc.tiotecpreventivo.ui.components.TextoConCarga
import cl.duoc.tiotecpreventivo.ui.theme.TioTecPreventivoTheme
import cl.duoc.tiotecpreventivo.viewmodel.ContenidosAdminUiState

// #pantalla de gestion de contenidos (solo administrador, TT-39)
@Composable
fun ContenidosAdminScreen(
    uiState: ContenidosAdminUiState,
    modifier: Modifier = Modifier,
    onCategoriaChange: (Categoria) -> Unit = {},
    onTituloChange: (String) -> Unit = {},
    onResumenChange: (String) -> Unit = {},
    onCuerpoChange: (String) -> Unit = {},
    onGuardar: () -> Unit = {},
    onCancelar: () -> Unit = {},
    onEditar: (Contenido) -> Unit = {},
    onEliminar: (String) -> Unit = {},
    onConsumirMensaje: () -> Unit = {}
) {
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let {
            snackbar.showSnackbar(it)
            onConsumirMensaje()
        }
    }
    var porEliminar by rememberSaveable { mutableStateOf<String?>(null) }
    val scroll = rememberScrollState()
    // Al tocar Editar, sube hasta el formulario.
    LaunchedEffect(uiState.editandoId) {
        if (uiState.editandoId != null) scroll.animateScrollTo(0)
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(scroll)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (uiState.editandoId == null) "Nuevo contenido" else "Editar contenido",
                style = MaterialTheme.typography.headlineSmall
            )
            Text("Categoría", style = MaterialTheme.typography.titleMedium)
            GrupoOpciones(
                opciones = Categoria.entries,
                seleccionada = uiState.categoria,
                etiqueta = { it.nombre },
                habilitado = !uiState.guardando,
                onSeleccionar = onCategoriaChange
            )
            MensajeError(uiState.errorCategoria)

            CampoContenido("Título", uiState.titulo, uiState.errorTitulo, !uiState.guardando, 1, onTituloChange)
            CampoContenido("Resumen", uiState.resumen, uiState.errorResumen, !uiState.guardando, 2, onResumenChange)
            CampoContenido("Texto", uiState.cuerpo, uiState.errorCuerpo, !uiState.guardando, 5, onCuerpoChange)

            Button(onClick = onGuardar, enabled = !uiState.guardando, modifier = Modifier.fillMaxWidth()) {
                TextoConCarga(texto = "Guardar contenido", cargando = uiState.guardando)
            }
            if (uiState.editandoId != null) {
                OutlinedButton(onClick = onCancelar, modifier = Modifier.fillMaxWidth()) {
                    Text("Cancelar edición")
                }
            }
            MensajeError(uiState.errorOperacion)

            Text("Contenidos creados", style = MaterialTheme.typography.titleLarge)
            Text("Los contenidos que vienen con la app no se editan.")
            when {
                uiState.cargando -> CircularProgressIndicator()
                uiState.errorCarga != null -> MensajeError(uiState.errorCarga)
                uiState.contenidos.isEmpty() -> Text("Todavía no has creado contenidos.")
                else -> uiState.contenidos.forEach { contenido ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(contenido.categoria.nombre, style = MaterialTheme.typography.labelLarge)
                            Text(contenido.titulo, style = MaterialTheme.typography.titleMedium)
                            Text(contenido.resumen)
                            Row {
                                TextButton(onClick = { onEditar(contenido) }) { Text("Editar") }
                                TextButton(onClick = { porEliminar = contenido.id }) { Text("Eliminar") }
                            }
                        }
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

    porEliminar?.let { id ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar contenido") },
            text = { Text("Dejará de aparecer en Aprende. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    porEliminar = null
                    onEliminar(id)
                }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { porEliminar = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun CampoContenido(
    etiqueta: String,
    valor: String,
    error: String?,
    habilitado: Boolean,
    lineas: Int,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onChange,
        label = { Text(etiqueta) },
        singleLine = lineas == 1,
        minLines = lineas,
        enabled = habilitado,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        modifier = Modifier.fillMaxWidth()
    )
}

@Preview(showBackground = true)
@Composable
fun ContenidosAdminPreview() {
    TioTecPreventivoTheme {
        ContenidosAdminScreen(uiState = ContenidosAdminUiState(cargando = false))
    }
}
