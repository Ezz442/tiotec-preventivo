package cl.duoc.tiotecpreventivo.domain

import cl.duoc.tiotecpreventivo.data.catalogo.Categoria
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** TT-39: respuesta obligatoria y formulario de contenidos en el validador común. */
class ValidadorContenidoTest {

    @Test
    fun laRespuestaEsObligatoria() {
        assertNull(ValidadorFormularios.validarRespuesta(true))
        assertEquals(ValidadorFormularios.RESPUESTA_VACIA, ValidadorFormularios.validarRespuesta(false))
        assertEquals(
            ValidadorFormularios.RESPUESTA_PENDIENTE,
            ValidadorFormularios.validarRespuestaAntesDeRevisar(false)
        )
    }

    @Test
    fun formularioVacioMarcaTodosLosCampos() {
        val resultado = ValidadorFormularios.validarContenido(null, " ", "", "")

        assertEquals(ValidadorFormularios.CATEGORIA_VACIA, resultado.errorCategoria)
        assertEquals(ValidadorFormularios.TITULO_VACIO, resultado.errorTitulo)
        assertEquals(ValidadorFormularios.RESUMEN_VACIO, resultado.errorResumen)
        assertEquals(ValidadorFormularios.CUERPO_VACIO, resultado.errorCuerpo)
    }

    @Test
    fun rechazaTextosFueraDeRango() {
        val resultado = ValidadorFormularios.validarContenido(
            Categoria.RESPALDOS, "ab", "corto", "x".repeat(1001)
        )

        assertEquals(ValidadorFormularios.TITULO_LARGO, resultado.errorTitulo)
        assertEquals(ValidadorFormularios.RESUMEN_LARGO, resultado.errorResumen)
        assertEquals(ValidadorFormularios.CUERPO_LARGO, resultado.errorCuerpo)
    }

    @Test
    fun aceptaYLimpiaUnContenidoCorrecto() {
        val resultado = ValidadorFormularios.validarContenido(
            Categoria.RESPALDOS, "  Copia   semanal ", "Guarda una copia cada semana.",
            "  Paso uno.\nPaso dos: revisa la copia.  "
        )

        assertTrue(resultado.valida)
        assertEquals("Copia semanal", resultado.tituloLimpio)
        assertEquals("Paso uno.\nPaso dos: revisa la copia.", resultado.cuerpoLimpio)
    }
}
