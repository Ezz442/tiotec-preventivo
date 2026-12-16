package cl.duoc.tiotecpreventivo.repository

import cl.duoc.tiotecpreventivo.data.remote.ErrorRemoto
import cl.duoc.tiotecpreventivo.domain.CuentaUsuario
import cl.duoc.tiotecpreventivo.domain.RolUsuario
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

// #pruebas del repositorio de gestion de usuarios
/** TT-38: listar, cambiar rol y estado, y eliminar. */
class UsuariosAdminRepositoryTest {

    private val api = UsuariosApiFalsa()
    private val repositorio = UsuariosAdminRepository(api)
    private val ana = CuentaUsuario(7, "Ana Perez", "ana@tiotec.cl", RolUsuario.USUARIO, true)

    @Test
    fun listarConvierteLasCuentasYSaltaLosRolesDesconocidos() = runBlocking {
        api.usuarios = mutableListOf(
            usuarioDto(id = 1, rol = "ADMINISTRADOR"),
            usuarioDto(id = 2, rol = "SUPERHEROE"),
            usuarioDto(id = 3, rol = "USUARIO", activo = false)
        )

        val cuentas = repositorio.listar(1)

        assertEquals(listOf(1L, 3L), cuentas.map { it.id })
        assertEquals(RolUsuario.ADMINISTRADOR, cuentas[0].rol)
        assertFalse(cuentas[1].activo)
    }

    @Test
    fun cambiarRolEnviaElRolNuevoYConservaLosDemasDatos() = runBlocking {
        val nueva = repositorio.cambiarRol(1, ana, RolUsuario.SUPERVISOR)

        assertEquals(1L, api.actorDeLaEdicion)
        assertEquals("SUPERVISOR", api.ultimaEdicionAdmin?.rol)
        assertEquals("ana@tiotec.cl", api.ultimaEdicionAdmin?.correo)
        assertEquals(true, api.ultimaEdicionAdmin?.activo)
        assertEquals(RolUsuario.SUPERVISOR, nueva.rol)
    }

    @Test
    fun cambiarEstadoEnviaElEstadoNuevoYConservaElRol() = runBlocking {
        val nueva = repositorio.cambiarEstado(1, ana, activo = false)

        assertEquals("USUARIO", api.ultimaEdicionAdmin?.rol)
        assertEquals(false, api.ultimaEdicionAdmin?.activo)
        assertFalse(nueva.activo)
    }

    @Test
    fun eliminarLlamaAlServicioConElId() = runBlocking {
        repositorio.eliminar(1, 7)

        assertEquals(listOf(7L), api.eliminados)
    }

    @Test
    fun unaReglaDelServicioSaleComoErrorConSuMensaje() = runBlocking {
        api.falloEdicionAdmin = errorHttp(400, "Debe quedar al menos un administrador activo.")

        try {
            repositorio.cambiarRol(1, ana.copy(rol = RolUsuario.ADMINISTRADOR), RolUsuario.USUARIO)
            fail("debía fallar")
        } catch (e: ErrorRemoto) {
            assertEquals("Debe quedar al menos un administrador activo.", e.message)
        }
    }

    @Test
    fun sinPermisoElServicioResponde403() = runBlocking {
        api.falloListado = errorHttp(403, "Tu rol no tiene permiso para esta accion.")

        try {
            repositorio.listar(4)
            fail("debía fallar")
        } catch (e: ErrorRemoto) {
            assertEquals(403, e.codigoHttp)
            assertTrue(e.message!!.contains("permiso"))
        }
    }
}
