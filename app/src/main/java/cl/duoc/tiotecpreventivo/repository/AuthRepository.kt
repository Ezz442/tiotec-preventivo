package cl.duoc.tiotecpreventivo.repository

import cl.duoc.tiotecpreventivo.data.remote.ErrorRemoto
import cl.duoc.tiotecpreventivo.data.remote.UsuariosApi
import cl.duoc.tiotecpreventivo.data.remote.aSesion
import cl.duoc.tiotecpreventivo.data.remote.llamarServicio
import cl.duoc.tiotecpreventivo.data.remote.model.CambioContrasenaPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.ConfirmarRecuperacionPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.LoginPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.PerfilCuentaPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.RecuperacionPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.RecuperacionRespuesta
import cl.duoc.tiotecpreventivo.data.remote.model.RegistroPeticion
import cl.duoc.tiotecpreventivo.domain.Sesion

// #repositorio de login y registro (usuarios-service)
/**
 * TT-36: habla con usuarios-service y guarda la sesión resultante. Los errores del servicio
 * (credenciales incorrectas, correo repetido, sin conexión) salen como [ErrorRemoto] con un
 * mensaje listo para mostrar; los ViewModels no conocen Retrofit.
 */
class AuthRepository(
    private val api: UsuariosApi,
    private val almacen: AlmacenSesion
) {

    /** Sesión actual (null si no hay). */
    val sesion = almacen.sesion

    suspend fun iniciarSesion(correo: String, contrasena: String): Sesion {
        val usuario = llamarServicio { api.iniciarSesion(LoginPeticion(correo, contrasena)) }
        return abrirSesion(usuario.aSesion())
    }

    /** Crea la cuenta (siempre con rol USUARIO) y deja la sesión abierta. */
    suspend fun registrar(nombre: String, correo: String, contrasena: String): Sesion {
        val usuario = llamarServicio { api.registrar(RegistroPeticion(nombre, correo, contrasena)) }
        return abrirSesion(usuario.aSesion())
    }

    // #pedir codigo de recuperacion (TT-37)
    /** Pide el código de recuperación. El servicio responde igual exista o no la cuenta. */
    suspend fun pedirRecuperacion(correo: String): RecuperacionRespuesta =
        llamarServicio { api.pedirRecuperacion(RecuperacionPeticion(correo)) }

    // #confirmar la recuperacion con el codigo (TT-37)
    /** Cambia la contraseña con el código recibido. No abre sesión: la persona entra con la clave nueva. */
    suspend fun confirmarRecuperacion(correo: String, codigo: String, nueva: String) {
        llamarServicio { api.confirmarRecuperacion(ConfirmarRecuperacionPeticion(correo, codigo, nueva)) }
    }

    // #editar nombre y correo de la cuenta (TT-37)
    /** Guarda nombre y correo en el servicio y actualiza la sesión guardada con la respuesta. */
    suspend fun actualizarCuenta(usuarioId: Long, nombre: String, correo: String): Sesion {
        val usuario = llamarServicio {
            api.actualizarPerfil(usuarioId, usuarioId, PerfilCuentaPeticion(nombre, correo))
        }
        return abrirSesion(usuario.aSesion())
    }

    // #cambiar la contrasena (TT-37)
    suspend fun cambiarContrasena(usuarioId: Long, actual: String, nueva: String) {
        llamarServicio { api.cambiarContrasena(usuarioId, usuarioId, CambioContrasenaPeticion(actual, nueva)) }
    }

    suspend fun cerrarSesion() {
        almacen.cerrar()
    }

    private suspend fun abrirSesion(sesion: Sesion?): Sesion {
        if (sesion == null) {
            throw ErrorRemoto("La cuenta tiene un rol que esta versión de la app no reconoce.")
        }
        almacen.guardar(sesion)
        return sesion
    }
}
