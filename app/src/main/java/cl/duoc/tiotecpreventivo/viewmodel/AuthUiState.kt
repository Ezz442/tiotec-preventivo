package cl.duoc.tiotecpreventivo.viewmodel

/** Estado del formulario de inicio de sesión (TT-36). */
data class LoginUiState(
    val correo: String = "",
    val contrasena: String = "",
    val errorCorreo: String? = null,
    val errorContrasena: String? = null,
    val enviando: Boolean = false,
    /** Error que no es de un campo: credenciales incorrectas, cuenta desactivada o sin conexión. */
    val errorGeneral: String? = null
)

/** Estado del formulario de registro (TT-36). */
data class RegistroUiState(
    val nombre: String = "",
    val correo: String = "",
    val contrasena: String = "",
    val repetir: String = "",
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorContrasena: String? = null,
    val errorRepetir: String? = null,
    val enviando: Boolean = false,
    val errorGeneral: String? = null
)

/** Pasos de la recuperación de contraseña (TT-37). */
enum class PasoRecuperacion { PEDIR_CODIGO, INGRESAR_CODIGO, LISTO }

/** Estado de la pantalla de recuperación de contraseña (TT-37). */
data class RecuperacionUiState(
    val paso: PasoRecuperacion = PasoRecuperacion.PEDIR_CODIGO,
    val correo: String = "",
    val codigo: String = "",
    val nueva: String = "",
    val repetir: String = "",
    val errorCorreo: String? = null,
    val errorCodigo: String? = null,
    val errorNueva: String? = null,
    val errorRepetir: String? = null,
    val errorGeneral: String? = null,
    val enviando: Boolean = false,
    /** Texto del servicio tras pedir el código ("Si la cuenta existe, ..."). */
    val aviso: String? = null,
    /** Código de demostración: la app no envía correos, así que el servicio lo devuelve aquí. */
    val codigoDemo: String? = null
)

/** Estado de la pantalla "Mi cuenta": editar nombre y correo, y cambiar la contraseña (TT-37). */
data class CuentaUiState(
    val nombre: String = "",
    val correo: String = "",
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorDatos: String? = null,
    val guardandoDatos: Boolean = false,
    val actual: String = "",
    val nueva: String = "",
    val repetir: String = "",
    val errorActual: String? = null,
    val errorNueva: String? = null,
    val errorRepetir: String? = null,
    val errorContrasena: String? = null,
    val cambiandoContrasena: Boolean = false,
    /** Resultado que se muestra en un Snackbar ("Datos actualizados."). */
    val mensaje: String? = null
)
