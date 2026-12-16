package cl.duoc.tiotecpreventivo.viewmodel

import cl.duoc.tiotecpreventivo.domain.Permiso
import cl.duoc.tiotecpreventivo.domain.RolUsuario
import cl.duoc.tiotecpreventivo.domain.Sesion
import cl.duoc.tiotecpreventivo.repository.AlmacenSesionFalso
import cl.duoc.tiotecpreventivo.repository.AuthRepository
import cl.duoc.tiotecpreventivo.repository.UsuariosApiFalsa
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

// #pruebas del estado de la sesion
/** TT-36: sin sesión se muestra el login; con sesión guardada se abre la app; cerrar sesión la borra. */
@OptIn(ExperimentalCoroutinesApi::class)
class SesionViewModelTest {

    @Before
    fun antes() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun despues() = Dispatchers.resetMain()

    private fun crear(almacen: AlmacenSesionFalso) =
        SesionViewModel(AuthRepository(UsuariosApiFalsa(), almacen))

    @Test
    fun sinSesionGuardadaNoHayUsuario() {
        val estado = crear(AlmacenSesionFalso()).uiState.value

        assertFalse(estado.cargando)
        assertNull(estado.sesion)
    }

    @Test
    fun conSesionGuardadaLaRecuperaAlAbrirLaApp() {
        val guardada = Sesion(3, "Sofia", "sofia@tiotec.cl", RolUsuario.SUPERVISOR, setOf(Permiso.REASIGNAR_SOLICITUDES))

        val estado = crear(AlmacenSesionFalso(guardada)).uiState.value

        assertEquals(guardada, estado.sesion)
    }

    @Test
    fun cerrarSesionBorraLaSesion() {
        val almacen = AlmacenSesionFalso(Sesion(3, "Sofia", "s@tiotec.cl", RolUsuario.USUARIO, emptySet()))
        val vm = crear(almacen)
        assertNotNull(vm.uiState.value.sesion)

        vm.cerrarSesion()

        assertNull(vm.uiState.value.sesion)
        assertNull(almacen.actual.value)
    }
}
