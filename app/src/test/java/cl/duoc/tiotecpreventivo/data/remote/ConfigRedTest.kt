package cl.duoc.tiotecpreventivo.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// #pruebas de las URLs por entorno
/** TT-42: las URLs de los tres microservicios salen de BuildConfig y son válidas para Retrofit. */
class ConfigRedTest {

    private val urls = listOf(ConfigRed.URL_SOLICITUDES, ConfigRed.URL_DISPOSITIVOS, ConfigRed.URL_USUARIOS)

    @Test
    fun cadaUrlEsHttpYTerminaEnBarra() {
        urls.forEach {
            assertTrue("$it debe empezar con http://", it.startsWith("http://"))
            assertTrue("$it debe terminar en /", it.endsWith("/"))
        }
    }

    @Test
    fun cadaServicioUsaSuPuerto() {
        assertTrue(ConfigRed.URL_SOLICITUDES.contains(":8081/"))
        assertTrue(ConfigRed.URL_DISPOSITIVOS.contains(":8082/"))
        assertTrue(ConfigRed.URL_USUARIOS.contains(":8083/"))
    }

    @Test
    fun losTresServiciosComparteLaMismaDireccion() {
        val hosts = urls.map { it.removePrefix("http://").substringBefore(":") }.toSet()

        assertEquals(1, hosts.size)
    }
}
