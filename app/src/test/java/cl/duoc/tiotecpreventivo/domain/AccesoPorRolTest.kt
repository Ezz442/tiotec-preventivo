package cl.duoc.tiotecpreventivo.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// #pruebas de los permisos por rol
/** TT-38: qué permiso exige cada pantalla y cómo se consulta en la sesión. */
class AccesoPorRolTest {

    private fun sesion(rol: RolUsuario, vararg permisos: Permiso) =
        Sesion(1, "Ana", "ana@tiotec.cl", rol, permisos.toSet())

    @Test
    fun gestionDeUsuariosExigeElPermisoDeAdministracion() {
        assertEquals(Permiso.GESTIONAR_USUARIOS, AccesoPorRol.permisoRequerido("usuarios"))
    }

    @Test
    fun lasPantallasDeEvaluacionExigenEvaluarDispositivos() {
        listOf("acciones", "dispositivos", "evaluacion/{dispositivoId}", "historial").forEach { ruta ->
            assertEquals(ruta, Permiso.EVALUAR_DISPOSITIVOS, AccesoPorRol.permisoRequerido(ruta))
        }
    }

    @Test
    fun perfilCuentaYAjustesLosVeTodosLosRoles() {
        listOf("perfil", "cuenta", "ajustes", "inicio", "aprende", null).forEach { ruta ->
            assertNull(ruta, AccesoPorRol.permisoRequerido(ruta))
        }
    }

    @Test
    fun permiteConsultaLosPermisosDeLaSesion() {
        val usuario = sesion(RolUsuario.USUARIO, Permiso.EVALUAR_DISPOSITIVOS, Permiso.CREAR_SOLICITUDES)
        val admin = sesion(RolUsuario.ADMINISTRADOR, *Permiso.entries.toTypedArray())

        assertTrue(usuario.permite(Permiso.CREAR_SOLICITUDES))
        assertFalse(usuario.permite(Permiso.ATENDER_SOLICITUDES))
        assertFalse(usuario.permite(Permiso.GESTIONAR_USUARIOS))
        assertTrue(admin.permite(Permiso.GESTIONAR_USUARIOS))
    }

    @Test
    fun sinSesionSePermiteTodoParaNoEsconderPantallasEnPreviews() {
        val sinSesion: Sesion? = null
        assertTrue(sinSesion.permite(Permiso.GESTIONAR_USUARIOS))
    }

    @Test
    fun cadaPermisoTieneUnaDescripcionParaMostrar() {
        Permiso.entries.forEach { assertTrue(it.name, it.descripcion.isNotBlank()) }
    }

    @Test
    fun laGestionDeContenidosExigeSuPermiso() {
        assertEquals(
            Permiso.GESTIONAR_CONTENIDOS,
            AccesoPorRol.permisoRequerido(AccesoPorRol.RUTA_GESTION_CONTENIDOS)
        )
    }
}
