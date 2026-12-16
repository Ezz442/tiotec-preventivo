package cl.duoc.tiotecpreventivo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.tiotecpreventivo.domain.Sesion
import cl.duoc.tiotecpreventivo.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Estado de la sesión: mientras se lee DataStore [cargando] es true; después, [sesion] o null. */
data class SesionUiState(
    val cargando: Boolean = true,
    val sesion: Sesion? = null
)

// #estado de la sesion (decide si se muestra el login o la app)
/** TT-36: observa la sesión guardada; la pantalla principal muestra el login o la app según este estado. */
class SesionViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SesionUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.sesion.collect { sesion ->
                _uiState.value = SesionUiState(cargando = false, sesion = sesion)
            }
        }
    }

    // #cerrar sesion
    fun cerrarSesion() {
        viewModelScope.launch { repository.cerrarSesion() }
    }
}
