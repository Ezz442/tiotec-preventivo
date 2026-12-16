package cl.duoc.tiotecpreventivo.repository

import cl.duoc.tiotecpreventivo.data.local.dao.DispositivoDao
import cl.duoc.tiotecpreventivo.data.local.entity.DispositivoEntity
import cl.duoc.tiotecpreventivo.data.local.entity.SistemaOperativo
import kotlinx.coroutines.flow.Flow

/**
 * Implementación local de [DispositivoRepository]: trabaja solo con Room.
 * Es la clase base de [DispositivoRepositorySincronizado], que agrega el microservicio (TT-41).
 */
open class DispositivoRepositoryLocal(
    protected val dao: DispositivoDao,
    protected val reloj: () -> Long = System::currentTimeMillis
) : DispositivoRepository {

    override fun observarActivos(): Flow<List<DispositivoEntity>> = dao.observarActivos()

    override fun observar(id: Long): Flow<DispositivoEntity?> = dao.observar(id)

    /** Incluye archivados. Lo usa el filtro del historial para mostrar el nombre actual (TT-14). */
    override fun observarTodos(): Flow<List<DispositivoEntity>> = dao.observarTodos()

    override suspend fun obtener(id: Long): DispositivoEntity? = dao.obtener(id)

    /** Para la validación "nombre no repetido entre activos". `excluirId` = id en edición, 0 al crear. */
    override suspend fun existeNombreActivo(nombre: String, excluirId: Long): Boolean =
        dao.existeNombreActivo(nombre, excluirId)

    /** Crea un dispositivo y devuelve su id. */
    override suspend fun crear(
        perfilId: Long,
        nombre: String,
        sistemaOperativo: SistemaOperativo,
        imagenRuta: String?
    ): Long {
        val ahora = reloj()
        return dao.insertar(
            DispositivoEntity(
                perfilId = perfilId,
                nombre = nombre.trim(),
                sistemaOperativo = sistemaOperativo,
                imagenRuta = imagenRuta,
                creadoEn = ahora,
                actualizadoEn = ahora
            )
        )
    }

    /** Edita nombre y sistema operativo. Las evaluaciones anteriores conservan su copia. */
    override suspend fun actualizar(id: Long, nombre: String, sistemaOperativo: SistemaOperativo): Boolean {
        val actual = dao.obtener(id) ?: return false
        dao.actualizar(
            actual.copy(
                nombre = nombre.trim(),
                sistemaOperativo = sistemaOperativo,
                actualizadoEn = reloj()
            )
        )
        return true
    }

    /** Guarda o quita (null) la ruta de la imagen. El archivo lo maneja TT-18/19. */
    override suspend fun actualizarImagen(id: Long, ruta: String?) =
        dao.actualizarImagen(id, ruta, reloj())

    /**
     * Regla de TT-04 (4.2): sin evaluaciones se borra; con evaluaciones se archiva
     * para que el historial siga visible.
     */
    override suspend fun eliminar(id: Long): ResultadoEliminacion {
        val dispositivo = dao.obtener(id) ?: return ResultadoEliminacion.NoEncontrado
        val archivado = dao.eliminarOArchivar(id, reloj())
        return if (archivado) {
            ResultadoEliminacion.Archivado
        } else {
            ResultadoEliminacion.Eliminado(dispositivo.imagenRuta)
        }
    }

    /** Trae la lista del servicio y actualiza la copia local. Sin servicio no hace nada. */
    override suspend fun sincronizar() {}
}
