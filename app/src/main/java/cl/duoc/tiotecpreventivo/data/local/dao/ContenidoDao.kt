package cl.duoc.tiotecpreventivo.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import cl.duoc.tiotecpreventivo.data.local.entity.ContenidoEntity
import kotlinx.coroutines.flow.Flow

// #consultas de los contenidos del administrador (TT-39)
@Dao
interface ContenidoDao {

    @Query("SELECT * FROM contenido ORDER BY id")
    fun observarTodos(): Flow<List<ContenidoEntity>>

    @Insert
    suspend fun insertar(contenido: ContenidoEntity): Long

    @Update
    suspend fun actualizar(contenido: ContenidoEntity): Int

    @Query("DELETE FROM contenido WHERE id = :id")
    suspend fun eliminar(id: Long): Int
}
