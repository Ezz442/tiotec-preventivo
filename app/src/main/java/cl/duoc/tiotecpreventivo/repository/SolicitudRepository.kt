package cl.duoc.tiotecpreventivo.repository

import cl.duoc.tiotecpreventivo.data.catalogo.Categoria
import cl.duoc.tiotecpreventivo.data.local.entity.EstadoSolicitud
import cl.duoc.tiotecpreventivo.data.local.entity.SolicitudConHistorial
import cl.duoc.tiotecpreventivo.data.local.entity.SolicitudEntity
import kotlinx.coroutines.flow.Flow

/** Datos editables de una solicitud (TT-40). El alias solo lo guarda el servicio. */
data class DatosSolicitud(
    val alias: String,
    val categoria: Categoria,
    val estado: EstadoSolicitud
)

// #contrato del repositorio de solicitudes
/**
 * TT-41: lo que la app puede hacer con las solicitudes. Los ViewModels dependen de esta interfaz y
 * [cl.duoc.tiotecpreventivo.data.AppContainer] decide qué implementación entrega.
 */
interface SolicitudRepository {

    fun observarTodas(): Flow<List<SolicitudEntity>>

    fun observarConHistorial(id: Long): Flow<SolicitudConHistorial?>

    suspend fun obtenerConHistorial(id: Long): SolicitudConHistorial?

    /** Crea la solicitud con código DEMO-00X y su primer registro de historial. */
    suspend fun crear(perfilId: Long, categoria: Categoria): Long

    suspend fun cambiarEstado(id: Long, estado: EstadoSolicitud): Boolean

    /** TT-40: datos para el formulario de edición. null si no existe o no hay servicio. */
    suspend fun obtenerParaEditar(id: Long): DatosSolicitud?

    /** TT-40: cambia alias y categoría. false si no existe o no hay servicio. */
    suspend fun actualizar(id: Long, alias: String, categoria: Categoria): Boolean

    /** Borra la solicitud. Devuelve false si ya no existía. */
    suspend fun eliminar(id: Long): Boolean

    /** Trae la lista del servicio y actualiza la copia local. Sin servicio no hace nada. */
    suspend fun sincronizar()

    /** Trae del servicio el detalle (con historial) de una solicitud. Sin servicio no hace nada. */
    suspend fun sincronizarDetalle(id: Long)
}
