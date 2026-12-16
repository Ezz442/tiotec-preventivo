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

/** Cuerpo de POST /api/usuarios/recuperacion (TT-37). */
data class RecuperacionPeticion(
    val correo: String
)

/**
 * Respuesta de recuperación. Como el proyecto no envía correos, el servicio devuelve el código en
 * `codigoDemo` (solo si la cuenta existe). Si la cuenta no existe llega sin código y con el mismo mensaje.
 */
data class RecuperacionRespuesta(
    val mensaje: String?,
    val codigoDemo: String?
)

/** Cuerpo de POST /api/usuarios/recuperacion/confirmar (TT-37). */
data class ConfirmarRecuperacionPeticion(
    val correo: String,
    val codigo: String,
    val nueva: String
)

/** Cuerpo de PUT /api/usuarios/{id}/perfil: nombre y correo de la propia cuenta (TT-37). */
data class PerfilCuentaPeticion(
    val nombre: String,
    val correo: String
)

/** Cuerpo de PATCH /api/usuarios/{id}/contrasena (TT-37). */
data class CambioContrasenaPeticion(
    val actual: String,
    val nueva: String
)

/** Cuerpo de PUT /api/usuarios/{id} que usa el administrador (TT-38). `contrasena` se ignora al editar. */
data class UsuarioAdminPeticion(
    val nombre: String,
    val correo: String,
    val rol: String,
    val activo: Boolean?,
    val contrasena: String? = null
)
