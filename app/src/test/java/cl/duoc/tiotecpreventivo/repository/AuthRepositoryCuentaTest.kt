package cl.duoc.tiotecpreventivo.repository

import cl.duoc.tiotecpreventivo.data.remote.ErrorRemoto
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

// #pruebas de recuperacion y cuenta en el repositorio
/** TT-37: recuperar contraseña, editar la cuenta y cambiar la contraseña. */
class AuthRepositoryCuentaTest {

    private val api = UsuariosApiFalsa()
    private val almacen = AlmacenSesionFalso()
    private val repositorio = AuthRepository(api, almacen)

    @Test
    fun pedirRecuperacionEnviaElCorreoYDevuelveElCodigoDeDemostracion() = runBlocking {
        val respuesta = repositorio.pedirRecuperacion("ana@tiotec.cl")

        assertEquals("ana@tiotec.cl", api.ultimaRecuperacion?.correo)
        assertEquals("123456", respuesta.codigoDemo)
    }

    @Test
    fun confirmarRecuperacionEnviaCorreoCodigoYClaveNueva() = runBlocking {
        repositorio.confirmarRecuperacion("ana@tiotec.cl", "123456", "Nueva5678")

        val enviado = api.ultimaConfirmacion!!
        assertEquals("ana@tiotec.cl", enviado.correo)
        assertEquals("123456", enviado.codigo)
        assertEquals("Nueva5678", enviado.nueva)
    }

    @Test
    fun recuperarLaContrasenaNoAbreSesion() = runBlocking {
        repositorio.confirmarRecuperacion("ana@tiotec.cl", "123456", "Nueva5678")

        assertNull(almacen.actual.value)
    }

    @Test
    fun unCodigoMaloSaleComoErrorDelServicio() = runBlocking {
        api.falloConfirmacion = errorHttp(400, "Codigo invalido o vencido.")

        try {
            repositorio.confirmarRecuperacion("ana@tiotec.cl", "000000", "Nueva5678")
            fail("debía fallar")
        } catch (e: ErrorRemoto) {
            assertEquals("Codigo invalido o vencido.", e.message)
        }
    }

    @Test
    fun editarLaCuentaActualizaLaSesionGuardada() = runBlocking {
        repositorio.iniciarSesion("ana@tiotec.cl", "Clave1234")

        val nueva = repositorio.actualizarCuenta(7, "Ana Maria", "ana.maria@tiotec.cl")

        assertEquals(7L, api.actorDelPerfil)
        assertEquals("Ana Maria", api.ultimoPerfil?.nombre)
        assertEquals("Ana Maria", nueva.nombre)
        assertEquals("ana.maria@tiotec.cl", almacen.actual.value?.correo)
    }

    @Test
    fun uncorreoRepetidoNoCambiaLaSesion() = runBlocking {
        repositorio.iniciarSesion("ana@tiotec.cl", "Clave1234")
        api.falloPerfil = errorHttp(409, "Ya existe una cuenta con ese correo.")

        try {
            repositorio.actualizarCuenta(7, "Ana", "otra@tiotec.cl")
            fail("debía fallar")
        } catch (e: ErrorRemoto) {
            assertTrue(e.conflicto)
        }
        assertEquals("ana@tiotec.cl", almacen.actual.value?.correo)
    }

    @Test
    fun cambiarLaContrasenaEnviaLaActualYLaNueva() = runBlocking {
        repositorio.cambiarContrasena(7, "Clave1234", "Nueva5678")

        assertEquals("Clave1234", api.ultimoCambioContrasena?.actual)
        assertEquals("Nueva5678", api.ultimoCambioContrasena?.nueva)
    }

    @Test
    fun laContrasenaActualIncorrectaSaleComoErrorDelServicio() = runBlocking {
        api.falloCambioContrasena = errorHttp(400, "La contrasena actual no es correcta.")

        try {
            repositorio.cambiarContrasena(7, "mala", "Nueva5678")
            fail("debía fallar")
        } catch (e: ErrorRemoto) {
            assertEquals("La contrasena actual no es correcta.", e.message)
        }
    }
}
