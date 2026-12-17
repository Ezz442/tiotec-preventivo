package cl.duoc.tiotecpreventivo.repository

import cl.duoc.tiotecpreventivo.data.catalogo.Categoria
import cl.duoc.tiotecpreventivo.data.local.dao.PerfilDao
import cl.duoc.tiotecpreventivo.data.local.dao.SincronizacionDao
import cl.duoc.tiotecpreventivo.data.local.dao.SolicitudDao
import cl.duoc.tiotecpreventivo.data.local.entity.EstadoSolicitud
import cl.duoc.tiotecpreventivo.data.local.entity.ExperienciaDigital
import cl.duoc.tiotecpreventivo.data.local.entity.PerfilEntity
import cl.duoc.tiotecpreventivo.data.remote.ErrorRemoto
import cl.duoc.tiotecpreventivo.data.remote.SolicitudesApi
import cl.duoc.tiotecpreventivo.data.remote.model.SolicitudDto
import cl.duoc.tiotecpreventivo.data.remote.model.SolicitudPeticion
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

/** TT-43: lectura y PUT para editar solicitudes en el repositorio sincronizado. */
class EdicionSolicitudRepositoryTest {

    private val dao = mockk<SolicitudDao>(relaxed = true)
    private val api = mockk<SolicitudesApi>()
    private val sincronizacion = mockk<SincronizacionDao>(relaxed = true)
    private val perfilDao = mockk<PerfilDao>()
    private val repo = SolicitudRepositorySincronizado(dao, api, sincronizacion, perfilDao) { 1000L }

    @Before
    fun preparar() {
        coEvery { perfilDao.obtener() } returns PerfilEntity(1, "Ana", ExperienciaDigital.PRINCIPIANTE, 0, 0)
    }

    private fun dto(categoria: String = "RESPALDOS") =
        SolicitudDto(5, "DEMO-005", "Ana", categoria, "PENDIENTE", 10, 20, historial = emptyList())

    private fun http(codigo: Int) = HttpException(Response.error<Any>(codigo, "".toResponseBody(null)))

    @Test
    fun obtenerParaEditarDevuelveElAliasDelServicio() = runTest {
        coEvery { api.obtener(5) } returns dto()

        assertEquals(
            DatosSolicitud("Ana", Categoria.RESPALDOS, EstadoSolicitud.PENDIENTE),
            repo.obtenerParaEditar(5)
        )
    }

    @Test
    fun obtenerParaEditarUnaQueNoExisteLaQuitaDeRoom() = runTest {
        coEvery { api.obtener(5) } throws http(404)

        assertNull(repo.obtenerParaEditar(5))
        coVerify { sincronizacion.borrarSolicitud(5) }
    }

    @Test
    fun actualizarEnviaElPut() = runTest {
        coEvery { api.actualizar(5, any()) } returns dto("RECUPERACION")

        assertTrue(repo.actualizar(5, "Ana B", Categoria.RECUPERACION))

        coVerify { api.actualizar(5, SolicitudPeticion("Ana B", "RECUPERACION")) }
    }

    @Test
    fun actualizarUnaQueNoExisteDevuelveFalso() = runTest {
        coEvery { api.actualizar(5, any()) } throws http(404)

        assertFalse(repo.actualizar(5, "Ana", Categoria.RESPALDOS))
    }

    @Test(expected = ErrorRemoto::class)
    fun actualizarUnaQueNoEstaPendientePropagaElError() = runTest {
        coEvery { api.actualizar(5, any()) } throws http(409)

        repo.actualizar(5, "Ana", Categoria.RESPALDOS)
    }
}
