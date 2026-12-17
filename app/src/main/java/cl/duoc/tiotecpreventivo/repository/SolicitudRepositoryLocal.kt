package cl.duoc.tiotecpreventivo.repository

import cl.duoc.tiotecpreventivo.data.catalogo.Categoria
import cl.duoc.tiotecpreventivo.data.local.dao.SolicitudDao
import cl.duoc.tiotecpreventivo.data.local.entity.EstadoSolicitud
import cl.duoc.tiotecpreventivo.data.local.entity.SolicitudConHistorial
import cl.duoc.tiotecpreventivo.data.local.entity.SolicitudEntity
import kotlinx.coroutines.flow.Flow

/**
 * Implementación local de [SolicitudRepository]: trabaja solo con Room.
 * Es la clase base de [SolicitudRepositorySincronizado], que agrega el microservicio (TT-41).
 */
open class SolicitudRepositoryLocal(
    protected val dao: SolicitudDao,
    protected val reloj: () -> Long = System::currentTimeMillis
) : SolicitudRepository {

    override fun observarTodas(): Flow<List<SolicitudEntity>> = dao.observarTodas()

    override fun observarConHistorial(id: Long): Flow<SolicitudConHistorial?> = dao.observarConHistorial(id)

    override suspend fun obtenerConHistorial(id: Long): SolicitudConHistorial? = dao.obtenerConHistorial(id)

    /** Crea la solicitud con código DEMO-00X y su primer registro de historial. */
    override suspend fun crear(perfilId: Long, categoria: Categoria): Long =
        dao.crear(perfilId, categoria, reloj())

    override suspend fun cambiarEstado(id: Long, estado: EstadoSolicitud): Boolean =
        dao.cambiarEstado(id, estado, reloj())

    /** TT-40: datos para el formulario de edición. null si no existe o no hay servicio. */
    override suspend fun obtenerParaEditar(id: Long): DatosSolicitud? = null

    /** TT-40: cambia alias y categoría. false si no existe o no hay servicio. */
    override suspend fun actualizar(id: Long, alias: String, categoria: Categoria): Boolean = false

    /** Borra la solicitud. Devuelve false si ya no existía. */
    override suspend fun eliminar(id: Long): Boolean = dao.borrar(id) > 0

    /** Trae la lista del servicio y actualiza la copia local. Sin servicio no hace nada. */
    override suspend fun sincronizar() {}

    /** Trae del servicio el detalle (con historial) de una solicitud. Sin servicio no hace nada. */
    override suspend fun sincronizarDetalle(id: Long) {}
}
