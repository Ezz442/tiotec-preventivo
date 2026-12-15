package cl.duoc.tiotecpreventivo.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// #pruebas de las validaciones de login y registro
/** TT-36: las reglas de login y registro (iguales a las de usuarios-service). */
class ValidadorAuthTest {

    @Test
    fun loginVacioPideCorreoYContrasena() {
        val v = ValidadorFormularios.validarLogin("", "")

        assertFalse(v.valida)
        assertEquals(ValidadorFormularios.CORREO_VACIO, v.errorCorreo)
        assertEquals(ValidadorFormularios.CONTRASENA_VACIA, v.errorContrasena)
    }

    @Test
    fun loginNormalizaElCorreoYAceptaDatosValidos() {
        val v = ValidadorFormularios.validarLogin("  Ana@TioTec.CL ", "cualquiera")

        assertTrue(v.valida)
        assertEquals("ana@tiotec.cl", v.correoLimpio)
    }

    @Test
    fun correosSinFormatoSonInvalidos() {
        listOf("ana", "ana@", "@tiotec.cl", "ana@tiotec", "ana @tiotec.cl", "a@@b.cl").forEach {
            assertEquals(it, ValidadorFormularios.CORREO_INVALIDO, ValidadorFormularios.validarLogin(it, "x").errorCorreo)
        }
    }

    @Test
    fun correoDeMasDe80CaracteresEsInvalido() {
        val largo = "a".repeat(75) + "@tiotec.cl"

        assertEquals(ValidadorFormularios.CORREO_INVALIDO, ValidadorFormularios.validarLogin(largo, "x").errorCorreo)
    }

    @Test
    fun registroValidoNoTieneErrores() {
        val v = ValidadorFormularios.validarRegistro("  Ana   Perez ", "ANA@tiotec.cl", "Clave1234", "Clave1234")

        assertTrue(v.valida)
        assertEquals("Ana Perez", v.nombreLimpio)
        assertEquals("ana@tiotec.cl", v.correoLimpio)
    }

    @Test
    fun registroVacioMuestraUnErrorPorCampo() {
        val v = ValidadorFormularios.validarRegistro("", "", "", "")

        assertEquals(ValidadorFormularios.NOMBRE_USUARIO_VACIO, v.errorNombre)
        assertEquals(ValidadorFormularios.CORREO_VACIO, v.errorCorreo)
        assertEquals(ValidadorFormularios.CONTRASENA_VACIA, v.errorContrasena)
        assertEquals(ValidadorFormularios.REPETIR_VACIO, v.errorRepetir)
    }

    @Test
    fun nombreDeUnCaracterOMasDe40NoEsValido() {
        assertEquals(
            ValidadorFormularios.NOMBRE_USUARIO_LARGO,
            ValidadorFormularios.validarRegistro("A", "a@b.cl", "Clave1234", "Clave1234").errorNombre
        )
        assertEquals(
            ValidadorFormularios.NOMBRE_USUARIO_LARGO,
            ValidadorFormularios.validarRegistro("N".repeat(41), "a@b.cl", "Clave1234", "Clave1234").errorNombre
        )
        assertNull(ValidadorFormularios.validarRegistro("N".repeat(40), "a@b.cl", "Clave1234", "Clave1234").errorNombre)
    }

    @Test
    fun contrasenaCortaSoloLetrasOSoloNumerosNoEsValida() {
        assertEquals(ValidadorFormularios.CONTRASENA_CORTA, ValidadorFormularios.errorContrasenaNueva("Ab1"))
        assertEquals(ValidadorFormularios.CONTRASENA_CORTA, ValidadorFormularios.errorContrasenaNueva("A1".repeat(33)))
        assertEquals(ValidadorFormularios.CONTRASENA_DEBIL, ValidadorFormularios.errorContrasenaNueva("SoloLetras"))
        assertEquals(ValidadorFormularios.CONTRASENA_DEBIL, ValidadorFormularios.errorContrasenaNueva("12345678"))
        assertNull(ValidadorFormularios.errorContrasenaNueva("Clave1234"))
    }

    @Test
    fun repetirDebeSerIgualALaContrasena() {
        val v = ValidadorFormularios.validarRegistro("Ana", "a@b.cl", "Clave1234", "Clave12345")

        assertEquals(ValidadorFormularios.REPETIR_DISTINTA, v.errorRepetir)
        assertFalse(v.valida)
    }
}
