package cl.duoc.tiotecpreventivo.viewmodel

import cl.duoc.tiotecpreventivo.data.catalogo.CatalogoLocal
import cl.duoc.tiotecpreventivo.data.catalogo.CatalogoRepositoryLocal
import cl.duoc.tiotecpreventivo.data.catalogo.Categoria
import cl.duoc.tiotecpreventivo.data.local.dao.ContenidoDao
import cl.duoc.tiotecpreventivo.data.local.entity.ContenidoEntity
import cl.duoc.tiotecpreventivo.repository.ContenidoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** TT-39: formulario de contenidos y su aparición en Aprende. */
@OptIn(ExperimentalCoroutinesApi::class)
class ContenidosAdminViewModelTest {

    private class DaoFalso : ContenidoDao {
        val filas = MutableStateFlow<List<ContenidoEntity>>(emptyList())
        private var siguiente = 1L

        override fun observarTodos() = filas

        override suspend fun insertar(contenido: ContenidoEntity): Long {
            val id = siguiente++
            filas.value = filas.value + contenido.copy(id = id)
            return id
        }

        override suspend fun actualizar(contenido: ContenidoEntity): Int {
            if (filas.value.none { it.id == contenido.id }) return 0
            filas.value = filas.value.map { if (it.id == contenido.id) contenido else it }
            return 1
        }

        override suspend fun eliminar(id: Long): Int {
            val antes = filas.value.size
            filas.value = filas.value.filterNot { it.id == id }
            return antes - filas.value.size
        }
    }

    private val dao = DaoFalso()
    private val repository = ContenidoRepository(dao)

    @Before
    fun antes() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun despues() = Dispatchers.resetMain()

    private fun ContenidosAdminViewModel.llenar(titulo: String = "Copia semanal") {
        cambiarCategoria(Categoria.RESPALDOS)
        cambiarTitulo(titulo)
        cambiarResumen("Guarda una copia cada semana.")
        cambiarCuerpo("Elige un día y revisa que la copia se pueda abrir.")
    }

    @Test
    fun noGuardaSiFaltanCampos() {
        val viewModel = ContenidosAdminViewModel(repository)

        viewModel.guardar()

        assertNotNull(viewModel.uiState.value.errorTitulo)
        assertNotNull(viewModel.uiState.value.errorCategoria)
        assertTrue(dao.filas.value.isEmpty())
    }

    @Test
    fun creaEditaYElimina() {
        val viewModel = ContenidosAdminViewModel(repository)
        viewModel.llenar()
        viewModel.guardar()

        val creado = viewModel.uiState.value.contenidos.single()
        assertEquals("ADM-1", creado.id)
        assertEquals("", viewModel.uiState.value.titulo)

        viewModel.editar(creado)
        viewModel.cambiarTitulo("Copia mensual")
        viewModel.guardar()
        assertEquals("Copia mensual", viewModel.uiState.value.contenidos.single().titulo)
        assertNull(viewModel.uiState.value.editandoId)

        viewModel.eliminar(creado.id)
        assertTrue(viewModel.uiState.value.contenidos.isEmpty())
    }

    @Test
    fun loCreadoApareceEnAprendeYRespetaElFiltro() {
        val aprende = AprendeViewModel(CatalogoRepositoryLocal(), repository.observar())
        val admin = ContenidosAdminViewModel(repository)

        admin.llenar()
        admin.guardar()

        assertEquals(CatalogoLocal.contenidos.size + 1, aprende.uiState.value.contenidos.size)
        aprende.seleccionarCategoria(Categoria.AUTENTICACION)
        assertTrue(aprende.uiState.value.contenidos.none { it.id == "ADM-1" })
        aprende.seleccionarCategoria(Categoria.RESPALDOS)
        assertTrue(aprende.uiState.value.contenidos.any { it.id == "ADM-1" })
    }
}
