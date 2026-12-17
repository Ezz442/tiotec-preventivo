package cl.duoc.tiotecpreventivo.repository

import cl.duoc.tiotecpreventivo.data.catalogo.Categoria
import cl.duoc.tiotecpreventivo.data.catalogo.Contenido
import cl.duoc.tiotecpreventivo.data.local.dao.ContenidoDao
import cl.duoc.tiotecpreventivo.data.local.entity.ContenidoEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// #contenidos creados por el administrador (TT-39)
class ContenidoRepository(private val dao: ContenidoDao) {

    fun observar(): Flow<List<Contenido>> = dao.observarTodos().map { lista -> lista.map { it.aContenido() } }

    /** Crea el contenido si [id] es null; si no, lo actualiza. false si ya no existe. */
    suspend fun guardar(id: String?, categoria: Categoria, titulo: String, resumen: String, cuerpo: String): Boolean {
        val entidad = ContenidoEntity(categoria = categoria, titulo = titulo, resumen = resumen, cuerpo = cuerpo)
        if (id == null) {
            dao.insertar(entidad)
            return true
        }
        val numero = numeroDe(id) ?: return false
        return dao.actualizar(entidad.copy(id = numero)) > 0
    }

    suspend fun eliminar(id: String): Boolean {
        val numero = numeroDe(id) ?: return false
        return dao.eliminar(numero) > 0
    }

    private fun ContenidoEntity.aContenido() = Contenido("$PREFIJO$id", categoria, titulo, resumen, cuerpo)

    private fun numeroDe(id: String): Long? = id.removePrefix(PREFIJO).toLongOrNull()

    private companion object {
        /** Distingue estos ids de los del catálogo fijo ("CON-..."). */
        const val PREFIJO = "ADM-"
    }
}
