package cl.duoc.tiotecpreventivo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cl.duoc.tiotecpreventivo.data.catalogo.Categoria
import cl.duoc.tiotecpreventivo.data.local.entity.EstadoSolicitud
import cl.duoc.tiotecpreventivo.data.remote.ErrorRemoto
import cl.duoc.tiotecpreventivo.domain.ValidadorFormularios
import cl.duoc.tiotecpreventivo.repository.SolicitudRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditarSolicitudUiState(
    val cargando: Boolean = true,
    /** Si no es null no se muestra el formulario (sin conexión, no existe o ya no está pendiente). */
    val errorCarga: String? = null,
    val alias: String = "",
    val categoria: Categoria? = null,
    val errorAlias: String? = null,
    val errorCategoria: String? = null,
    val guardando: Boolean = false,
    val errorGuardado: String? = null,
    /** El PUT resultó: se muestra el Snackbar y se vuelve al detalle. */
    val guardada: Boolean = false
)

// #editar una solicitud pendiente (TT-40)
class EditarSolicitudViewModel(
    private val solicitudId: Long,
    private val repository: SolicitudRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditarSolicitudUiState())
    val uiState = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _uiState.update { it.copy(cargando = true, errorCarga = null) }
        viewModelScope.launch {
            try {
                val datos = repository.obtenerParaEditar(solicitudId)
                _uiState.update {
                    when {
                        datos == null -> it.copy(cargando = false, errorCarga = NO_EXISTE)
                        datos.estado != EstadoSolicitud.PENDIENTE ->
                            it.copy(cargando = false, errorCarga = NO_PENDIENTE)
                        else -> it.copy(cargando = false, alias = datos.alias, categoria = datos.categoria)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: ErrorRemoto) {
                _uiState.update { it.copy(cargando = false, errorCarga = e.message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, errorCarga = "No pudimos cargar la solicitud.") }
            }
        }
    }

    fun cambiarAlias(alias: String) =
        _uiState.update { it.copy(alias = alias, errorAlias = null, errorGuardado = null) }

    fun cambiarCategoria(categoria: Categoria) =
        _uiState.update { it.copy(categoria = categoria, errorCategoria = null, errorGuardado = null) }

    fun guardar() {
        val estado = _uiState.value
        if (estado.cargando || estado.errorCarga != null || estado.guardando || estado.guardada) return

        val validacion = ValidadorFormularios.validarEdicionSolicitud(estado.alias, estado.categoria)
        val categoria = estado.categoria
        if (!validacion.valida || categoria == null) {
            _uiState.update {
                it.copy(errorAlias = validacion.errorAlias, errorCategoria = validacion.errorCategoria)
            }
            return
        }

        _uiState.update { it.copy(guardando = true, errorGuardado = null) }
        viewModelScope.launch {
            try {
                val guardada = repository.actualizar(solicitudId, validacion.aliasLimpio, categoria)
                _uiState.update {
                    if (guardada) it.copy(guardando = false, guardada = true, alias = validacion.aliasLimpio)
                    else it.copy(guardando = false, errorGuardado = NO_EXISTE)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: ErrorRemoto) {
                _uiState.update { it.copy(guardando = false, errorGuardado = e.message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(guardando = false, errorGuardado = "No pudimos guardar los cambios.") }
            }
        }
    }

    companion object {
        const val NO_EXISTE = "La solicitud ya no existe."
        const val NO_PENDIENTE = "Solo se puede editar una solicitud en estado Pendiente."
    }
}

class EditarSolicitudViewModelFactory(
    private val solicitudId: Long,
    private val repository: SolicitudRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EditarSolicitudViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST") return EditarSolicitudViewModel(solicitudId, repository) as T
        }
        throw IllegalArgumentException("ViewModel desconocido")
    }
}
