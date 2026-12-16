package cl.duoc.tiotecpreventivo.data.remote

import cl.duoc.tiotecpreventivo.data.remote.model.UsuarioDto
import cl.duoc.tiotecpreventivo.domain.Permiso
import cl.duoc.tiotecpreventivo.domain.RolUsuario
import cl.duoc.tiotecpreventivo.domain.Sesion

// #convierte la respuesta del servicio de usuarios a la sesion de la app
/**
 * null si el rol no existe en la app: esa cuenta no puede entrar en vez de abrir con permisos inventados.
 * Los permisos que la app no conoce se ignoran.
 */
fun UsuarioDto.aSesion(): Sesion? {
    val rolLocal = RolUsuario.entries.firstOrNull { it.name == rol } ?: return null
    val permisosLocales = permisos.orEmpty()
        .mapNotNull { nombrePermiso -> Permiso.entries.firstOrNull { it.name == nombrePermiso } }
        .toSet()
    return Sesion(
        usuarioId = id,
        nombre = nombre,
        correo = correo,
        rol = rolLocal,
        permisos = permisosLocales
    )
}
