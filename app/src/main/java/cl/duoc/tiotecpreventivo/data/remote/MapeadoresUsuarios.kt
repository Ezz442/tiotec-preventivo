package cl.duoc.tiotecpreventivo.data.remote

import cl.duoc.tiotecpreventivo.data.remote.model.UsuarioDto
import cl.duoc.tiotecpreventivo.domain.CuentaUsuario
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

// #convierte un usuario del servicio a la cuenta que lista el administrador (TT-38)
/** null si el rol no existe en la app: esa cuenta no se muestra en la lista. */
fun UsuarioDto.aCuenta(): CuentaUsuario? {
    val rolLocal = RolUsuario.entries.firstOrNull { it.name == rol } ?: return null
    return CuentaUsuario(id = id, nombre = nombre, correo = correo, rol = rolLocal, activo = activo)
}
