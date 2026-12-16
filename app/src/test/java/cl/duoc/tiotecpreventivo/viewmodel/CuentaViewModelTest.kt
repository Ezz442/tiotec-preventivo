package cl.duoc.tiotecpreventivo.viewmodel

import cl.duoc.tiotecpreventivo.data.remote.MENSAJE_SIN_CONEXION
import cl.duoc.tiotecpreventivo.domain.Permiso
import cl.duoc.tiotecpreventivo.domain.RolUsuario
import cl.duoc.tiotecpreventivo.domain.Sesion
import cl.duoc.tiotecpreventivo.domain.ValidadorFormularios
import cl.duoc.tiotecpreventivo.repository.AlmacenSesionFalso
import cl.duoc.tiotecpreventivo.repository.AuthRepository
import cl.duoc.tiotecpreventivo.repository.UsuariosApiFalsa
import cl.duoc.tiotecpreventivo.repository.errorHttp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

// #pruebas del ViewModel de "Mi cuenta"
/** TT-37: editar nombre y correo, y cambiar la contraseña. */
@OptIn(ExperimentalCoroutinesApi::class)
class CuentaViewModelTest {

    private val sesion = Sesion(
        usuarioId = 7, nombre = "Ana Perez", correo = "ana@tiotec.cl",
        rol = RolUsuario.TECNICO, permisos = setOf(Permiso.EVALUAR_DISPOSITIVOS)
    )
    private val api = UsuariosApiFalsa()
    private val almacen = AlmacenSesionFalso(sesion)

    @Before
    fun antes() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun despues() = Dispatchers.resetMain()

    private fun crear() = CuentaViewModel(AuthRepository(api, almacen), sesion)

    @Test
    fun empiezaConLosDatosDeLaSesion() {
        val estado = crear().uiState.value

        assertEquals("Ana Perez", estado.nombre)
        assertEquals("ana@tiotec.cl", estado.correo)
    }

    @Test
    fun datosInvalidosMuestranErroresYNoLlamanAlServicio() {
        val vm = crear()
        vm.onNombreChange("")
        vm.onCorreoChange("sin-arroba")

        vm.guardarDatos()

        assertEquals(ValidadorFormularios.NOMBRE_USUARIO_VACIO, vm.uiState.value.errorNombre)
        assertEquals(ValidadorFormularios.CORREO_INVALIDO, vm.uiState.value.errorCorreo)
        assertEquals(0, api.llamadas)
    }

    @Test
    fun sinCambiosAvisaYNoLlamaAlServicio() {
        val vm = crear()

        vm.guardarDatos()

        assertEquals("No hay cambios que guardar.", vm.uiState.value.mensaje)
        assertEquals(0, api.llamadas)
    }

    @Test
    fun guardarDatosActualizaLaSesionYAvisa() {
        val vm = crear()
        vm.onNombreChange("  Ana   Maria ")

        vm.guardarDatos()

        assertEquals("Datos actualizados.", vm.uiState.value.mensaje)
        assertEquals("Ana Maria", almacen.actual.value?.nombre)
        assertEquals(7L, api.actorDelPerfil)
        assertFalse(vm.uiState.value.guardandoDatos)
    }

    @Test
    fun despuesDeGuardarUnSegundoGuardadoSinCambiosNoLlamaDeNuevo() {
        val vm = crear()
        vm.onNombreChange("Ana Maria")
        vm.guardarDatos()
        val llamadas = api.llamadas

        vm.guardarDatos()

        assertEquals(llamadas, api.llamadas)
    }

    @Test
    fun uncorreoRepetidoMuestraElErrorDelServicio() {
        api.falloPerfil = errorHttp(409, "Ya existe una cuenta con ese correo.")
        val vm = crear()
        vm.onCorreoChange("otra@tiotec.cl")

        vm.guardarDatos()

        assertEquals("Ya existe una cuenta con ese correo.", vm.uiState.value.errorDatos)
        assertEquals("ana@tiotec.cl", almacen.actual.value?.correo)
    }

    @Test
    fun cambiarContrasenaConCamposMalosMuestraErrores() {
        val vm = crear()
        vm.onNuevaChange("corta")

        vm.cambiarContrasena()

        val estado = vm.uiState.value
        assertEquals(ValidadorFormularios.ACTUAL_VACIA, estado.errorActual)
        assertEquals(ValidadorFormularios.CONTRASENA_CORTA, estado.errorNueva)
        assertEquals(ValidadorFormularios.REPETIR_VACIO, estado.errorRepetir)
        assertNull(api.ultimoCambioContrasena)
    }

    @Test
    fun cambiarContrasenaBienLimpiaLosCamposYAvisa() {
        val vm = crear()
        vm.onActualChange("Clave1234")
        vm.onNuevaChange("Nueva5678")
        vm.onRepetirChange("Nueva5678")

        vm.cambiarContrasena()

        val estado = vm.uiState.value
        assertEquals("Contraseña actualizada.", estado.mensaje)
        assertEquals("", estado.actual)
        assertEquals("", estado.nueva)
        assertEquals("", estado.repetir)
        assertEquals("Clave1234", api.ultimoCambioContrasena?.actual)
    }

    @Test
    fun laContrasenaActualIncorrectaMuestraElMensajeDelServicio() {
        api.falloCambioContrasena = errorHttp(400, "La contrasena actual no es correcta.")
        val vm = crear()
        vm.onActualChange("mala1234")
        vm.onNuevaChange("Nueva5678")
        vm.onRepetirChange("Nueva5678")

        vm.cambiarContrasena()

        assertEquals("La contrasena actual no es correcta.", vm.uiState.value.errorContrasena)
        assertEquals("Nueva5678", vm.uiState.value.nueva)
    }

    @Test
    fun sinConexionAlCambiarLaContrasenaMuestraElMensajeDeConexion() {
        api.falloCambioContrasena = java.io.IOException("apagado")
        val vm = crear()
        vm.onActualChange("Clave1234")
        vm.onNuevaChange("Nueva5678")
        vm.onRepetirChange("Nueva5678")

        vm.cambiarContrasena()

        assertEquals(MENSAJE_SIN_CONEXION, vm.uiState.value.errorContrasena)
    }

    @Test
    fun consumirElMensajeLoBorra() {
        val vm = crear()
        vm.guardarDatos()

        vm.consumirMensaje()

        assertNull(vm.uiState.value.mensaje)
    }
}
