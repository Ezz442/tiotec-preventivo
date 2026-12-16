package cl.duoc.tiotecpreventivo.viewmodel

import cl.duoc.tiotecpreventivo.domain.RolUsuario
import cl.duoc.tiotecpreventivo.repository.AlmacenSesionFalso
import cl.duoc.tiotecpreventivo.repository.AuthRepository
import cl.duoc.tiotecpreventivo.repository.UsuariosApiFalsa
import cl.duoc.tiotecpreventivo.repository.errorHttp
import cl.duoc.tiotecpreventivo.repository.usuarioDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

// #pruebas del ViewModel de registro
/** TT-36: errores por campo, correo repetido y cuenta creada con sesión abierta. */
@OptIn(ExperimentalCoroutinesApi::class)
class RegistroViewModelTest {

    private val api = UsuariosApiFalsa()
    private val almacen = AlmacenSesionFalso()

    @Before
    fun antes() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun despues() = Dispatchers.resetMain()

    private fun crear() = RegistroViewModel(AuthRepository(api, almacen))

    private fun RegistroViewModel.llenar(
        nombre: String = "Ana Perez",
        correo: String = "ana@tiotec.cl",
        contrasena: String = "Clave1234",
        repetir: String = "Clave1234"
    ) {
        onNombreChange(nombre)
        onCorreoChange(correo)
        onContrasenaChange(contrasena)
        onRepetirChange(repetir)
    }

    @Test
    fun formularioVacioMuestraUnErrorPorCampoYNoLlamaAlServicio() {
        val vm = crear()

        vm.registrar()

        val estado = vm.uiState.value
        assertNotNull(estado.errorNombre)
        assertNotNull(estado.errorCorreo)
        assertNotNull(estado.errorContrasena)
        assertNotNull(estado.errorRepetir)
        assertEquals(0, api.llamadas)
    }

    @Test
    fun contrasenasDistintasMuestranErrorEnRepetir() {
        val vm = crear()
        vm.llenar(repetir = "Otra1234")

        vm.registrar()

        assertEquals("Las contraseñas no coinciden.", vm.uiState.value.errorRepetir)
        assertNull(vm.uiState.value.errorContrasena)
        assertEquals(0, api.llamadas)
    }

    @Test
    fun registroCorrectoEnviaDatosLimpiosYAbreLaSesion() {
        api.respuesta = { usuarioDto(rol = "USUARIO", permisos = listOf("EVALUAR_DISPOSITIVOS")) }
        val vm = crear()
        vm.llenar(nombre = "  Ana   Perez ", correo = " ANA@tiotec.cl ")

        vm.registrar()

        assertEquals("Ana Perez", api.ultimoRegistro?.nombre)
        assertEquals("ana@tiotec.cl", api.ultimoRegistro?.correo)
        assertEquals(RolUsuario.USUARIO, almacen.actual.value?.rol)
        assertEquals("", vm.uiState.value.contrasena)
    }

    @Test
    fun correoRepetidoMuestraElMensajeDelServicio() {
        api.respuesta = { throw errorHttp(409, "Ya existe una cuenta con ese correo.") }
        val vm = crear()
        vm.llenar()

        vm.registrar()

        assertEquals("Ya existe una cuenta con ese correo.", vm.uiState.value.errorGeneral)
        assertNull(almacen.actual.value)
        assertEquals(false, vm.uiState.value.enviando)
    }
}
