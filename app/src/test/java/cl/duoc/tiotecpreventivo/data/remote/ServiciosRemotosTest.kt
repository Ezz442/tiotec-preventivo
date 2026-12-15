package cl.duoc.tiotecpreventivo.data.remote

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

// #pruebas de la creacion de los clientes Retrofit
/** TT-31: los clientes Retrofit se crean sin salir a la red y las URLs son válidas para Retrofit. */
class ServiciosRemotosTest {

    private val servicios = ServiciosRemotos("http://localhost:8081/", "http://localhost:8082/", "http://localhost:8083/")

    @Test
    fun creaLosClientesDeLosDosMicroservicios() {
        assertNotNull(servicios.solicitudes)
        assertNotNull(servicios.dispositivos)
        assertNotNull(servicios.usuarios)
    }

    @Test
    fun cadaClienteSeCreaUnaSolaVez() {
        assertSame(servicios.solicitudes, servicios.solicitudes)
        assertSame(servicios.dispositivos, servicios.dispositivos)
        assertSame(servicios.usuarios, servicios.usuarios)
    }

    @Test
    fun crearApiSirveParaUnaApiExterna() {
        val api = servicios.crearApi("https://jsonplaceholder.typicode.com/", PostsApi::class.java)

        assertNotNull(api)
    }

    @Test
    fun lasUrlsBaseTerminanEnBarraComoExigeRetrofit() {
        listOf(ConfigRed.URL_SOLICITUDES, ConfigRed.URL_DISPOSITIVOS, ConfigRed.URL_USUARIOS, ConfigRed.URL_API_EXTERNA)
            .forEach { assertTrue("$it debe terminar en /", it.endsWith("/")) }
        assertTrue(ConfigRed.TIEMPO_ESPERA_SEGUNDOS > 0)
    }
}
