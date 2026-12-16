package cl.duoc.tiotecpreventivo.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// #pruebas de las validaciones de recuperacion y cuenta
/** TT-37: reglas de recuperar contraseña, editar la cuenta y cambiar la contraseña. */
class ValidadorCuentaTest {

    @Test
    fun recuperacionPideUnCorreoValidoYLoNormaliza() {
        assertEquals(ValidadorFormularios.CORREO_VACIO, ValidadorFormularios.validarRecuperacion("  ").errorCorreo)
        assertEquals(ValidadorFormularios.CORREO_INVALIDO, ValidadorFormularios.validarRecuperacion("ana").errorCorreo)

        val ok = ValidadorFormularios.validarRecuperacion("  Ana@TioTec.cl ")
        assertTrue(ok.valida)
        assertEquals("ana@tiotec.cl", ok.correoLimpio)
    }

    @Test
    fun elCodigoDebeTenerSeisDigitos() {
        fun error(codigo: String) =
            ValidadorFormularios.validarConfirmacion("ana@tiotec.cl", codigo, "Clave1234", "Clave1234").errorCodigo

        assertEquals(ValidadorFormularios.CODIGO_VACIO, error(""))
        assertEquals(ValidadorFormularios.CODIGO_INVALIDO, error("12345"))
        assertEquals(ValidadorFormularios.CODIGO_INVALIDO, error("1234567"))
        assertEquals(ValidadorFormularios.CODIGO_INVALIDO, error("12a456"))
        assertNull(error("123456"))
        assertNull(error(" 123456 "))
    }

    @Test
    fun laContrasenaNuevaDeLaRecuperacionSigueLasReglasDelRegistro() {
        val corta = ValidadorFormularios.validarConfirmacion("a@tiotec.cl", "123456", "abc1", "abc1")
        assertEquals(ValidadorFormularios.CONTRASENA_CORTA, corta.errorNueva)

        val sinNumero = ValidadorFormularios.validarConfirmacion("a@tiotec.cl", "123456", "SoloLetras", "SoloLetras")
        assertEquals(ValidadorFormularios.CONTRASENA_DEBIL, sinNumero.errorNueva)

        val distinta = ValidadorFormularios.validarConfirmacion("a@tiotec.cl", "123456", "Clave1234", "Clave12345")
        assertEquals(ValidadorFormularios.REPETIR_DISTINTA, distinta.errorRepetir)

        assertTrue(ValidadorFormularios.validarConfirmacion("a@tiotec.cl", "123456", "Clave1234", "Clave1234").valida)
    }

    @Test
    fun editarLaCuentaValidaNombreYCorreo() {
        assertEquals(ValidadorFormularios.NOMBRE_USUARIO_VACIO, ValidadorFormularios.validarEdicionCuenta(" ", "a@tiotec.cl").errorNombre)
        assertEquals(ValidadorFormularios.NOMBRE_USUARIO_LARGO, ValidadorFormularios.validarEdicionCuenta("A", "a@tiotec.cl").errorNombre)
        assertEquals(ValidadorFormularios.NOMBRE_USUARIO_LARGO, ValidadorFormularios.validarEdicionCuenta("x".repeat(41), "a@tiotec.cl").errorNombre)
        assertEquals(ValidadorFormularios.CORREO_INVALIDO, ValidadorFormularios.validarEdicionCuenta("Ana", "sin-arroba").errorCorreo)

        val ok = ValidadorFormularios.validarEdicionCuenta("  Ana   Perez ", " ANA@tiotec.cl ")
        assertTrue(ok.valida)
        assertEquals("Ana Perez", ok.nombreLimpio)
        assertEquals("ana@tiotec.cl", ok.correoLimpio)
    }

    @Test
    fun cambiarLaContrasenaPideLaActualYUnaNuevaDistinta() {
        val vacia = ValidadorFormularios.validarCambioContrasena("", "Clave1234", "Clave1234")
        assertEquals(ValidadorFormularios.ACTUAL_VACIA, vacia.errorActual)

        val igual = ValidadorFormularios.validarCambioContrasena("Clave1234", "Clave1234", "Clave1234")
        assertEquals(ValidadorFormularios.NUEVA_IGUAL_A_ACTUAL, igual.errorNueva)

        val debil = ValidadorFormularios.validarCambioContrasena("Clave1234", "corta", "corta")
        assertEquals(ValidadorFormularios.CONTRASENA_CORTA, debil.errorNueva)

        val distinta = ValidadorFormularios.validarCambioContrasena("Clave1234", "Nueva5678", "Nueva5679")
        assertEquals(ValidadorFormularios.REPETIR_DISTINTA, distinta.errorRepetir)

        assertFalse(ValidadorFormularios.validarCambioContrasena("", "", "").valida)
        assertTrue(ValidadorFormularios.validarCambioContrasena("Clave1234", "Nueva5678", "Nueva5678").valida)
    }
}
