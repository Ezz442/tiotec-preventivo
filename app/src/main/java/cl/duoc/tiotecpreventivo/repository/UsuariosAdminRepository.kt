package cl.duoc.tiotecpreventivo.repository

import cl.duoc.tiotecpreventivo.data.remote.ErrorRemoto
import cl.duoc.tiotecpreventivo.data.remote.UsuariosApi
import cl.duoc.tiotecpreventivo.data.remote.aCuenta
import cl.duoc.tiotecpreventivo.data.remote.llamarServicio
import cl.duoc.tiotecpreventivo.data.remote.model.UsuarioAdminPeticion
import cl.duoc.tiotecpreventivo.domain.CuentaUsuario
import cl.duoc.tiotecpreventivo.domain.RolUsuario

// #repositorio de gestion de usuarios (solo administrador)
/**
 * TT-38: listar, cambiar rol, activar o desactivar y eliminar usuarios. Cada llamada lleva el id de
 * quien la hace ([actorId]); el servicio decide si ese usuario tiene permiso y responde 403 si no.
 * Las reglas "debe quedar un administrador" y "no puedes eliminar tu cuenta" también las aplica el servicio.
 */
class UsuariosAdminRepository(
    private val api: UsuariosApi
) {

    /** Cuentas con un rol que la app conoce (el resto no se muestra). */
    suspend fun listar(actorId: Long): List<CuentaUsuario> =
        llamarServicio { api.listarUsuarios(actorId) }.mapNotNull { it.aCuenta() }

    suspend fun cambiarRol(actorId: Long, cuenta: CuentaUsuario, rol: RolUsuario): CuentaUsuario =
        actualizar(actorId, cuenta, rol, cuenta.activo)

    suspend fun cambiarEstado(actorId: Long, cuenta: CuentaUsuario, activo: Boolean): CuentaUsuario =
        actualizar(actorId, cuenta, cuenta.rol, activo)

    suspend fun eliminar(actorId: Long, cuentaId: Long) {
        llamarServicio { api.eliminarUsuario(actorId, cuentaId) }
    }

    private suspend fun actualizar(
        actorId: Long,
        cuenta: CuentaUsuario,
        rol: RolUsuario,
        activo: Boolean
    ): CuentaUsuario {
        val peticion = UsuarioAdminPeticion(
            nombre = cuenta.nombre,
            correo = cuenta.correo,
            rol = rol.name,
            activo = activo
        )
        val usuario = llamarServicio { api.actualizarUsuario(actorId, cuenta.id, peticion) }
        return usuario.aCuenta()
            ?: throw ErrorRemoto("El servicio devolvió un rol que esta versión de la app no reconoce.")
    }
}
