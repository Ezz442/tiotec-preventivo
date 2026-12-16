package cl.duoc.tiotecpreventivo.viewmodel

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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

// #pruebas del ViewModel de inicio de sesion
/** TT-36: errores por campo, errores del servicio y sesión abierta al iniciar sesión. */
@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val api = UsuariosApiFalsa()
    private val almacen = AlmacenSesionFalso()

    @Before
    fun antes() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun despues() = Dispatchers.resetMain()

    private fun crear() = LoginViewModel(AuthRepository(api, almacen))

    @Test
    fun camposVaciosMuestranErroresYNoLlamanAlServicio() {
        val vm = crear()

        vm.iniciarSesion()

        assertEquals("Ingresa tu correo.", vm.uiState.value.errorCorreo)
        assertEquals("Ingresa tu contraseña.", vm.uiState.value.errorContrasena)
        assertEquals(0, api.llamadas)
    }

    @Test
    fun correoMalEscritoNoLlegaAlServicio() {
        val vm = crear()
        vm.onCorreoChange("ana")
        vm.onContrasenaChange("Clave1234")

        vm.iniciarSesion()

        assertEquals(ValidadorCorreo.MENSAJE, vm.uiState.value.errorCorreo)
        assertEquals(0, api.llamadas)
    }

    @Test
    fun escribirEnUnCampoBorraSuError() {
        val vm = crear()
        vm.iniciarSesion()

        vm.onCorreoChange("a")

        assertNull(vm.uiState.value.errorCorreo)
        assertNotNull(vm.uiState.value.errorContrasena)
    }

    @Test
    fun loginCorrectoAbreLaSesionYLimpiaElFormulario() {
        val vm = crear()
        vm.onCorreoChange(" Ana@TioTec.cl ")
        vm.onContrasenaChange("Clave1234")

        vm.iniciarSesion()

        assertEquals("ana@tiotec.cl", api.ultimoLogin?.correo)
        assertNotNull(almacen.actual.value)
        assertEquals("", vm.uiState.value.contrasena)
        assertFalse(vm.uiState.value.enviando)
    }

    @Test
    fun credencialesIncorrectasMuestranElMensajeDelServicio() {
        api.respuesta = { throw errorHttp(401, "Correo o contrasena incorrectos.") }
        val vm = crear()
        vm.onCorreoChange("ana@tiotec.cl")
        vm.onContrasenaChange("mala1234")

        vm.iniciarSesion()

        assertEquals("Correo o contrasena incorrectos.", vm.uiState.value.errorGeneral)
        assertNull(almacen.actual.value)
        assertFalse(vm.uiState.value.enviando)
    }

    @Test
    fun sinConexionMuestraElMensajeDeConexion() {
        api.respuesta = { throw java.io.IOException("apagado") }
        val vm = crear()
        vm.onCorreoChange("ana@tiotec.cl")
        vm.onContrasenaChange("Clave1234")

        vm.iniciarSesion()

        assertEquals(
            cl.duoc.tiotecpreventivo.data.remote.MENSAJE_SIN_CONEXION,
            vm.uiState.value.errorGeneral
        )
    }

    /** Mensaje de correo inválido, para no repetir el texto en las pruebas. */
    private object ValidadorCorreo {
        const val MENSAJE = cl.duoc.tiotecpreventivo.domain.ValidadorFormularios.CORREO_INVALIDO
    }
}
