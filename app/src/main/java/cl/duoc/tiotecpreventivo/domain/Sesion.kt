package cl.duoc.tiotecpreventivo.domain

// #roles y permisos de la app (mismos nombres que usuarios-service, ver docs/TT-34-roles.md)
/** Rol de la cuenta. Los nombres coinciden con el enum `Rol` del microservicio de usuarios. */
enum class RolUsuario(val etiqueta: String) {
    USUARIO("Usuario"),
    TECNICO("Técnico"),
    SUPERVISOR("Supervisor"),
    ADMINISTRADOR("Administrador")
}

/** Acciones que un rol puede hacer; la app las usa para mostrar u ocultar pantallas. */
enum class Permiso {
    EVALUAR_DISPOSITIVOS,
    CREAR_SOLICITUDES,
    ATENDER_SOLICITUDES,
    VER_TODAS_LAS_SOLICITUDES,
    REASIGNAR_SOLICITUDES,
    GESTIONAR_CONTENIDOS,
    GESTIONAR_USUARIOS
}

// #sesion del usuario que inicio sesion
/** Quién inició sesión. Se guarda en el teléfono (DataStore) hasta que cierre sesión. */
data class Sesion(
    val usuarioId: Long,
    val nombre: String,
    val correo: String,
    val rol: RolUsuario,
    val permisos: Set<Permiso>
) {
    fun tiene(permiso: Permiso): Boolean = permiso in permisos
}
