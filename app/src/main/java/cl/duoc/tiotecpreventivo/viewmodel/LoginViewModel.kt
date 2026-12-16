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

// #estado y logica del inicio de sesion
/**
 * TT-36: valida el formulario con [ValidadorFormularios], llama a usuarios-service y, si el servicio
 * acepta, el repositorio deja la sesión guardada: la pantalla cambia sola porque observa la sesión.
 */
class LoginViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    fun onCorreoChange(correo: String) {
        if (_uiState.value.enviando) return
        _uiState.update { it.copy(correo = correo, errorCorreo = null, errorGeneral = null) }
    }

    fun onContrasenaChange(contrasena: String) {
        if (_uiState.value.enviando) return
        _uiState.update { it.copy(contrasena = contrasena, errorContrasena = null, errorGeneral = null) }
    }

    // #validar y enviar el login
    fun iniciarSesion() {
        val estado = _uiState.value
        if (estado.enviando) return

        val validacion = ValidadorFormularios.validarLogin(estado.correo, estado.contrasena)
        _uiState.update {
            it.copy(
                errorCorreo = validacion.errorCorreo,
                errorContrasena = validacion.errorContrasena,
                errorGeneral = null
            )
        }
        if (!validacion.valida) return

        _uiState.update { it.copy(enviando = true) }
        viewModelScope.launch {
            try {
                repository.iniciarSesion(validacion.correoLimpio, estado.contrasena)
                // Con la sesión abierta el formulario sale de pantalla: no deja la clave escrita.
                _uiState.value = LoginUiState()
            } catch (e: CancellationException) {
                throw e
            } catch (e: ErrorRemoto) {
                _uiState.update { it.copy(errorGeneral = e.message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorGeneral = "No pudimos iniciar sesión. Inténtalo nuevamente.") }
            } finally {
                _uiState.update { it.copy(enviando = false) }
            }
        }
    }
}
