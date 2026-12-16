package cl.duoc.tiotecpreventivo.domain

// #cuenta de usuario que ve el administrador (TT-38)
/** Una cuenta de la lista de gestión de usuarios. No lleva contraseña ni permisos: el rol ya los define. */
data class CuentaUsuario(
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: RolUsuario,
    val activo: Boolean
)
