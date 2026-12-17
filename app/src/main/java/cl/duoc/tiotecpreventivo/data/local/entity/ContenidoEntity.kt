package cl.duoc.tiotecpreventivo.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import cl.duoc.tiotecpreventivo.data.catalogo.Categoria

/** TT-39: contenido educativo creado por el administrador. El catálogo fijo sigue en el código. */
@Entity(tableName = "contenido")
data class ContenidoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoria: Categoria,
    val titulo: String,
    val resumen: String,
    val cuerpo: String
)
