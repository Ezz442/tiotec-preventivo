package cl.duoc.tiotecpreventivo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cl.duoc.tiotecpreventivo.data.catalogo.Categoria
import cl.duoc.tiotecpreventivo.data.catalogo.Contenido
import cl.duoc.tiotecpreventivo.domain.ValidadorFormularios
import cl.duoc.tiotecpreventivo.repository.ContenidoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ContenidosAdminUiState(
    val cargando: Boolean = true,
    val errorCarga: String? = null,
    val contenidos: List<Contenido> = emptyList(),
    /** Id del contenido que se está editando; null si el formulario es para uno nuevo. */
    val editandoId: String? = null,
    val categoria: Categoria? = null,
    val titulo: String = "",
    val resumen: String = "",
    val cuerpo: String = "",
    val errorCategoria: String? = null,
    val errorTitulo: String? = null,
    val errorResumen: String? = null,
    val errorCuerpo: String? = null,
    val guardando: Boolean = false,
    val errorOperacion: String? = null,
    val mensaje: String? = null
)

// #gestion de contenidos del administrador (TT-39)
class ContenidosAdminViewModel(private val repository: ContenidoRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ContenidosAdminUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observar()
                .catch {
                    _uiState.update { it.copy(cargando = false, errorCarga = "No pudimos cargar los contenidos.") }
                }
                .collect { lista ->
                    _uiState.update { it.copy(cargando = false, errorCarga = null, contenidos = lista) }
                }
        }
    }

    fun cambiarCategoria(categoria: Categoria) =
        _uiState.update { it.copy(categoria = categoria, errorCategoria = null) }

    fun cambiarTitulo(titulo: String) = _uiState.update { it.copy(titulo = titulo, errorTitulo = null) }

    fun cambiarResumen(resumen: String) = _uiState.update { it.copy(resumen = resumen, errorResumen = null) }

    fun cambiarCuerpo(cuerpo: String) = _uiState.update { it.copy(cuerpo = cuerpo, errorCuerpo = null) }

    fun editar(contenido: Contenido) = _uiState.update {
        it.copy(
            editandoId = contenido.id,
            categoria = contenido.categoria,
            titulo = contenido.titulo,
            resumen = contenido.resumen,
            cuerpo = contenido.cuerpo,
            errorCategoria = null, errorTitulo = null, errorResumen = null, errorCuerpo = null,
            errorOperacion = null
        )
    }

    fun cancelarEdicion() = _uiState.update { it.limpiarFormulario() }

    fun guardar() {
        val estado = _uiState.value
        if (estado.guardando) return
        val validacion = ValidadorFormularios.validarContenido(
            estado.categoria, estado.titulo, estado.resumen, estado.cuerpo
        )
        val categoria = estado.categoria
        if (!validacion.valida || categoria == null) {
            _uiState.update {
                it.copy(
                    errorCategoria = validacion.errorCategoria,
                    errorTitulo = validacion.errorTitulo,
                    errorResumen = validacion.errorResumen,
                    errorCuerpo = validacion.errorCuerpo
                )
            }
            return
        }
        _uiState.update { it.copy(guardando = true, errorOperacion = null) }
        viewModelScope.launch {
            try {
                val guardado = repository.guardar(
                    estado.editandoId, categoria,
                    validacion.tituloLimpio, validacion.resumenLimpio, validacion.cuerpoLimpio
                )
                _uiState.update {
                    if (guardado) it.limpiarFormulario().copy(guardando = false, mensaje = "Contenido guardado.")
                    else it.limpiarFormulario().copy(guardando = false, errorOperacion = "El contenido ya no existe.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(guardando = false, errorOperacion = "No pudimos guardar el contenido.") }
            }
        }
    }

    fun eliminar(id: String) {
        viewModelScope.launch {
            try {
                val eliminado = repository.eliminar(id)
                _uiState.update {
                    val base = if (it.editandoId == id) it.limpiarFormulario() else it
                    if (eliminado) base.copy(mensaje = "Contenido eliminado.", errorOperacion = null)
                    else base.copy(errorOperacion = "El contenido ya no existe.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(errorOperacion = "No pudimos eliminar el contenido.") }
            }
        }
    }

    fun consumirMensaje() = _uiState.update { it.copy(mensaje = null) }

    private fun ContenidosAdminUiState.limpiarFormulario() = copy(
        editandoId = null, categoria = null, titulo = "", resumen = "", cuerpo = "",
        errorCategoria = null, errorTitulo = null, errorResumen = null, errorCuerpo = null,
        errorOperacion = null
    )
}

class ContenidosAdminViewModelFactory(
    private val repository: ContenidoRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ContenidosAdminViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST") return ContenidosAdminViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel desconocido")
    }
}
