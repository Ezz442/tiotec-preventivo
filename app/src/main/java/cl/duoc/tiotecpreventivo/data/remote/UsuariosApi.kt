package cl.duoc.tiotecpreventivo.data.remote

import cl.duoc.tiotecpreventivo.data.remote.model.CambioContrasenaPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.ConfirmarRecuperacionPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.LoginPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.PerfilCuentaPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.RecuperacionPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.RecuperacionRespuesta
import cl.duoc.tiotecpreventivo.data.remote.model.RegistroPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.UsuarioAdminPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.UsuarioDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Cabecera con el id de quien llama. usuarios-service la usa para saber quién es y qué permisos tiene
 * (simplificación académica, ver docs/TT-34-roles.md).
 */
const val CABECERA_USUARIO = "X-Usuario-Id"

// #endpoints Retrofit de usuarios
/** Endpoints de usuarios-service (puerto 8083). Documentados en backend/usuarios-service/README.md. */
interface UsuariosApi {

    // #registrar usuario
    @POST("api/usuarios/registro")
    suspend fun registrar(@Body peticion: RegistroPeticion): UsuarioDto

    // #iniciar sesion
    @POST("api/usuarios/login")
    suspend fun iniciarSesion(@Body peticion: LoginPeticion): UsuarioDto

    // #pedir codigo para recuperar la contrasena (TT-37)
    @POST("api/usuarios/recuperacion")
    suspend fun pedirRecuperacion(@Body peticion: RecuperacionPeticion): RecuperacionRespuesta

    // #confirmar recuperacion con el codigo (TT-37)
    @POST("api/usuarios/recuperacion/confirmar")
    suspend fun confirmarRecuperacion(@Body peticion: ConfirmarRecuperacionPeticion)

    // #editar nombre y correo de la cuenta (TT-37)
    @PUT("api/usuarios/{id}/perfil")
    suspend fun actualizarPerfil(
        @Header(CABECERA_USUARIO) actor: Long,
        @Path("id") id: Long,
        @Body peticion: PerfilCuentaPeticion
    ): UsuarioDto

    // #cambiar contrasena conociendo la actual (TT-37)
    @PATCH("api/usuarios/{id}/contrasena")
    suspend fun cambiarContrasena(
        @Header(CABECERA_USUARIO) actor: Long,
        @Path("id") id: Long,
        @Body peticion: CambioContrasenaPeticion
    )

    // #listar usuarios (solo administrador, TT-38)
    @GET("api/usuarios")
    suspend fun listarUsuarios(@Header(CABECERA_USUARIO) actor: Long): List<UsuarioDto>

    // #editar rol y estado de un usuario (solo administrador, TT-38)
    @PUT("api/usuarios/{id}")
    suspend fun actualizarUsuario(
        @Header(CABECERA_USUARIO) actor: Long,
        @Path("id") id: Long,
        @Body peticion: UsuarioAdminPeticion
    ): UsuarioDto

    // #eliminar un usuario (solo administrador, TT-38)
    @DELETE("api/usuarios/{id}")
    suspend fun eliminarUsuario(@Header(CABECERA_USUARIO) actor: Long, @Path("id") id: Long)
}
