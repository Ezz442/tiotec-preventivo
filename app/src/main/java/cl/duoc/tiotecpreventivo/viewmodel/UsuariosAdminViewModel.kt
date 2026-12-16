package cl.duoc.tiotecpreventivo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cl.duoc.tiotecpreventivo.data.remote.ErrorRemoto
import cl.duoc.tiotecpreventivo.domain.CuentaUsuario
import cl.duoc.tiotecpreventivo.domain.RolUsuario
import cl.duoc.tiotecpreventivo.repository.UsuariosAdminRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// #estado y logica de la gestion de usuarios
/**
 * TT-38: lista las cuentas y deja al administrador cambiar el rol, activar o desactivar y eliminar.
 * Los errores del servicio (por ejemplo "debe quedar al menos un administrador") se muestran tal cual.
 */
class UsuariosAdminViewModel(
    private val repository: UsuariosAdminRepository,
    private val actorId: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow(UsuariosAdminUiState())
    val uiState = _uiState.asStateFlow()

    init {
        cargar()
    }

    // #cargar la lista de usuarios
    fun cargar() {
        _uiState.update { it.copy(cargando = true, errorCarga = null) }
        viewModelScope.launch {
            try {
                val cuentas = repository.listar(actorId)
                _uiState.update { it.copy(cuentas = cuentas, cargando = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: ErrorRemoto) {
                _uiState.update { it.copy(cargando = false, errorCarga = e.message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, errorCarga = "No pudimos cargar los usuarios.") }
            }
        }
    }

    fun filtrarPorRol(rol: RolUsuario?) {
        _uiState.update { it.copy(filtroRol = rol) }
    }

    // #cambiar el rol de una cuenta
    fun cambiarRol(cuenta: CuentaUsuario, rol: RolUsuario) {
        if (rol == cuenta.rol) return
        ejecutar(cuenta.id) {
            val nueva = repository.cambiarRol(actorId, cuenta, rol)
            reemplazar(nueva, "${nueva.nombre} ahora es ${nueva.rol.etiqueta}.")
        }
    }

    // #activar o desactivar una cuenta
    fun alternarActivo(cuenta: CuentaUsuario) {
        ejecutar(cuenta.id) {
            val nueva = repository.cambiarEstado(actorId, cuenta, !cuenta.activo)
            reemplazar(nueva, if (nueva.activo) "Cuenta de ${nueva.nombre} activada." else "Cuenta de ${nueva.nombre} desactivada.")
        }
    }

    // #pedir confirmacion para eliminar
    fun pedirEliminar(cuenta: CuentaUsuario) {
        if (cuenta.id == actorId) {
            _uiState.update { it.copy(errorOperacion = "No puedes eliminar tu propia cuenta.") }
            return
        }
        _uiState.update { it.copy(cuentaPorEliminar = cuenta, errorOperacion = null) }
    }

    fun cancelarEliminar() {
        _uiState.update { it.copy(cuentaPorEliminar = null) }
    }

    // #eliminar la cuenta confirmada
    fun confirmarEliminar() {
        val cuenta = _uiState.value.cuentaPorEliminar ?: return
        _uiState.update { it.copy(cuentaPorEliminar = null) }
        ejecutar(cuenta.id) {
            repository.eliminar(actorId, cuenta.id)
            _uiState.update {
                it.copy(
                    cuentas = it.cuentas.filterNot { c -> c.id == cuenta.id },
                    mensaje = "Cuenta de ${cuenta.nombre} eliminada."
                )
            }
        }
    }

    fun consumirMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }

    fun limpiarError() {
        _uiState.update { it.copy(errorOperacion = null) }
    }

    private fun reemplazar(nueva: CuentaUsuario, mensaje: String) {
        _uiState.update { estado ->
            estado.copy(
                cuentas = estado.cuentas.map { if (it.id == nueva.id) nueva else it },
                mensaje = mensaje
            )
        }
    }

    /** Una operación a la vez: marca la cuenta, corre la acción y traduce los errores a un mensaje. */
    private fun ejecutar(cuentaId: Long, accion: suspend () -> Unit) {
        if (_uiState.value.operandoId != null) return
        _uiState.update { it.copy(operandoId = cuentaId, errorOperacion = null) }
        viewModelScope.launch {
            try {
                accion()
            } catch (e: CancellationException) {
                throw e
            } catch (e: ErrorRemoto) {
                _uiState.update { it.copy(errorOperacion = e.message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorOperacion = "No pudimos completar la operación. Inténtalo nuevamente.") }
            } finally {
                _uiState.update { it.copy(operandoId = null) }
            }
        }
    }
}

class UsuariosAdminViewModelFactory(
    private val repository: UsuariosAdminRepository,
    private val actorId: Long
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UsuariosAdminViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UsuariosAdminViewModel(repository, actorId) as T
        }

        throw IllegalArgumentException("ViewModel no compatible")
    }
}
