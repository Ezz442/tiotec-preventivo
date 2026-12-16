package cl.duoc.tiotecpreventivo.data.remote.model

/**
 * Cuerpos JSON de usuarios-service (TT-35). Los nombres de los campos son los del JSON.
 * `rol` y `permisos` viajan como texto y se convierten a enums al crear la sesión,
 * para que un valor desconocido no rompa la lectura.
 */
data class UsuarioDto(
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: String,
    val permisos: List<String>?,
    val activo: Boolean,
    val creadoEn: Long
)

/** Cuerpo de POST /api/usuarios/registro. */
data class RegistroPeticion(
    val nombre: String,
    val correo: String,
    val contrasena: String
)

/** Cuerpo de POST /api/usuarios/login. */
data class LoginPeticion(
    val correo: String,
    val contrasena: String
)
