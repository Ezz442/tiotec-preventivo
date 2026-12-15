package cl.duoc.tiotecpreventivo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.tiotecpreventivo.data.remote.ErrorRemoto
import cl.duoc.tiotecpreventivo.domain.ValidadorFormularios
import cl.duoc.tiotecpreventivo.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// #estado y logica del registro
/** TT-36: valida cada campo, crea la cuenta (rol USUARIO) en usuarios-service y deja la sesión abierta. */
class RegistroViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState = _uiState.asStateFlow()

    fun onNombreChange(nombre: String) {
        if (_uiState.value.enviando) return
        _uiState.update { it.copy(nombre = nombre, errorNombre = null, errorGeneral = null) }
    }

    fun onCorreoChange(correo: String) {
        if (_uiState.value.enviando) return
        _uiState.update { it.copy(correo = correo, errorCorreo = null, errorGeneral = null) }
    }

    fun onContrasenaChange(contrasena: String) {
        if (_uiState.value.enviando) return
        _uiState.update { it.copy(contrasena = contrasena, errorContrasena = null, errorGeneral = null) }
    }

    fun onRepetirChange(repetir: String) {
        if (_uiState.value.enviando) return
        _uiState.update { it.copy(repetir = repetir, errorRepetir = null, errorGeneral = null) }
    }

    // #validar y enviar el registro
    fun registrar() {
        val estado = _uiState.value
        if (estado.enviando) return

        val validacion = ValidadorFormularios.validarRegistro(
            estado.nombre, estado.correo, estado.contrasena, estado.repetir
        )
        _uiState.update {
            it.copy(
                errorNombre = validacion.errorNombre,
                errorCorreo = validacion.errorCorreo,
                errorContrasena = validacion.errorContrasena,
                errorRepetir = validacion.errorRepetir,
                errorGeneral = null
            )
        }
        if (!validacion.valida) return

        _uiState.update { it.copy(enviando = true) }
        viewModelScope.launch {
            try {
                repository.registrar(validacion.nombreLimpio, validacion.correoLimpio, estado.contrasena)
                // Con la sesión abierta el formulario sale de pantalla: no deja la clave escrita.
                _uiState.value = RegistroUiState()
            } catch (e: CancellationException) {
                throw e
            } catch (e: ErrorRemoto) {
                // Por ejemplo "Ya existe una cuenta con ese correo." (409) o sin conexión.
                _uiState.update { it.copy(errorGeneral = e.message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorGeneral = "No pudimos crear la cuenta. Inténtalo nuevamente.") }
            } finally {
                _uiState.update { it.copy(enviando = false) }
            }
        }
    }
}
