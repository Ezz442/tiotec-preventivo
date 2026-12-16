package cl.duoc.tiotecpreventivo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.tiotecpreventivo.data.remote.ErrorRemoto
import cl.duoc.tiotecpreventivo.domain.Sesion
import cl.duoc.tiotecpreventivo.domain.ValidadorFormularios
import cl.duoc.tiotecpreventivo.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// #estado y logica de "Mi cuenta"
/**
 * TT-37: editar nombre y correo de la cuenta con la que se inició sesión y cambiar la contraseña.
 * Al guardar, el repositorio actualiza la sesión guardada, así Perfil muestra el nombre nuevo.
 */
class CuentaViewModel(
    private val repository: AuthRepository,
    sesion: Sesion
) : ViewModel() {

    private val usuarioId = sesion.usuarioId
    private var nombreGuardado = sesion.nombre
    private var correoGuardado = sesion.correo

    private val _uiState = MutableStateFlow(CuentaUiState(nombre = sesion.nombre, correo = sesion.correo))
    val uiState = _uiState.asStateFlow()

    fun onNombreChange(nombre: String) {
        if (_uiState.value.guardandoDatos) return
        _uiState.update { it.copy(nombre = nombre, errorNombre = null, errorDatos = null) }
    }

    fun onCorreoChange(correo: String) {
        if (_uiState.value.guardandoDatos) return
        _uiState.update { it.copy(correo = correo, errorCorreo = null, errorDatos = null) }
    }

    fun onActualChange(actual: String) {
        if (_uiState.value.cambiandoContrasena) return
        _uiState.update { it.copy(actual = actual, errorActual = null, errorContrasena = null) }
    }

    fun onNuevaChange(nueva: String) {
        if (_uiState.value.cambiandoContrasena) return
        _uiState.update { it.copy(nueva = nueva, errorNueva = null, errorContrasena = null) }
    }

    fun onRepetirChange(repetir: String) {
        if (_uiState.value.cambiandoContrasena) return
        _uiState.update { it.copy(repetir = repetir, errorRepetir = null, errorContrasena = null) }
    }

    // #guardar nombre y correo
    fun guardarDatos() {
        val estado = _uiState.value
        if (estado.guardandoDatos) return

        val validacion = ValidadorFormularios.validarEdicionCuenta(estado.nombre, estado.correo)
        _uiState.update {
            it.copy(errorNombre = validacion.errorNombre, errorCorreo = validacion.errorCorreo, errorDatos = null)
        }
        if (!validacion.valida) return

        if (validacion.nombreLimpio == nombreGuardado && validacion.correoLimpio == correoGuardado) {
            _uiState.update { it.copy(mensaje = "No hay cambios que guardar.") }
            return
        }

        _uiState.update { it.copy(guardandoDatos = true) }
        viewModelScope.launch {
            try {
                val nueva = repository.actualizarCuenta(usuarioId, validacion.nombreLimpio, validacion.correoLimpio)
                nombreGuardado = nueva.nombre
                correoGuardado = nueva.correo
                _uiState.update { it.copy(nombre = nueva.nombre, correo = nueva.correo, mensaje = "Datos actualizados.") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: ErrorRemoto) {
                _uiState.update { it.copy(errorDatos = e.message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorDatos = "No pudimos guardar los datos. Inténtalo nuevamente.") }
            } finally {
                _uiState.update { it.copy(guardandoDatos = false) }
            }
        }
    }

    // #cambiar la contrasena
    fun cambiarContrasena() {
        val estado = _uiState.value
        if (estado.cambiandoContrasena) return

        val validacion = ValidadorFormularios.validarCambioContrasena(estado.actual, estado.nueva, estado.repetir)
        _uiState.update {
            it.copy(
                errorActual = validacion.errorActual,
                errorNueva = validacion.errorNueva,
                errorRepetir = validacion.errorRepetir,
                errorContrasena = null
            )
        }
        if (!validacion.valida) return

        _uiState.update { it.copy(cambiandoContrasena = true) }
        viewModelScope.launch {
            try {
                repository.cambiarContrasena(usuarioId, estado.actual, estado.nueva)
                _uiState.update {
                    it.copy(actual = "", nueva = "", repetir = "", mensaje = "Contraseña actualizada.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: ErrorRemoto) {
                _uiState.update { it.copy(errorContrasena = e.message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorContrasena = "No pudimos cambiar la contraseña. Inténtalo nuevamente.") }
            } finally {
                _uiState.update { it.copy(cambiandoContrasena = false) }
            }
        }
    }

    fun consumirMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
