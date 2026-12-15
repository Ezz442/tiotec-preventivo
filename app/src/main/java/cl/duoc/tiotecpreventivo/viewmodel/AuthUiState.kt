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
