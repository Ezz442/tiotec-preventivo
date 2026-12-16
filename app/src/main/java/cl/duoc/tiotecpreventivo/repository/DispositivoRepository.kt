package cl.duoc.tiotecpreventivo.repository

import cl.duoc.tiotecpreventivo.data.local.entity.DispositivoEntity
import cl.duoc.tiotecpreventivo.data.local.entity.SistemaOperativo
import kotlinx.coroutines.flow.Flow

/** Resultado de [DispositivoRepository.eliminar]; la pantalla elige el mensaje según el caso. */
sealed interface ResultadoEliminacion {
    /** Se borró el registro. Si tenía imagen, su ruta se entrega para borrar el archivo (TT-18/19). */
    data class Eliminado(val imagenRuta: String?) : ResultadoEliminacion

    /** Tenía evaluaciones: se ocultó de la lista y su historial se conserva. */
    data object Archivado : ResultadoEliminacion

    data object NoEncontrado : ResultadoEliminacion
}

// #contrato del repositorio de dispositivos
/**
 * TT-41: lo que la app puede hacer con los dispositivos. Los ViewModels dependen de esta interfaz y
 * [cl.duoc.tiotecpreventivo.data.AppContainer] decide qué implementación entrega.
 */
interface DispositivoRepository {

    fun observarActivos(): Flow<List<DispositivoEntity>>

    fun observar(id: Long): Flow<DispositivoEntity?>

    /** Incluye archivados. Lo usa el filtro del historial para mostrar el nombre actual (TT-14). */
    fun observarTodos(): Flow<List<DispositivoEntity>>

    suspend fun obtener(id: Long): DispositivoEntity?

    /** Para la validación "nombre no repetido entre activos". `excluirId` = id en edición, 0 al crear. */
    suspend fun existeNombreActivo(nombre: String, excluirId: Long = 0): Boolean

    /** Crea un dispositivo y devuelve su id. */
    suspend fun crear(
        perfilId: Long,
        nombre: String,
        sistemaOperativo: SistemaOperativo,
        imagenRuta: String? = null
    ): Long

    /** Edita nombre y sistema operativo. Las evaluaciones anteriores conservan su copia. */
    suspend fun actualizar(id: Long, nombre: String, sistemaOperativo: SistemaOperativo): Boolean

    /** Guarda o quita (null) la ruta de la imagen. El archivo lo maneja TT-18/19. */
    suspend fun actualizarImagen(id: Long, ruta: String?)

    /**
     * Regla de TT-04 (4.2): sin evaluaciones se borra; con evaluaciones se archiva
     * para que el historial siga visible.
     */
    suspend fun eliminar(id: Long): ResultadoEliminacion

    /** Trae la lista del servicio y actualiza la copia local. Sin servicio no hace nada. */
    suspend fun sincronizar()
}
