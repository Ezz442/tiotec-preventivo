package cl.duoc.tiotecpreventivo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.tiotecpreventivo.data.catalogo.Categoria
import cl.duoc.tiotecpreventivo.data.catalogo.Contenido
import cl.duoc.tiotecpreventivo.repository.CatalogoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// #estado y logica de Aprende
class AprendeViewModel(
    private val repository: CatalogoRepository,
    /** TT-39: contenidos del administrador; null cuando solo se usa el catálogo fijo. */
    propios: Flow<List<Contenido>>? = null
) : ViewModel() {

    private var contenidosPropios: List<Contenido> = emptyList()

    private val _uiState = MutableStateFlow(AprendeUiState())
    val uiState = _uiState.asStateFlow()

    init {
        cargarContenidos()
        if (propios != null) {
            viewModelScope.launch {
                // Si fallara la lectura, Aprende sigue mostrando el catálogo fijo.
                propios.catch { }.collect {
                    contenidosPropios = it
                    cargarContenidos()
                }
            }
        }
    }

    private fun cargarContenidos() {
        val categoria = _uiState.value.categoriaSeleccionada
        _uiState.update { it.copy(cargando = true, error = null) }

        try {
            val categorias = repository.categorias()
            val contenidos = repository.contenidos(categoria) +
                contenidosPropios.filter { categoria == null || it.categoria == categoria }

            _uiState.update {
                it.copy(
                    categorias = categorias, contenidos = contenidos, cargando = false
                )
            }
        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    cargando = false, error = "No pudimos cargar los contenidos."
                )
            }
        }
    }

    // #filtra contenidos por categoria
    fun seleccionarCategoria(categoria: Categoria?) {
        if (_uiState.value.categoriaSeleccionada == categoria) return

        _uiState.update {
            it.copy(
                categoriaSeleccionada = categoria, contenidos = emptyList()
            )
        }
        cargarContenidos()
    }

    fun reintentar() {
        cargarContenidos()
    }
}