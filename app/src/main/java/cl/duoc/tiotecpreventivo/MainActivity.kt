package cl.duoc.tiotecpreventivo

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
// #detecta el tamano de pantalla (adaptable)
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import cl.duoc.tiotecpreventivo.notificaciones.Avisos
import cl.duoc.tiotecpreventivo.ui.navigation.TioTecApp
import cl.duoc.tiotecpreventivo.ui.screens.AutenticacionRuta
import cl.duoc.tiotecpreventivo.ui.theme.TioTecPreventivoTheme
import cl.duoc.tiotecpreventivo.viewmodel.PreferenciasViewModel
import cl.duoc.tiotecpreventivo.viewmodel.SesionViewModel
import cl.duoc.tiotecpreventivo.viewmodel.SesionViewModelFactory
import androidx.activity.result.contract.ActivityResultContracts

// #actividad principal: carga el tema y la app
class MainActivity : ComponentActivity() {

    /** Una sola instancia por pantalla: decide el tema y la usa también Ajustes (TT-08). */
    private val preferenciasViewModel: PreferenciasViewModel by viewModels {
        PreferenciasViewModel.Factory(
            (application as TioTecApplication).contenedor.preferenciasRepository
        )
    }

    /** TT-36: decide si se muestra el login o la app según haya o no sesión iniciada. */
    private val sesionViewModel: SesionViewModel by viewModels {
        SesionViewModelFactory((application as TioTecApplication).contenedor.authRepository)
    }

    /** TT-16: pantalla pedida por un aviso de recordatorio. */
    private val destinoPendiente = mutableStateOf<String?>(null)

    /** Android 17: sin este permiso la app no puede conectarse a los servicios del computador. */
    private val pedirRedLocal =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (android.os.Build.VERSION.SDK_INT >= 37) {
            pedirRedLocal.launch("android.permission.ACCESS_LOCAL_NETWORK")
        }
        enableEdgeToEdge()
        // Solo la primera vez: al rotar no se vuelve a navegar.
        if (savedInstanceState == null) {
            destinoPendiente.value = intent?.getStringExtra(Avisos.EXTRA_DESTINO)
        }

        setContent {
            val windowSizeClass = calculateWindowSizeClass(this)
            val preferencias by preferenciasViewModel.uiState.collectAsState()
            val estadoSesion by sesionViewModel.uiState.collectAsState()

            // Se espera a leer DataStore para no mostrar un instante el tema equivocado.
            if (!preferencias.cargando && !estadoSesion.cargando) {
                val modoOscuro = preferencias.tema.usarModoOscuro(isSystemInDarkTheme())

                // La barra de estado sigue el tema elegido, no solo el del teléfono.
                DisposableEffect(modoOscuro) {
                    val estilo = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { modoOscuro }
                    enableEdgeToEdge(statusBarStyle = estilo, navigationBarStyle = estilo)
                    onDispose {}
                }

                TioTecPreventivoTheme(darkTheme = modoOscuro) {
                    val sesion = estadoSesion.sesion
                    if (sesion == null) {
                        // #sin sesion: se muestra el login y el registro
                        AutenticacionRuta(modifier = Modifier.fillMaxSize())
                    } else {
                        TioTecApp(
                            windowWidthSizeClass = windowSizeClass.widthSizeClass,
                            preferenciasViewModel = preferenciasViewModel,
                            destinoPendiente = destinoPendiente.value,
                            onDestinoConsumido = { destinoPendiente.value = null },
                            sesion = sesion,
                            onCerrarSesion = sesionViewModel::cerrarSesion
                        )
                    }
                }
            }
        }
    }

    /** Con la app abierta (launchMode singleTop) el aviso llega aquí y no a onCreate. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        destinoPendiente.value = intent.getStringExtra(Avisos.EXTRA_DESTINO)
    }
}
