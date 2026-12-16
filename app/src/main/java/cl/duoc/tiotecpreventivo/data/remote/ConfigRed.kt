package cl.duoc.tiotecpreventivo.data.remote

import cl.duoc.tiotecpreventivo.BuildConfig

/**
 * Direcciones de los microservicios propios (TT-28) y tiempos de espera (TT-29).
 *
 * TT-42: las URLs ya no están escritas aquí; vienen de BuildConfig y se definen en
 * `app/build.gradle.kts` según el entorno:
 * - Emulador de Android Studio (por defecto): `10.0.2.2` es el computador donde corren los servicios.
 * - Teléfono físico o computador del laboratorio: agregar `tiotec.host=<IP del computador>` en
 *   `local.properties` (por ejemplo `tiotec.host=192.168.1.50`) y volver a compilar.
 * - Cada URL termina en `/`, como exige Retrofit.
 */
object ConfigRed {
    // #url del microservicio solicitudes
    val URL_SOLICITUDES: String = BuildConfig.URL_SOLICITUDES
    // #url del microservicio dispositivos
    val URL_DISPOSITIVOS: String = BuildConfig.URL_DISPOSITIVOS
    // #url del microservicio usuarios (login y roles)
    val URL_USUARIOS: String = BuildConfig.URL_USUARIOS

    // #tiempo maximo de espera de la red
    const val TIEMPO_ESPERA_SEGUNDOS = 10L

    // #url de la api externa (JSONPlaceholder)
    /** TT-30: API publica externa (JSONPlaceholder). Es HTTPS, no necesita configuración por entorno. */
    const val URL_API_EXTERNA = "https://jsonplaceholder.typicode.com/"
}
