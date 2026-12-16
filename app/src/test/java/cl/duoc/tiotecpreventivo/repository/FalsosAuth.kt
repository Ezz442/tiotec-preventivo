package cl.duoc.tiotecpreventivo.repository

import cl.duoc.tiotecpreventivo.data.remote.ErrorRemoto
import cl.duoc.tiotecpreventivo.data.remote.UsuariosApi
import cl.duoc.tiotecpreventivo.data.remote.model.LoginPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.RegistroPeticion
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
}

fun usuarioDto(
    id: Long = 7,
    nombre: String = "Ana Perez",
    correo: String = "ana@tiotec.cl",
    rol: String = "TECNICO",
    permisos: List<String>? = listOf("EVALUAR_DISPOSITIVOS", "CREAR_SOLICITUDES", "ATENDER_SOLICITUDES")
) = UsuarioDto(id, nombre, correo, rol, permisos, activo = true, creadoEn = 1L)

/** Un error HTTP como el que devuelve el servicio, con el cuerpo `{"mensaje": ...}`. */
fun errorHttp(codigo: Int, mensaje: String): HttpException {
    val cuerpo = "{\"mensaje\":\"$mensaje\"}".toResponseBody(null)
    return HttpException(Response.error<Any>(codigo, cuerpo))
}

fun errorSinConexion() = ErrorRemoto("sin conexión", sinConexion = true)
