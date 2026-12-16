package cl.duoc.tiotecpreventivo.repository

import cl.duoc.tiotecpreventivo.data.catalogo.Categoria
import cl.duoc.tiotecpreventivo.data.local.dao.ContenidoDao
import cl.duoc.tiotecpreventivo.data.local.dao.DispositivoDao
import cl.duoc.tiotecpreventivo.data.local.dao.SolicitudDao
import cl.duoc.tiotecpreventivo.data.local.entity.DispositivoEntity
import cl.duoc.tiotecpreventivo.data.local.entity.EstadoSolicitud
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** TT-43: implementaciones locales (solo Room) y contenidos del administrador. */
class RepositoriosLocalesTest {

    @Test
    fun laSolicitudLocalUsaSoloRoom() = runTest {
        val dao = mockk<SolicitudDao>()
        coEvery { dao.crear(1, Categoria.RESPALDOS, 10) } returns 7
        coEvery { dao.cambiarEstado(7, EstadoSolicitud.EN_REVISION, 10) } returns true
        val repo: SolicitudRepository = SolicitudRepositoryLocal(dao) { 10L }

        assertEquals(7L, repo.crear(1, Categoria.RESPALDOS))
        assertTrue(repo.cambiarEstado(7, EstadoSolicitud.EN_REVISION))
        // Sin servicio no hay datos para editar ni nada que sincronizar.
        assertNull(repo.obtenerParaEditar(7))
        assertFalse(repo.actualizar(7, "Ana", Categoria.RESPALDOS))
        repo.sincronizar()
        repo.sincronizarDetalle(7)
    }

    @Test
    fun eliminarUnDispositivoLocalDistingueLosCasos() = runTest {
        val dao = mockk<DispositivoDao>()
        val dispositivo = mockk<DispositivoEntity>()
        every { dispositivo.imagenRuta } returns "foto.jpg"
        coEvery { dao.obtener(1) } returns dispositivo
        coEvery { dao.obtener(2) } returns dispositivo
        coEvery { dao.obtener(3) } returns null
        coEvery { dao.eliminarOArchivar(1, 10) } returns false
        coEvery { dao.eliminarOArchivar(2, 10) } returns true
        coEvery { dao.actualizarImagen(1, null, 10) } just Runs
        val repo: DispositivoRepository = DispositivoRepositoryLocal(dao) { 10L }

        assertEquals(ResultadoEliminacion.Eliminado("foto.jpg"), repo.eliminar(1))
        assertEquals(ResultadoEliminacion.Archivado, repo.eliminar(2))
        assertEquals(ResultadoEliminacion.NoEncontrado, repo.eliminar(3))
        repo.actualizarImagen(1, null)
        coVerify { dao.actualizarImagen(1, null, 10) }
    }

    @Test
    fun unContenidoConIdAjenoNoSeModifica() = runTest {
        val dao = mockk<ContenidoDao>()
        val repo = ContenidoRepository(dao)

        assertFalse(repo.guardar("CON-AUT-01", Categoria.RESPALDOS, "Titulo", "Resumen", "Cuerpo"))
        assertFalse(repo.eliminar("CON-AUT-01"))
        coVerify(exactly = 0) { dao.actualizar(any()) }
    }
}
