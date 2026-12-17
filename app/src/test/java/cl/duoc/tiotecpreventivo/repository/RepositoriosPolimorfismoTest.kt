package cl.duoc.tiotecpreventivo.repository

import cl.duoc.tiotecpreventivo.data.local.dao.DispositivoDao
import cl.duoc.tiotecpreventivo.data.local.dao.PerfilDao
import cl.duoc.tiotecpreventivo.data.local.dao.SincronizacionDao
import cl.duoc.tiotecpreventivo.data.local.dao.SolicitudDao
import cl.duoc.tiotecpreventivo.data.local.entity.PerfilEntity
import cl.duoc.tiotecpreventivo.data.remote.DispositivosApi
import cl.duoc.tiotecpreventivo.data.remote.SolicitudesApi
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

/** TT-41: el mismo llamado, a través de la interfaz, se comporta distinto según la implementación. */
class RepositoriosPolimorfismoTest {

    @Test
    fun eliminarUnaSolicitudSoloLlamaAlServicioEnLaSincronizada() = runTest {
        val dao = mockk<SolicitudDao>()
        val api = mockk<SolicitudesApi>()
        val sincronizacion = mockk<SincronizacionDao>()
        coEvery { dao.borrar(5) } returns 1
        coEvery { api.eliminar(5) } just Runs
        coEvery { sincronizacion.borrarSolicitud(5) } returns 1
        val local: SolicitudRepository = SolicitudRepositoryLocal(dao)
        val sincronizada: SolicitudRepository =
            SolicitudRepositorySincronizado(dao, api, sincronizacion, mockk<PerfilDao>())

        assertTrue(local.eliminar(5))
        coVerify(exactly = 0) { api.eliminar(any()) }

        assertTrue(sincronizada.eliminar(5))
        coVerify(exactly = 1) { api.eliminar(5) }
    }

    @Test
    fun sincronizarDispositivosSoloLlamaAlServicioEnLaSincronizada() = runTest {
        val dao = mockk<DispositivoDao>()
        val api = mockk<DispositivosApi>()
        val sincronizacion = mockk<SincronizacionDao>()
        val perfilDao = mockk<PerfilDao>()
        val perfil = mockk<PerfilEntity>()
        every { perfil.id } returns 1
        coEvery { perfilDao.obtener() } returns perfil
        coEvery { api.listar() } returns emptyList()
        coEvery { sincronizacion.guardarDispositivosRemotos(1, emptyList()) } just Runs
        val repositorios: List<DispositivoRepository> = listOf(
            DispositivoRepositoryLocal(dao),
            DispositivoRepositorySincronizado(dao, api, sincronizacion, perfilDao)
        )

        repositorios.forEach { it.sincronizar() }

        coVerify(exactly = 1) { api.listar() }
    }
}
