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

// #estado y logica de la recuperacion de contrasena
/**
 * TT-37: dos pasos. Primero se pide el código con el correo; luego se escribe el código y la
 * contraseña nueva. Las reglas están en [ValidadorFormularios]; el servicio decide si el código sirve.
 */
class RecuperacionViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecuperacionUiState())
    val uiState = _uiState.asStateFlow()

    fun onCorreoChange(correo: String) {
        if (_uiState.value.enviando) return
        _uiState.update { it.copy(correo = correo, errorCorreo = null, errorGeneral = null) }
    }

    /** Solo acepta dígitos y hasta 6, que es el largo del código. */
    fun onCodigoChange(codigo: String) {
        if (_uiState.value.enviando) return
        val limpio = codigo.filter { it.isDigit() }.take(ValidadorFormularios.LARGO_CODIGO)
        _uiState.update { it.copy(codigo = limpio, errorCodigo = null, errorGeneral = null) }
    }

    fun onNuevaChange(nueva: String) {
        if (_uiState.value.enviando) return
        _uiState.update { it.copy(nueva = nueva, errorNueva = null, errorGeneral = null) }
    }

    fun onRepetirChange(repetir: String) {
        if (_uiState.value.enviando) return
        _uiState.update { it.copy(repetir = repetir, errorRepetir = null, errorGeneral = null) }
    }

    // #pedir el codigo de recuperacion
    fun pedirCodigo() {
        val estado = _uiState.value
        if (estado.enviando) return

        val validacion = ValidadorFormularios.validarRecuperacion(estado.correo)
        _uiState.update { it.copy(errorCorreo = validacion.errorCorreo, errorGeneral = null) }
        if (!validacion.valida) return

        _uiState.update { it.copy(enviando = true) }
        viewModelScope.launch {
            try {
                val respuesta = repository.pedirRecuperacion(validacion.correoLimpio)
                _uiState.update {
                    it.copy(
                        paso = PasoRecuperacion.INGRESAR_CODIGO,
                        aviso = respuesta.mensaje,
                        codigoDemo = respuesta.codigoDemo
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: ErrorRemoto) {
                _uiState.update { it.copy(errorGeneral = e.message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorGeneral = "No pudimos pedir el código. Inténtalo nuevamente.") }
            } finally {
                _uiState.update { it.copy(enviando = false) }
            }
        }
    }

    // #confirmar el codigo y cambiar la contrasena
    fun confirmar() {
        val estado = _uiState.value
        if (estado.enviando) return

        val validacion = ValidadorFormularios.validarConfirmacion(
            estado.correo, estado.codigo, estado.nueva, estado.repetir
        )
        _uiState.update {
            it.copy(
                errorCodigo = validacion.errorCodigo,
                errorNueva = validacion.errorNueva,
                errorRepetir = validacion.errorRepetir,
                errorGeneral = null
            )
        }
        if (!validacion.valida) return

        _uiState.update { it.copy(enviando = true) }
        viewModelScope.launch {
            try {
                repository.confirmarRecuperacion(validacion.correoLimpio, validacion.codigoLimpio, estado.nueva)
                // No se deja la clave escrita en memoria una vez usada.
                _uiState.update {
                    it.copy(paso = PasoRecuperacion.LISTO, codigo = "", nueva = "", repetir = "", codigoDemo = null)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: ErrorRemoto) {
                _uiState.update { it.copy(errorGeneral = e.message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorGeneral = "No pudimos cambiar la contraseña. Inténtalo nuevamente.") }
            } finally {
                _uiState.update { it.copy(enviando = false) }
            }
        }
    }

    /** Vuelve al primer paso (por ejemplo para pedir otro código o corregir el correo). */
    fun volverAPedirCodigo() {
        _uiState.update {
            it.copy(
                paso = PasoRecuperacion.PEDIR_CODIGO,
                codigo = "", nueva = "", repetir = "",
                errorCodigo = null, errorNueva = null, errorRepetir = null, errorGeneral = null,
                aviso = null, codigoDemo = null
            )
        }
    }

    /** Deja el formulario como nuevo, para cuando se sale de la pantalla. */
    fun reiniciar() {
        _uiState.value = RecuperacionUiState()
    }
}
