package cl.duoc.tiotecpreventivo.viewmodel

import cl.duoc.tiotecpreventivo.data.remote.MENSAJE_SIN_CONEXION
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

// #pruebas del ViewModel de recuperacion de contrasena
/** TT-37: pasos de la recuperación, validaciones y errores del servicio. */
@OptIn(ExperimentalCoroutinesApi::class)
class RecuperacionViewModelTest {

    private val api = UsuariosApiFalsa()
    private val almacen = AlmacenSesionFalso()

    @Before
    fun antes() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun despues() = Dispatchers.resetMain()

    private fun crear() = RecuperacionViewModel(AuthRepository(api, almacen))

    @Test
    fun empiezaPidiendoElCodigo() {
        assertEquals(PasoRecuperacion.PEDIR_CODIGO, crear().uiState.value.paso)
    }

    @Test
    fun sinCorreoNoLlamaAlServicio() {
        val vm = crear()

        vm.pedirCodigo()

        assertEquals(ValidadorFormularios.CORREO_VACIO, vm.uiState.value.errorCorreo)
        assertEquals(0, api.llamadas)
    }

    @Test
    fun pedirElCodigoPasaAlSegundoPasoYMuestraElCodigoDeDemostracion() {
        val vm = crear()
        vm.onCorreoChange("Ana@tiotec.cl")

        vm.pedirCodigo()

        val estado = vm.uiState.value
        assertEquals(PasoRecuperacion.INGRESAR_CODIGO, estado.paso)
        assertEquals("123456", estado.codigoDemo)
        assertNotNull(estado.aviso)
        assertEquals("ana@tiotec.cl", api.ultimaRecuperacion?.correo)
        assertFalse(estado.enviando)
    }

    @Test
    fun siLaCuentaNoExisteIgualPasaAlSegundoPasoSinCodigo() {
        api.respuestaRecuperacion = {
            cl.duoc.tiotecpreventivo.data.remote.model.RecuperacionRespuesta("Si la cuenta existe, te enviamos un código.", null)
        }
        val vm = crear()
        vm.onCorreoChange("nadie@tiotec.cl")

        vm.pedirCodigo()

        assertEquals(PasoRecuperacion.INGRESAR_CODIGO, vm.uiState.value.paso)
        assertNull(vm.uiState.value.codigoDemo)
    }

    @Test
    fun elCampoDelCodigoSoloAceptaSeisDigitos() {
        val vm = crear()

        vm.onCodigoChange("12ab34567890")

        assertEquals("123456", vm.uiState.value.codigo)
    }

    private fun llegarAlSegundoPaso(): RecuperacionViewModel {
        val vm = crear()
        vm.onCorreoChange("ana@tiotec.cl")
        vm.pedirCodigo()
        return vm
    }

    @Test
    fun confirmarConDatosMalosMuestraErroresPorCampoYNoLlamaAlServicio() {
        val vm = llegarAlSegundoPaso()
        val llamadasAntes = api.llamadas

        vm.onCodigoChange("123")
        vm.onNuevaChange("corta")
        vm.onRepetirChange("otra")
        vm.confirmar()

        val estado = vm.uiState.value
        assertEquals(ValidadorFormularios.CODIGO_INVALIDO, estado.errorCodigo)
        assertEquals(ValidadorFormularios.CONTRASENA_CORTA, estado.errorNueva)
        assertEquals(ValidadorFormularios.REPETIR_DISTINTA, estado.errorRepetir)
        assertEquals(llamadasAntes, api.llamadas)
    }

    @Test
    fun confirmarBienTerminaYLimpiaLasClaves() {
        val vm = llegarAlSegundoPaso()
        vm.onCodigoChange("123456")
        vm.onNuevaChange("Nueva5678")
        vm.onRepetirChange("Nueva5678")

        vm.confirmar()

        val estado = vm.uiState.value
        assertEquals(PasoRecuperacion.LISTO, estado.paso)
        assertEquals("", estado.nueva)
        assertEquals("", estado.repetir)
        assertEquals("Nueva5678", api.ultimaConfirmacion?.nueva)
        assertNull(almacen.actual.value)
    }

    @Test
    fun unCodigoVencidoMuestraElMensajeDelServicioYSeQuedaEnElPaso() {
        api.falloConfirmacion = errorHttp(400, "Codigo invalido o vencido.")
        val vm = llegarAlSegundoPaso()
        vm.onCodigoChange("000000")
        vm.onNuevaChange("Nueva5678")
        vm.onRepetirChange("Nueva5678")

        vm.confirmar()

        assertEquals(PasoRecuperacion.INGRESAR_CODIGO, vm.uiState.value.paso)
        assertEquals("Codigo invalido o vencido.", vm.uiState.value.errorGeneral)
    }

    @Test
    fun sinConexionAlPedirElCodigoMuestraElMensajeDeConexion() {
        api.respuestaRecuperacion = { throw java.io.IOException("apagado") }
        val vm = crear()
        vm.onCorreoChange("ana@tiotec.cl")

        vm.pedirCodigo()

        assertEquals(PasoRecuperacion.PEDIR_CODIGO, vm.uiState.value.paso)
        assertEquals(MENSAJE_SIN_CONEXION, vm.uiState.value.errorGeneral)
    }

    @Test
    fun pedirOtroCodigoVuelveAlPrimerPaso() {
        val vm = llegarAlSegundoPaso()
        vm.onCodigoChange("123456")

        vm.volverAPedirCodigo()

        val estado = vm.uiState.value
        assertEquals(PasoRecuperacion.PEDIR_CODIGO, estado.paso)
        assertEquals("", estado.codigo)
        assertNull(estado.codigoDemo)
        assertEquals("ana@tiotec.cl", estado.correo)
    }

    @Test
    fun reiniciarDejaElFormularioComoNuevo() {
        val vm = llegarAlSegundoPaso()

        vm.reiniciar()

        assertEquals(RecuperacionUiState(), vm.uiState.value)
    }
}
