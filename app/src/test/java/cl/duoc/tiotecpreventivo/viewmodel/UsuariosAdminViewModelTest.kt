package cl.duoc.tiotecpreventivo.viewmodel

import cl.duoc.tiotecpreventivo.domain.CuentaUsuario
import cl.duoc.tiotecpreventivo.domain.RolUsuario
import cl.duoc.tiotecpreventivo.repository.UsuariosAdminRepository
import cl.duoc.tiotecpreventivo.repository.UsuariosApiFalsa
import cl.duoc.tiotecpreventivo.repository.errorHttp
import cl.duoc.tiotecpreventivo.repository.usuarioDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

// #pruebas del ViewModel de gestion de usuarios
/** TT-38: lista, filtro, cambio de rol, desactivar y eliminar con confirmación. */
@OptIn(ExperimentalCoroutinesApi::class)
class UsuariosAdminViewModelTest {

    private val api = UsuariosApiFalsa().apply {
        usuarios = mutableListOf(
            usuarioDto(id = 1, nombre = "Admin Alicia", correo = "admin@tiotec.cl", rol = "ADMINISTRADOR"),
            usuarioDto(id = 3, nombre = "Tecnico Tomas", correo = "tecnico@tiotec.cl", rol = "TECNICO"),
            usuarioDto(id = 4, nombre = "Usuario Ursula", correo = "usuario@tiotec.cl", rol = "USUARIO")
        )
    }

    @Before
    fun antes() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun despues() = Dispatchers.resetMain()

    private fun crear() = UsuariosAdminViewModel(UsuariosAdminRepository(api), actorId = 1)

    @Test
    fun alAbrirCargaLaLista() {
        val estado = crear().uiState.value

        assertFalse(estado.cargando)
        assertEquals(listOf(1L, 3L, 4L), estado.cuentas.map { it.id })
    }

    @Test
    fun sinPermisoMuestraElErrorDelServicio() {
        api.falloListado = errorHttp(403, "Tu rol no tiene permiso para esta accion.")

        val estado = crear().uiState.value

        assertEquals("Tu rol no tiene permiso para esta accion.", estado.errorCarga)
        assertFalse(estado.cargando)
    }

    @Test
    fun sinConexionMuestraElMensajeDeConexionYSePuedeReintentar() {
        api.falloListado = java.io.IOException("apagado")
        val vm = crear()
        assertNotNull(vm.uiState.value.errorCarga)

        api.falloListado = null
        vm.cargar()

        assertNull(vm.uiState.value.errorCarga)
        assertEquals(3, vm.uiState.value.cuentas.size)
    }

    @Test
    fun elFiltroMuestraSoloLasCuentasDeEseRol() {
        val vm = crear()

        vm.filtrarPorRol(RolUsuario.TECNICO)
        assertEquals(listOf(3L), vm.uiState.value.visibles.map { it.id })

        vm.filtrarPorRol(null)
        assertEquals(3, vm.uiState.value.visibles.size)
    }

    @Test
    fun cambiarElRolActualizaLaListaYAvisa() {
        val vm = crear()

        vm.cambiarRol(vm.uiState.value.cuentas.first { it.id == 4L }, RolUsuario.SUPERVISOR)

        val estado = vm.uiState.value
        assertEquals(RolUsuario.SUPERVISOR, estado.cuentas.first { it.id == 4L }.rol)
        assertEquals("Usuario Ursula ahora es Supervisor.", estado.mensaje)
        assertNull(estado.operandoId)
    }

    @Test
    fun elegirElMismoRolNoLlamaAlServicio() {
        val vm = crear()
        val llamadas = api.llamadas

        vm.cambiarRol(vm.uiState.value.cuentas.first { it.id == 4L }, RolUsuario.USUARIO)

        assertEquals(llamadas, api.llamadas)
    }

    @Test
    fun desactivarYActivarAlternanElEstado() {
        val vm = crear()
        val ursula = vm.uiState.value.cuentas.first { it.id == 4L }

        vm.alternarActivo(ursula)
        assertFalse(vm.uiState.value.cuentas.first { it.id == 4L }.activo)
        assertEquals("Cuenta de Usuario Ursula desactivada.", vm.uiState.value.mensaje)

        vm.alternarActivo(vm.uiState.value.cuentas.first { it.id == 4L })
        assertEquals(true, vm.uiState.value.cuentas.first { it.id == 4L }.activo)
    }

    @Test
    fun laReglaDelUltimoAdministradorMuestraElMensajeYNoCambiaLaLista() {
        api.falloEdicionAdmin = errorHttp(400, "Debe quedar al menos un administrador activo.")
        val vm = crear()

        vm.cambiarRol(vm.uiState.value.cuentas.first { it.id == 1L }, RolUsuario.USUARIO)

        assertEquals("Debe quedar al menos un administrador activo.", vm.uiState.value.errorOperacion)
        assertEquals(RolUsuario.ADMINISTRADOR, vm.uiState.value.cuentas.first { it.id == 1L }.rol)
        assertNull(vm.uiState.value.operandoId)
    }

    @Test
    fun eliminarPideConfirmacionYLuegoQuitaLaCuenta() {
        val vm = crear()
        val tomas = vm.uiState.value.cuentas.first { it.id == 3L }

        vm.pedirEliminar(tomas)
        assertEquals(tomas, vm.uiState.value.cuentaPorEliminar)
        assertEquals(0, api.eliminados.size)

        vm.confirmarEliminar()

        assertEquals(listOf(3L), api.eliminados)
        assertEquals(listOf(1L, 4L), vm.uiState.value.cuentas.map { it.id })
        assertNull(vm.uiState.value.cuentaPorEliminar)
    }

    @Test
    fun cancelarLaEliminacionNoHaceNada() {
        val vm = crear()
        vm.pedirEliminar(vm.uiState.value.cuentas.first { it.id == 3L })

        vm.cancelarEliminar()
        vm.confirmarEliminar()

        assertEquals(0, api.eliminados.size)
        assertEquals(3, vm.uiState.value.cuentas.size)
    }

    @Test
    fun noSePuedeEliminarLaPropiaCuenta() {
        val vm = crear()

        vm.pedirEliminar(vm.uiState.value.cuentas.first { it.id == 1L })

        assertNull(vm.uiState.value.cuentaPorEliminar)
        assertEquals("No puedes eliminar tu propia cuenta.", vm.uiState.value.errorOperacion)
    }
}
