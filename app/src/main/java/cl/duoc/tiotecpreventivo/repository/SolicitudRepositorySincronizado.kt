package cl.duoc.tiotecpreventivo.repository

import cl.duoc.tiotecpreventivo.data.catalogo.Categoria
import cl.duoc.tiotecpreventivo.data.local.dao.PerfilDao
import cl.duoc.tiotecpreventivo.data.local.dao.SincronizacionDao
import cl.duoc.tiotecpreventivo.data.local.dao.SolicitudDao
import cl.duoc.tiotecpreventivo.data.local.entity.EstadoSolicitud
import cl.duoc.tiotecpreventivo.data.remote.ErrorRemoto
import cl.duoc.tiotecpreventivo.data.remote.SolicitudesApi
import cl.duoc.tiotecpreventivo.data.remote.aEntidad
import cl.duoc.tiotecpreventivo.data.remote.historialEntidades
import cl.duoc.tiotecpreventivo.data.remote.llamarServicio
import cl.duoc.tiotecpreventivo.data.remote.model.CambioEstadoPeticion
import cl.duoc.tiotecpreventivo.data.remote.model.SolicitudDto
import cl.duoc.tiotecpreventivo.data.remote.model.SolicitudPeticion

// #repositorio solicitudes: servicio + copia local Room
/**
 * TT-29: solicitudes con solicitudes-service como fuente de verdad.
 *
 * Cada operación primero se hace en el servicio y, si resulta bien, se refleja en Room con el mismo
 * id. Las pantallas siguen leyendo de Room, así que la lista se ve al instante y también sin
 * conexión; escribir (crear, cambiar estado, eliminar) sí exige que el servicio responda.
 *
 * El perfil (alias) es un dato local que no se sincroniza: solo se envía el alias al crear.
 */
class SolicitudRepositorySincronizado(
    dao: SolicitudDao,
    private val api: SolicitudesApi,
    private val sincronizacionDao: SincronizacionDao,
    private val perfilDao: PerfilDao,
    reloj: () -> Long = System::currentTimeMillis
) : SolicitudRepositoryLocal(dao, reloj) {

    // #baja la lista del servicio y actualiza Room
    override suspend fun sincronizar() {
        val perfil = perfilDao.obtener() ?: return
        val remotas = llamarServicio { api.listar() }
        sincronizacionDao.reemplazarSolicitudes(remotas.mapNotNull { it.aEntidad(perfil.id) })
    }

    // #baja el detalle e historial de una solicitud
    override suspend fun sincronizarDetalle(id: Long) {
        val perfil = perfilDao.obtener() ?: return
        try {
            guardar(llamarServicio { api.obtener(id) }, perfil.id)
        } catch (e: ErrorRemoto) {
            if (e.noExiste) sincronizacionDao.borrarSolicitud(id) else throw e
        }
    }

    // #CRUD crear: POST al servicio y guardar local
    override suspend fun crear(perfilId: Long, categoria: Categoria): Long {
        val perfil = perfilDao.obtener()
            ?: throw ErrorRemoto("Crea tu perfil antes de solicitar asistencia.")
        val creada = llamarServicio { api.crear(SolicitudPeticion(perfil.alias, categoria.name)) }
        guardar(creada, perfilId)
        return creada.id
    }

    // #CRUD actualizar: PATCH del estado al servicio
    override suspend fun cambiarEstado(id: Long, estado: EstadoSolicitud): Boolean {
        val perfil = perfilDao.obtener() ?: return false
        return try {
            val actualizada = llamarServicio {
                api.cambiarEstado(
                    id,
                    CambioEstadoPeticion(estado.name, "Estado cambiado a ${estado.etiqueta}")
                )
            }
            guardar(actualizada, perfil.id)
            true
        } catch (e: ErrorRemoto) {
            if (e.noExiste) {
                sincronizacionDao.borrarSolicitud(id)
                false
            } else {
                throw e
            }
        }
    }

    // #CRUD leer para editar: GET al servicio (ahi esta el alias)
    override suspend fun obtenerParaEditar(id: Long): DatosSolicitud? {
        val dto = try {
            llamarServicio { api.obtener(id) }
        } catch (e: ErrorRemoto) {
            if (!e.noExiste) throw e
            sincronizacionDao.borrarSolicitud(id)
            return null
        }
        val perfil = perfilDao.obtener() ?: return null
        val entidad = dto.aEntidad(perfil.id)
            ?: throw ErrorRemoto("El servicio devolvió una categoría o estado desconocido.")
        sincronizacionDao.guardarSolicitudCompleta(entidad, dto.historialEntidades())
        return DatosSolicitud(dto.alias, entidad.categoria, entidad.estado)
    }

    // #CRUD editar: PUT al servicio (solo PENDIENTE; el servicio lo valida)
    override suspend fun actualizar(id: Long, alias: String, categoria: Categoria): Boolean {
        val perfil = perfilDao.obtener() ?: return false
        return try {
            guardar(llamarServicio { api.actualizar(id, SolicitudPeticion(alias, categoria.name)) }, perfil.id)
            true
        } catch (e: ErrorRemoto) {
            if (!e.noExiste) throw e
            sincronizacionDao.borrarSolicitud(id)
            false
        }
    }

    // #CRUD eliminar: DELETE al servicio
    override suspend fun eliminar(id: Long): Boolean {
        try {
            llamarServicio { api.eliminar(id) }
        } catch (e: ErrorRemoto) {
            // Si el servicio ya no la tenía, igual hay que quitarla de la copia local.
            if (!e.noExiste) throw e
        }
        return sincronizacionDao.borrarSolicitud(id) > 0
    }

    private suspend fun guardar(dto: SolicitudDto, perfilId: Long) {
        val entidad = dto.aEntidad(perfilId)
            ?: throw ErrorRemoto("El servicio devolvió una categoría o estado desconocido.")
        sincronizacionDao.guardarSolicitudCompleta(entidad, dto.historialEntidades())
    }
}
