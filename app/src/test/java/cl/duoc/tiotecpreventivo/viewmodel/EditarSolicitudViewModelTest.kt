package cl.duoc.tiotecpreventivo.viewmodel

import cl.duoc.tiotecpreventivo.data.catalogo.Categoria
import cl.duoc.tiotecpreventivo.data.local.entity.EstadoSolicitud
import cl.duoc.tiotecpreventivo.data.remote.ErrorRemoto
import cl.duoc.tiotecpreventivo.domain.ValidadorFormularios
import cl.duoc.tiotecpreventivo.repository.DatosSolicitud
import cl.duoc.tiotecpreventivo.repository.SolicitudRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** TT-40: flujo de edición de una solicitud pendiente. */
@OptIn(ExperimentalCoroutinesApi::class)
class EditarSolicitudViewModelTest {

    private val repo = mockk<SolicitudRepository>()

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        coEvery { repo.obtenerParaEditar(1) } returns
            DatosSolicitud("Ana", Categoria.RESPALDOS, EstadoSolicitud.PENDIENTE)
    }

    @After
    fun restaurar() = Dispatchers.resetMain()

    @Test
    fun cargaLosDatosYGuardaLosCambios() {
        coEvery { repo.actualizar(1, "Ana Prueba", Categoria.RECUPERACION) } returns true
        val vm = EditarSolicitudViewModel(1, repo)
        assertEquals("Ana", vm.uiState.value.alias)

        vm.cambiarAlias("  Ana   Prueba ")
        vm.cambiarCategoria(Categoria.RECUPERACION)
        vm.guardar()

        assertTrue(vm.uiState.value.guardada)
        coVerify(exactly = 1) { repo.actualizar(1, "Ana Prueba", Categoria.RECUPERACION) }
    }

    @Test
    fun conAliasInvalidoNoLlamaAlServicio() {
        val vm = EditarSolicitudViewModel(1, repo)

        vm.cambiarAlias("")
        vm.guardar()

        assertEquals(ValidadorFormularios.ALIAS_VACIO, vm.uiState.value.errorAlias)
        coVerify(exactly = 0) { repo.actualizar(any(), any(), any()) }
    }

    @Test
    fun unaSolicitudQueNoEstaPendienteNoSeEdita() {
        coEvery { repo.obtenerParaEditar(1) } returns
            DatosSolicitud("Ana", Categoria.RESPALDOS, EstadoSolicitud.EN_REVISION)

        val vm = EditarSolicitudViewModel(1, repo)

        assertEquals(EditarSolicitudViewModel.NO_PENDIENTE, vm.uiState.value.errorCarga)
    }

    @Test
    fun muestraElErrorDelServicio() {
        coEvery { repo.actualizar(any(), any(), any()) } throws ErrorRemoto("Sin conexión", sinConexion = true)
        val vm = EditarSolicitudViewModel(1, repo)

        vm.guardar()

        assertNotNull(vm.uiState.value.errorGuardado)
    }
}
