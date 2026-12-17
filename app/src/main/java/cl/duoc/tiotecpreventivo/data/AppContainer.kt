package cl.duoc.tiotecpreventivo.data

import android.content.Context
import cl.duoc.tiotecpreventivo.data.catalogo.CatalogoRepositoryLocal
import cl.duoc.tiotecpreventivo.data.local.TioTecDatabase
import cl.duoc.tiotecpreventivo.data.preferences.preferenciasDataStore
import cl.duoc.tiotecpreventivo.data.preferences.sesionDataStore
import cl.duoc.tiotecpreventivo.repository.AccionRepository
import cl.duoc.tiotecpreventivo.repository.AuthRepository
import cl.duoc.tiotecpreventivo.repository.UsuariosAdminRepository
import cl.duoc.tiotecpreventivo.repository.SesionRepository
import cl.duoc.tiotecpreventivo.repository.CatalogoRepository
import cl.duoc.tiotecpreventivo.repository.ContenidoRepository
import cl.duoc.tiotecpreventivo.repository.DispositivoRepository
import cl.duoc.tiotecpreventivo.repository.EvaluacionRepository
import cl.duoc.tiotecpreventivo.data.imagenes.AlmacenImagenes
import cl.duoc.tiotecpreventivo.data.imagenes.AlmacenImagenesLocal
import cl.duoc.tiotecpreventivo.repository.GestorRecordatorios
import cl.duoc.tiotecpreventivo.notificaciones.ProgramadorWorkManager
import cl.duoc.tiotecpreventivo.repository.PerfilRepository
import cl.duoc.tiotecpreventivo.repository.PreferenciasRepository
import cl.duoc.tiotecpreventivo.repository.RecordatorioRepository
import cl.duoc.tiotecpreventivo.data.remote.ConfigRed
import cl.duoc.tiotecpreventivo.data.remote.PostsApi
import cl.duoc.tiotecpreventivo.data.remote.ServiciosRemotos
import cl.duoc.tiotecpreventivo.repository.PostsRepository
import cl.duoc.tiotecpreventivo.repository.DispositivoRepositorySincronizado
import cl.duoc.tiotecpreventivo.repository.SolicitudRepository
import cl.duoc.tiotecpreventivo.repository.SolicitudRepositorySincronizado

// #crea y entrega los repositorios a los ViewModels
/**
 * Crea una sola vez la base de datos y los repositorios. Los ViewModels los reciben
 * mediante su Factory; ningún Composable accede a Room directamente.
 *
 * Uso: `(context.applicationContext as TioTecApplication).contenedor.dispositivoRepository`
 */
class AppContainer(context: Context) {

    private val baseDeDatos: TioTecDatabase by lazy { TioTecDatabase.obtener(context) }

    val catalogoRepository: CatalogoRepository by lazy { CatalogoRepositoryLocal() }

    /** TT-39: contenidos que crea el administrador, guardados en Room. */
    val contenidoRepository: ContenidoRepository by lazy {
        ContenidoRepository(baseDeDatos.contenidoDao())
    }

    val perfilRepository: PerfilRepository by lazy {
        PerfilRepository(baseDeDatos.perfilDao())
    }

    // #clientes Retrofit de los microservicios
    /** TT-29: clientes Retrofit de los microservicios propios (solicitudes y dispositivos). */
    val serviciosRemotos: ServiciosRemotos by lazy { ServiciosRemotos() }

    /** TT-29: Room es la copia local; dispositivos-service guarda nombre y sistema operativo. */
    val dispositivoRepository: DispositivoRepository by lazy {
        DispositivoRepositorySincronizado(
            dao = baseDeDatos.dispositivoDao(),
            api = serviciosRemotos.dispositivos,
            sincronizacionDao = baseDeDatos.sincronizacionDao(),
            perfilDao = baseDeDatos.perfilDao()
        )
    }

    val evaluacionRepository: EvaluacionRepository by lazy {
        EvaluacionRepository(
            baseDeDatos.evaluacionDao(),
            baseDeDatos.dispositivoDao(),
            catalogoRepository
        )
    }

    val accionRepository: AccionRepository by lazy {
        AccionRepository(baseDeDatos.accionDao())
    }

    val recordatorioRepository: RecordatorioRepository by lazy {
        RecordatorioRepository(baseDeDatos.recordatorioDao())
    }

    /** TT-16: guarda el recordatorio en Room y programa su aviso con WorkManager. */
    val gestorRecordatorios: GestorRecordatorios by lazy {
        GestorRecordatorios(recordatorioRepository, ProgramadorWorkManager(context))
    }

    /** TT-18/19: fotos de dispositivos en el almacenamiento privado de la app. */
    val almacenImagenes: AlmacenImagenes by lazy { AlmacenImagenesLocal(context.filesDir) }

    /** TT-29: las solicitudes viven en solicitudes-service; Room guarda una copia con los mismos ids. */
    val solicitudRepository: SolicitudRepository by lazy {
        SolicitudRepositorySincronizado(
            dao = baseDeDatos.solicitudDao(),
            api = serviciosRemotos.solicitudes,
            sincronizacionDao = baseDeDatos.sincronizacionDao(),
            perfilDao = baseDeDatos.perfilDao()
        )
    }

    // #repositorio de la api externa
    /** TT-30: API externa (JSONPlaceholder) con Retrofit; solo lectura y en memoria, no usa Room. */
    val postsRepository: PostsRepository by lazy {
        PostsRepository(serviciosRemotos.crearApi(ConfigRed.URL_API_EXTERNA, PostsApi::class.java))
    }

    // #sesion y autenticacion (usuarios-service)
    /** TT-36: la sesión iniciada se guarda en su propio DataStore y se borra al cerrar sesión. */
    val sesionRepository: SesionRepository by lazy { SesionRepository(context.sesionDataStore) }

    /** TT-36: login y registro contra usuarios-service; deja la sesión guardada. */
    val authRepository: AuthRepository by lazy {
        AuthRepository(serviciosRemotos.usuarios, sesionRepository)
    }

    /** TT-38: gestión de usuarios (solo administrador) contra usuarios-service. */
    val usuariosAdminRepository: UsuariosAdminRepository by lazy {
        UsuariosAdminRepository(serviciosRemotos.usuarios)
    }

    /** Preferencias simples en DataStore (TT-08): tema, primera ejecución y avisos. */
    val preferenciasRepository: PreferenciasRepository by lazy {
        PreferenciasRepository(context.preferenciasDataStore)
    }
}
