package cl.duoc.tiotecpreventivo.repository

import cl.duoc.tiotecpreventivo.data.remote.ErrorRemoto
import cl.duoc.tiotecpreventivo.domain.Permiso
import cl.duoc.tiotecpreventivo.domain.RolUsuario
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

// #pruebas del repositorio de login y registro
/** TT-36: el repositorio traduce la respuesta del servicio a una sesión guardada, o a un error legible. */
class AuthRepositoryTest {

    private val api = UsuariosApiFalsa()
    private val almacen = AlmacenSesionFalso()
    private val repositorio = AuthRepository(api, almacen)

    @Test
    fun loginCorrectoGuardaLaSesionConRolYPermisos() = runBlocking {
        val sesion = repositorio.iniciarSesion("ana@tiotec.cl", "Clave1234")

        assertEquals("ana@tiotec.cl", api.ultimoLogin?.correo)
        assertEquals(7L, sesion.usuarioId)
        assertEquals(RolUsuario.TECNICO, sesion.rol)
        assertTrue(sesion.tiene(Permiso.ATENDER_SOLICITUDES))
        assertTrue(!sesion.tiene(Permiso.GESTIONAR_USUARIOS))
        assertEquals(sesion, repositorio.sesion.first())
    }

    @Test
    fun registroEnviaLosDatosYDejaLaSesionAbierta() = runBlocking {
        api.respuesta = { usuarioDto(rol = "USUARIO", permisos = listOf("EVALUAR_DISPOSITIVOS", "CREAR_SOLICITUDES")) }

        val sesion = repositorio.registrar("Ana Perez", "ana@tiotec.cl", "Clave1234")

        assertEquals("Ana Perez", api.ultimoRegistro?.nombre)
        assertEquals("Clave1234", api.ultimoRegistro?.contrasena)
        assertEquals(RolUsuario.USUARIO, sesion.rol)
        assertEquals(sesion, almacen.actual.value)
    }

    @Test
    fun credencialesIncorrectasDanErrorConElMensajeDelServicioYNoGuardanSesion() = runBlocking {
        api.respuesta = { throw errorHttp(401, "Correo o contrasena incorrectos.") }

        try {
            repositorio.iniciarSesion("ana@tiotec.cl", "mala")
            fail("debía fallar")
        } catch (e: ErrorRemoto) {
            assertEquals(401, e.codigoHttp)
            assertEquals("Correo o contrasena incorrectos.", e.message)
        }
        assertNull(almacen.actual.value)
    }

    @Test
    fun correoRepetidoEnElRegistroEsUnConflicto() = runBlocking {
        api.respuesta = { throw errorHttp(409, "Ya existe una cuenta con ese correo.") }

        try {
            repositorio.registrar("Ana", "ana@tiotec.cl", "Clave1234")
            fail("debía fallar")
        } catch (e: ErrorRemoto) {
            assertTrue(e.conflicto)
            assertEquals("Ya existe una cuenta con ese correo.", e.message)
        }
        assertNull(almacen.actual.value)
    }

    @Test
    fun sinRedElErrorIndicaFaltaDeConexion() = runBlocking {
        api.respuesta = { throw java.io.IOException("sin red") }

        try {
            repositorio.iniciarSesion("ana@tiotec.cl", "Clave1234")
            fail("debía fallar")
        } catch (e: ErrorRemoto) {
            assertTrue(e.sinConexion)
        }
    }

    @Test
    fun unRolDesconocidoNoAbreSesion() = runBlocking {
        api.respuesta = { usuarioDto(rol = "SUPERHEROE") }

        try {
            repositorio.iniciarSesion("ana@tiotec.cl", "Clave1234")
            fail("debía fallar")
        } catch (e: ErrorRemoto) {
            assertTrue(e.message!!.contains("rol"))
        }
        assertNull(almacen.actual.value)
    }

    @Test
    fun permisosDesconocidosSeIgnoran() = runBlocking {
        api.respuesta = { usuarioDto(permisos = listOf("CREAR_SOLICITUDES", "VOLAR")) }

        val sesion = repositorio.iniciarSesion("ana@tiotec.cl", "Clave1234")

        assertEquals(setOf(Permiso.CREAR_SOLICITUDES), sesion.permisos)
    }

    @Test
    fun cerrarSesionBorraLaSesionGuardada() = runBlocking {
        repositorio.iniciarSesion("ana@tiotec.cl", "Clave1234")

        repositorio.cerrarSesion()

        assertNull(repositorio.sesion.first())
    }
}
