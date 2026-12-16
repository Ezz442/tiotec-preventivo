package cl.duoc.tiotecpreventivo.repository

import cl.duoc.tiotecpreventivo.data.remote.ErrorRemoto
import cl.duoc.tiotecpreventivo.data.remote.UsuariosApi
import cl.duoc.tiotecpreventivo.data.remote.model.CambioContrasenaPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.ConfirmarRecuperacionPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.LoginPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.PerfilCuentaPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.RecuperacionPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.RecuperacionRespuesta
import cl.duoc.tiotecpreventivo.data.remote.model.RegistroPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.UsuarioAdminPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.UsuarioDto
import cl.duoc.tiotecpreventivo.domain.Sesion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import retrofit2.HttpException
import retrofit2.Response
import okhttp3.ResponseBody.Companion.toResponseBody

/** Sesión en memoria para las pruebas (en la app se guarda con DataStore). */
class AlmacenSesionFalso(inicial: Sesion? = null) : AlmacenSesion {
    val actual = MutableStateFlow(inicial)
    override val sesion: Flow<Sesion?> = actual

    override suspend fun guardar(sesion: Sesion) {
        actual.value = sesion
    }

    override suspend fun cerrar() {
        actual.value = null
    }
}

/** usuarios-service falso: responde lo que se le configure y guarda lo último que recibió. */
class UsuariosApiFalsa : UsuariosApi {
    var respuesta: () -> UsuarioDto = { usuarioDto() }
    var ultimoLogin: LoginPeticion? = null
    var ultimoRegistro: RegistroPeticion? = null
    var llamadas = 0

    // TT-37: recuperación, edición de cuenta y cambio de contraseña
    var respuestaRecuperacion: () -> RecuperacionRespuesta =
        { RecuperacionRespuesta("Si la cuenta existe, te enviamos un código.", "123456") }
    var ultimaRecuperacion: RecuperacionPeticion? = null
    var ultimaConfirmacion: ConfirmarRecuperacionPeticion? = null
    var falloConfirmacion: Throwable? = null
    var respuestaPerfil: (PerfilCuentaPeticion) -> UsuarioDto = { usuarioDto(nombre = it.nombre, correo = it.correo) }
    var ultimoPerfil: PerfilCuentaPeticion? = null
    var actorDelPerfil: Long? = null
    var falloPerfil: Throwable? = null
    var ultimoCambioContrasena: CambioContrasenaPeticion? = null
    var falloCambioContrasena: Throwable? = null

    // TT-38: gestión de usuarios
    var usuarios: MutableList<UsuarioDto> = mutableListOf()
    var falloListado: Throwable? = null
    var ultimaEdicionAdmin: UsuarioAdminPeticion? = null
    var actorDeLaEdicion: Long? = null
    var falloEdicionAdmin: Throwable? = null
    val eliminados = mutableListOf<Long>()
    var falloEliminar: Throwable? = null

    override suspend fun registrar(peticion: RegistroPeticion): UsuarioDto {
        llamadas++
        ultimoRegistro = peticion
        return respuesta()
    }

    override suspend fun iniciarSesion(peticion: LoginPeticion): UsuarioDto {
        llamadas++
        ultimoLogin = peticion
        return respuesta()
    }

    override suspend fun pedirRecuperacion(peticion: RecuperacionPeticion): RecuperacionRespuesta {
        llamadas++
        ultimaRecuperacion = peticion
        return respuestaRecuperacion()
    }

    override suspend fun confirmarRecuperacion(peticion: ConfirmarRecuperacionPeticion) {
        llamadas++
        ultimaConfirmacion = peticion
        falloConfirmacion?.let { throw it }
    }

    override suspend fun actualizarPerfil(actor: Long, id: Long, peticion: PerfilCuentaPeticion): UsuarioDto {
        llamadas++
        actorDelPerfil = actor
        ultimoPerfil = peticion
        falloPerfil?.let { throw it }
        return respuestaPerfil(peticion)
    }

    override suspend fun cambiarContrasena(actor: Long, id: Long, peticion: CambioContrasenaPeticion) {
        llamadas++
        ultimoCambioContrasena = peticion
        falloCambioContrasena?.let { throw it }
    }

    override suspend fun listarUsuarios(actor: Long): List<UsuarioDto> {
        llamadas++
        falloListado?.let { throw it }
        return usuarios.toList()
    }

    override suspend fun actualizarUsuario(actor: Long, id: Long, peticion: UsuarioAdminPeticion): UsuarioDto {
        llamadas++
        actorDeLaEdicion = actor
        ultimaEdicionAdmin = peticion
        falloEdicionAdmin?.let { throw it }
        return usuarioDto(
            id = id, nombre = peticion.nombre, correo = peticion.correo,
            rol = peticion.rol, activo = peticion.activo ?: true
        )
    }

    override suspend fun eliminarUsuario(actor: Long, id: Long) {
        llamadas++
        falloEliminar?.let { throw it }
        eliminados += id
    }
}

fun usuarioDto(
    id: Long = 7,
    nombre: String = "Ana Perez",
    correo: String = "ana@tiotec.cl",
    rol: String = "TECNICO",
    permisos: List<String>? = listOf("EVALUAR_DISPOSITIVOS", "CREAR_SOLICITUDES", "ATENDER_SOLICITUDES"),
    activo: Boolean = true
) = UsuarioDto(id, nombre, correo, rol, permisos, activo = activo, creadoEn = 1L)

/** Un error HTTP como el que devuelve el servicio, con el cuerpo `{"mensaje": ...}`. */
fun errorHttp(codigo: Int, mensaje: String): HttpException {
    val cuerpo = "{\"mensaje\":\"$mensaje\"}".toResponseBody(null)
    return HttpException(Response.error<Any>(codigo, cuerpo))
}

fun errorSinConexion() = ErrorRemoto("sin conexión", sinConexion = true)
