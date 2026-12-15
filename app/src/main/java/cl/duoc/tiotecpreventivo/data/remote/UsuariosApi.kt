package cl.duoc.tiotecpreventivo.data.remote

import cl.duoc.tiotecpreventivo.data.remote.model.LoginPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.RegistroPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.UsuarioDto
import retrofit2.http.Body
import retrofit2.http.POST

// #endpoints Retrofit de usuarios
/** Endpoints de usuarios-service (puerto 8083). Documentados en backend/usuarios-service/README.md. */
interface UsuariosApi {

    // #registrar usuario
    @POST("api/usuarios/registro")
    suspend fun registrar(@Body peticion: RegistroPeticion): UsuarioDto

    // #iniciar sesion
    @POST("api/usuarios/login")
    suspend fun iniciarSesion(@Body peticion: LoginPeticion): UsuarioDto
}
