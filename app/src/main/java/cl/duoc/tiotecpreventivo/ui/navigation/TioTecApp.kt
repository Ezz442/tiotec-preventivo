package cl.duoc.tiotecpreventivo.ui.navigation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navigation
import cl.duoc.tiotecpreventivo.R
import cl.duoc.tiotecpreventivo.TioTecApplication
import cl.duoc.tiotecpreventivo.domain.AccesoPorRol
import cl.duoc.tiotecpreventivo.domain.Permiso
import cl.duoc.tiotecpreventivo.domain.Sesion
import cl.duoc.tiotecpreventivo.domain.permite
import cl.duoc.tiotecpreventivo.data.local.InicioRepositoryLocal
import cl.duoc.tiotecpreventivo.notificaciones.Avisos
import cl.duoc.tiotecpreventivo.ui.screens.AccionesRuta
import cl.duoc.tiotecpreventivo.ui.screens.AjustesRuta
import cl.duoc.tiotecpreventivo.ui.screens.AjustesScreen
import cl.duoc.tiotecpreventivo.ui.screens.AprendeScreen
import cl.duoc.tiotecpreventivo.ui.screens.ContenidoScreen
import cl.duoc.tiotecpreventivo.ui.screens.ContenidosAdminScreen
import cl.duoc.tiotecpreventivo.viewmodel.ContenidosAdminViewModel
import cl.duoc.tiotecpreventivo.viewmodel.ContenidosAdminViewModelFactory
import cl.duoc.tiotecpreventivo.ui.screens.CuentaScreen
import cl.duoc.tiotecpreventivo.ui.screens.DispositivosRuta
import cl.duoc.tiotecpreventivo.ui.screens.HistorialScreen
import cl.duoc.tiotecpreventivo.ui.screens.InicioScreen
import cl.duoc.tiotecpreventivo.ui.screens.PerfilScreen
import cl.duoc.tiotecpreventivo.ui.screens.ResultadoScreen
import cl.duoc.tiotecpreventivo.ui.screens.SolicitudDetalleScreen
import cl.duoc.tiotecpreventivo.ui.screens.EditarSolicitudScreen
import cl.duoc.tiotecpreventivo.viewmodel.EditarSolicitudViewModel
import cl.duoc.tiotecpreventivo.viewmodel.EditarSolicitudViewModelFactory
import cl.duoc.tiotecpreventivo.ui.screens.SolicitudesScreen
import cl.duoc.tiotecpreventivo.ui.screens.UsuariosAdminScreen
import cl.duoc.tiotecpreventivo.ui.theme.TioTecPreventivoTheme
import cl.duoc.tiotecpreventivo.viewmodel.AccionesViewModel
import cl.duoc.tiotecpreventivo.viewmodel.AccionesViewModelFactory
import cl.duoc.tiotecpreventivo.viewmodel.CuentaViewModel
import cl.duoc.tiotecpreventivo.viewmodel.CuentaViewModelFactory
import cl.duoc.tiotecpreventivo.viewmodel.AprendeViewModel
import cl.duoc.tiotecpreventivo.viewmodel.AprendeViewModelFactory
import cl.duoc.tiotecpreventivo.viewmodel.DispositivosViewModel
import cl.duoc.tiotecpreventivo.viewmodel.DispositivosViewModelFactory
import cl.duoc.tiotecpreventivo.viewmodel.HistorialViewModel
import cl.duoc.tiotecpreventivo.viewmodel.HistorialViewModelFactory
import cl.duoc.tiotecpreventivo.viewmodel.InicioViewModel
import cl.duoc.tiotecpreventivo.viewmodel.InicioViewModelFactory
import cl.duoc.tiotecpreventivo.viewmodel.PerfilViewModel
import cl.duoc.tiotecpreventivo.viewmodel.PerfilViewModelFactory
import cl.duoc.tiotecpreventivo.viewmodel.PreferenciasUiState
import cl.duoc.tiotecpreventivo.viewmodel.PreferenciasViewModel
import cl.duoc.tiotecpreventivo.viewmodel.RecordatorioViewModel
import cl.duoc.tiotecpreventivo.viewmodel.RecordatorioViewModelFactory
import cl.duoc.tiotecpreventivo.viewmodel.ResultadoViewModel
import cl.duoc.tiotecpreventivo.viewmodel.ResultadoViewModelFactory
import cl.duoc.tiotecpreventivo.viewmodel.SolicitudDetalleViewModel
import cl.duoc.tiotecpreventivo.viewmodel.SolicitudDetalleViewModelFactory
import cl.duoc.tiotecpreventivo.viewmodel.SolicitudesViewModel
import cl.duoc.tiotecpreventivo.viewmodel.SolicitudesViewModelFactory
import cl.duoc.tiotecpreventivo.viewmodel.UsuariosAdminViewModel
import cl.duoc.tiotecpreventivo.viewmodel.UsuariosAdminViewModelFactory
import cl.duoc.tiotecpreventivo.viewmodel.PostsViewModel
import cl.duoc.tiotecpreventivo.viewmodel.PostsViewModelFactory
import cl.duoc.tiotecpreventivo.ui.screens.ComunidadScreen

// #rutas de navegacion de la app
private const val RUTA_DISPOSITIVOS = "dispositivos"
private const val GRAFO_DISPOSITIVOS = "gestion_dispositivos"
private const val RUTA_AJUSTES = "ajustes"
private const val RUTA_EVALUACION = "evaluacion/{dispositivoId}"
private const val RUTA_RESULTADO = "resultado/{evaluacionId}"
private const val RUTA_CONTENIDO = "contenido/{contenidoId}"
private const val RUTA_HISTORIAL = "historial"
private const val RUTA_SOLICITUDES = "solicitudes"
private const val RUTA_SOLICITUD_DETALLE = "solicitud/{solicitudId}"
private const val RUTA_EDITAR_SOLICITUD = AccesoPorRol.RUTA_EDITAR_SOLICITUD
private const val RUTA_COMUNIDAD = "comunidad"
private const val RUTA_CUENTA = "cuenta"
private const val RUTA_USUARIOS = AccesoPorRol.RUTA_USUARIOS
private const val RUTA_GESTION_CONTENIDOS = AccesoPorRol.RUTA_GESTION_CONTENIDOS

// #pestanas de la barra inferior
/** TT-27: cada destino usa un ícono vectorial Material junto a su etiqueta visible. */
private enum class DestinoPrincipal(
    val ruta: String, val titulo: String, @param:DrawableRes val icono: Int,
    /** TT-38: permiso que exige la pestaña; null si la ven todos los roles. */
    val permiso: Permiso? = null
) {
    INICIO("inicio", "Inicio", R.drawable.ic_nav_inicio),
    ACCIONES("acciones", "Mis acciones", R.drawable.ic_nav_acciones, Permiso.EVALUAR_DISPOSITIVOS),
    APRENDE("aprende", "Aprende", R.drawable.ic_nav_aprende),
    PERFIL("perfil", "Perfil", R.drawable.ic_nav_perfil)
}

/**
 * Ícono de navegación. Es decorativo (`contentDescription = null`) porque la etiqueta
 * visible ya nombra el destino: así TalkBack no lo lee dos veces.
 */
@Composable
private fun IconoDestino(destino: DestinoPrincipal) {
    Icon(painter = painterResource(destino.icono), contentDescription = null)
}

// #pantalla raiz: barra superior, menu y NavHost
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TioTecApp(
    windowWidthSizeClass: WindowWidthSizeClass = WindowWidthSizeClass.Compact,
    /** Lo crea MainActivity para que Ajustes y el tema usen la misma instancia. Null en previews. */
    preferenciasViewModel: PreferenciasViewModel? = null,
    /** TT-16: pantalla que pidió abrir un aviso (por ejemplo "acciones"); null si ninguna. */
    destinoPendiente: String? = null, onDestinoConsumido: () -> Unit = {},
    /** TT-36: quién inició sesión (null en previews); en TT-38 decide qué pantallas ve cada rol. */
    sesion: Sesion? = null,
    onCerrarSesion: () -> Unit = {}
) {
    // #controlador de navegacion
    val navController = rememberNavController()
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route
    val enEvaluacion = rutaActual == RUTA_EVALUACION
    val enDispositivos = rutaActual == RUTA_DISPOSITIVOS
    val enAjustes = rutaActual == RUTA_AJUSTES
    val enResultado = rutaActual == RUTA_RESULTADO
    val enContenido = rutaActual == RUTA_CONTENIDO
    val enHistorial = rutaActual == RUTA_HISTORIAL
    val enSolicitudes = rutaActual == RUTA_SOLICITUDES
    val enSolicitudDetalle = rutaActual == RUTA_SOLICITUD_DETALLE
    val enEditarSolicitud = rutaActual == RUTA_EDITAR_SOLICITUD
    val enComunidad = rutaActual == RUTA_COMUNIDAD
    val enCuenta = rutaActual == RUTA_CUENTA
    val enUsuarios = rutaActual == RUTA_USUARIOS
    val enGestionContenidos = rutaActual == RUTA_GESTION_CONTENIDOS
    val enPantallaSecundaria =
        enDispositivos || enAjustes || enResultado || enContenido || enHistorial || enSolicitudes || enSolicitudDetalle || enComunidad || enCuenta || enUsuarios || enGestionContenidos || enEditarSolicitud
    val esCompacto = windowWidthSizeClass == WindowWidthSizeClass.Compact

    val destinoSeleccionado = when {
        enDispositivos || enResultado || enHistorial -> DestinoPrincipal.INICIO.ruta
        enAjustes || enSolicitudes || enSolicitudDetalle || enCuenta || enUsuarios || enGestionContenidos || enEditarSolicitud -> DestinoPrincipal.PERFIL.ruta
        enContenido || enComunidad -> DestinoPrincipal.APRENDE.ruta
        else -> rutaActual
    }

    // TT-38: cada rol ve solo las pestañas para las que tiene permiso.
    val destinosVisibles = DestinoPrincipal.entries.filter { it.permiso == null || sesion.permite(it.permiso) }

    val navegarPrincipal: (DestinoPrincipal) -> Unit = { destino ->
        navController.navigate(destino.ruta) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    // TT-38: si se llega a una pantalla sin permiso (por ejemplo tras cambiar de cuenta), vuelve a Inicio.
    val permisoDeLaRuta = AccesoPorRol.permisoRequerido(rutaActual)
    LaunchedEffect(rutaActual, sesion) {
        if (permisoDeLaRuta != null && !sesion.permite(permisoDeLaRuta)) {
            navegarPrincipal(DestinoPrincipal.INICIO)
        }
    }

    // TT-16: al tocar un aviso de recordatorio la app abre Mis acciones.
    LaunchedEffect(destinoPendiente) {
        if (destinoPendiente == Avisos.DESTINO_ACCIONES) {
            navegarPrincipal(DestinoPrincipal.ACCIONES)
            onDestinoConsumido()
        }
    }

    PermanentNavigationDrawer(
        modifier = Modifier.fillMaxSize(), drawerContent = {
            if (!esCompacto && !enEvaluacion) {
                PermanentDrawerSheet {
                    Text(
                        text = "TíoTec Preventivo",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(24.dp)
                    )

                    destinosVisibles.forEach { destino ->
                        NavigationDrawerItem(
                            label = {
                                Text(destino.titulo)
                            }, icon = {
                                IconoDestino(destino)
                            }, selected = destinoSeleccionado == destino.ruta, onClick = {
                                navegarPrincipal(destino)
                            }, modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                }
            }
        }) {
        // #estructura base de la pantalla
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(title = {
                    Text(
                        when {
                            enDispositivos -> "Mis dispositivos"
                            enAjustes -> "Ajustes"
                            enEvaluacion -> "Evaluación preventiva"
                            enResultado -> "Resultados"
                            enContenido -> "Aprende"
                            enHistorial -> "Historial de evaluaciones"
                            enSolicitudes -> "Solicitudes de asistencia"
                            enSolicitudDetalle -> "Detalle de solicitud"
                            enEditarSolicitud -> "Editar solicitud"
                            enComunidad -> "Comunidad"
                            enCuenta -> "Mi cuenta"
                            enUsuarios -> "Gestión de usuarios"
                            enGestionContenidos -> "Gestión de contenidos"
                            else -> "TíoTec Preventivo"
                        },
                        // TT-27: con texto aumentado el título no empuja ni tapa la flecha.
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }, navigationIcon = {
                    // TT-27: flecha Material que se invierte en idiomas de derecha a izquierda.
                    if (enPantallaSecundaria) {
                        // #boton volver
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_volver),
                                contentDescription = "Volver"
                            )
                        }
                    }
                })
            },
            bottomBar = {
                if (esCompacto && !enEvaluacion) {
                    // #menu inferior (pantallas chicas)
                    NavigationBar {
                        destinosVisibles.forEach { destino ->
                            NavigationBarItem(
                                selected = destinoSeleccionado == destino.ruta,
                                onClick = {
                                    navegarPrincipal(destino)
                                },
                                icon = { IconoDestino(destino) },
                                label = {
                                    Text(destino.titulo)
                                })
                        }
                    }
                }
            }) { innerPadding ->
            // #mapa de pantallas de la app
            NavHost(
                navController = navController,
                startDestination = DestinoPrincipal.INICIO.ruta,
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                // #pantalla Inicio
                composable(DestinoPrincipal.INICIO.ruta) {
                    val context = LocalContext.current
                    val contenedor = (context.applicationContext as TioTecApplication).contenedor

                    val factory = remember(contenedor) {
                        InicioViewModelFactory(
                            InicioRepositoryLocal(
                                perfilRepository = contenedor.perfilRepository,
                                accionRepository = contenedor.accionRepository
                            )
                        )
                    }

                    val inicioViewModel: InicioViewModel = viewModel(
                        factory = factory
                    )

                    val uiState by inicioViewModel.uiState.collectAsState()

                    InicioScreen(uiState = uiState, onVerDispositivos = {
                        navController.navigate(GRAFO_DISPOSITIVOS) {
                            launchSingleTop = true
                        }
                    }, onVerHistorial = {
                        navController.navigate(RUTA_HISTORIAL) {
                            launchSingleTop = true
                        }
                    })
                }

                // #pantalla Historial
                composable(RUTA_HISTORIAL) {
                    val contenedor =
                        (LocalContext.current.applicationContext as TioTecApplication).contenedor

                    val factory = remember(contenedor) {
                        HistorialViewModelFactory(
                            evaluacionRepository = contenedor.evaluacionRepository,
                            dispositivoRepository = contenedor.dispositivoRepository
                        )
                    }

                    val historialViewModel: HistorialViewModel = viewModel(factory = factory)
                    val uiState by historialViewModel.uiState.collectAsState()

                    HistorialScreen(
                        uiState = uiState,
                        onSeleccionarDispositivo = historialViewModel::seleccionarDispositivo,
                        // El detalle es la misma pantalla de resultados (TT-12); "Volver" regresa aquí.
                        onAbrirEvaluacion = { evaluacionId ->
                            navController.navigate("resultado/$evaluacionId") {
                                launchSingleTop = true
                            }
                        },
                        onIrADispositivos = {
                            navController.navigate(GRAFO_DISPOSITIVOS) {
                                launchSingleTop = true
                            }
                        },
                        onReintentar = historialViewModel::reintentar
                    )
                }

                // #pantalla Mis acciones
                composable(DestinoPrincipal.ACCIONES.ruta) {
                    val context = LocalContext.current
                    val contenedor = (context.applicationContext as TioTecApplication).contenedor

                    val factory = remember(contenedor) {
                        AccionesViewModelFactory(contenedor.accionRepository)
                    }

                    val accionesViewModel: AccionesViewModel = viewModel(factory = factory)

                    val factoryRecordatorios = remember(contenedor) {
                        RecordatorioViewModelFactory(contenedor.gestorRecordatorios)
                    }
                    val recordatorioViewModel: RecordatorioViewModel =
                        viewModel(factory = factoryRecordatorios)

                    AccionesRuta(
                        accionesViewModel = accionesViewModel,
                        recordatorioViewModel = recordatorioViewModel
                    )
                }

                // #pantalla Aprende
                composable(DestinoPrincipal.APRENDE.ruta) {
                    val context = LocalContext.current
                    val contenedor = (context.applicationContext as TioTecApplication).contenedor

                    val factory = remember(contenedor) {
                        AprendeViewModelFactory(
                            contenedor.catalogoRepository, contenedor.contenidoRepository.observar()
                        )
                    }

                    val aprendeViewModel: AprendeViewModel = viewModel(factory = factory)
                    val uiState by aprendeViewModel.uiState.collectAsState()

                    AprendeScreen(
                        uiState = uiState,
                        onCategoriaChange = aprendeViewModel::seleccionarCategoria,
                        onReintentar = aprendeViewModel::reintentar,
                        onAbrirComunidad = {
                            navController.navigate(RUTA_COMUNIDAD) { launchSingleTop = true }
                        },
                        onAbrirContenido = { contenidoId ->
                            navController.navigate("contenido/$contenidoId") {
                                launchSingleTop = true
                            }
                        })
                }

                // #pantalla Perfil
                composable(DestinoPrincipal.PERFIL.ruta) {
                    val context = LocalContext.current

                    val contenedor = (context.applicationContext as TioTecApplication).contenedor

                    val factory = remember(contenedor) {
                        PerfilViewModelFactory(contenedor.perfilRepository)
                    }

                    val perfilViewModel: PerfilViewModel = viewModel(
                        factory = factory
                    )

                    val uiState by perfilViewModel.uiState.collectAsState()

                    PerfilScreen(
                        uiState = uiState,
                        sesion = sesion,
                        onCerrarSesion = onCerrarSesion,
                        onAliasChange = perfilViewModel::onAliasChange,
                        onExperienciaChange = perfilViewModel::onExperienciaChange,
                        onGuardar = perfilViewModel::guardarPerfil,
                        onReintentar = perfilViewModel::reintentarCarga,
                        onConsumirMensaje = perfilViewModel::consumirMensaje,
                        onAbrirAjustes = {
                            navController.navigate(RUTA_AJUSTES) {
                                launchSingleTop = true
                            }
                        },
                        onAbrirSolicitudes = {
                            navController.navigate(RUTA_SOLICITUDES) {
                                launchSingleTop = true
                            }
                        },
                        onAbrirCuenta = {
                            navController.navigate(RUTA_CUENTA) {
                                launchSingleTop = true
                            }
                        },
                        onAbrirContenidos = {
                            navController.navigate(RUTA_GESTION_CONTENIDOS) {
                                launchSingleTop = true
                            }
                        },
                        onAbrirUsuarios = {
                            navController.navigate(RUTA_USUARIOS) {
                                launchSingleTop = true
                            }
                        })
                }

                // #pantalla Mi cuenta (editar datos y cambiar contrasena)
                composable(RUTA_CUENTA) {
                    if (sesion != null) {
                        val contenedor =
                            (LocalContext.current.applicationContext as TioTecApplication).contenedor
                        val factory = remember(contenedor, sesion.usuarioId) {
                            CuentaViewModelFactory(contenedor.authRepository, sesion)
                        }
                        val cuentaViewModel: CuentaViewModel = viewModel(factory = factory)
                        val uiState by cuentaViewModel.uiState.collectAsState()

                        CuentaScreen(
                            uiState = uiState,
                            onNombreChange = cuentaViewModel::onNombreChange,
                            onCorreoChange = cuentaViewModel::onCorreoChange,
                            onGuardarDatos = cuentaViewModel::guardarDatos,
                            onActualChange = cuentaViewModel::onActualChange,
                            onNuevaChange = cuentaViewModel::onNuevaChange,
                            onRepetirChange = cuentaViewModel::onRepetirChange,
                            onCambiarContrasena = cuentaViewModel::cambiarContrasena,
                            onConsumirMensaje = cuentaViewModel::consumirMensaje
                        )
                    }
                }

                // #pantalla gestion de contenidos (solo administrador, TT-39)
                composable(RUTA_GESTION_CONTENIDOS) {
                    if (sesion != null && sesion.tiene(Permiso.GESTIONAR_CONTENIDOS)) {
                        val contenedor =
                            (LocalContext.current.applicationContext as TioTecApplication).contenedor
                        val viewModel: ContenidosAdminViewModel = viewModel(
                            factory = remember(contenedor) {
                                ContenidosAdminViewModelFactory(contenedor.contenidoRepository)
                            }
                        )
                        val uiState by viewModel.uiState.collectAsState()

                        ContenidosAdminScreen(
                            uiState = uiState,
                            onCategoriaChange = viewModel::cambiarCategoria,
                            onTituloChange = viewModel::cambiarTitulo,
                            onResumenChange = viewModel::cambiarResumen,
                            onCuerpoChange = viewModel::cambiarCuerpo,
                            onGuardar = viewModel::guardar,
                            onCancelar = viewModel::cancelarEdicion,
                            onEditar = viewModel::editar,
                            onEliminar = viewModel::eliminar,
                            onConsumirMensaje = viewModel::consumirMensaje
                        )
                    }
                }

                // #pantalla gestion de usuarios (solo administrador)
                composable(RUTA_USUARIOS) {
                    if (sesion != null && sesion.tiene(Permiso.GESTIONAR_USUARIOS)) {
                        val contenedor =
                            (LocalContext.current.applicationContext as TioTecApplication).contenedor
                        val factory = remember(contenedor, sesion.usuarioId) {
                            UsuariosAdminViewModelFactory(contenedor.usuariosAdminRepository, sesion.usuarioId)
                        }
                        val adminViewModel: UsuariosAdminViewModel = viewModel(factory = factory)
                        val uiState by adminViewModel.uiState.collectAsState()

                        UsuariosAdminScreen(
                            uiState = uiState,
                            actorId = sesion.usuarioId,
                            onFiltrar = adminViewModel::filtrarPorRol,
                            onCambiarRol = adminViewModel::cambiarRol,
                            onAlternarActivo = adminViewModel::alternarActivo,
                            onPedirEliminar = adminViewModel::pedirEliminar,
                            onConfirmarEliminar = adminViewModel::confirmarEliminar,
                            onCancelarEliminar = adminViewModel::cancelarEliminar,
                            onReintentar = adminViewModel::cargar,
                            onConsumirMensaje = adminViewModel::consumirMensaje
                        )
                    }
                }

                // #pantalla Comunidad (api externa)
                composable(RUTA_COMUNIDAD) {
                    val contenedor =
                        (LocalContext.current.applicationContext as TioTecApplication).contenedor
                    val factory = remember(contenedor) {
                        PostsViewModelFactory(contenedor.postsRepository)
                    }
                    val postsViewModel: PostsViewModel = viewModel(factory = factory)
                    val uiState by postsViewModel.uiState.collectAsState()

                    ComunidadScreen(
                        uiState = uiState,
                        onReintentar = postsViewModel::cargar
                    )
                }

                // #pantalla Ajustes
                composable(RUTA_AJUSTES) {
                    if (preferenciasViewModel != null) {
                        AjustesRuta(viewModel = preferenciasViewModel)
                    } else {
                        // Solo en previews, donde no hay DataStore.
                        AjustesScreen(
                            uiState = PreferenciasUiState(cargando = false),
                            onTemaChange = {},
                            onAvisosChange = {})
                    }
                }
                // #pantalla lista de solicitudes (microservicio)
                composable(RUTA_SOLICITUDES) {
                    val contenedor =
                        (LocalContext.current.applicationContext as TioTecApplication).contenedor

                    val factory = remember(contenedor) {
                        SolicitudesViewModelFactory(
                            solicitudRepository = contenedor.solicitudRepository,
                            perfilRepository = contenedor.perfilRepository
                        )
                    }

                    val solicitudesViewModel: SolicitudesViewModel = viewModel(factory = factory)
                    val uiState by solicitudesViewModel.uiState.collectAsState()

                    SolicitudesScreen(
                        uiState = uiState,
                        onNuevaSolicitud = solicitudesViewModel::abrirFormulario,
                        onCategoriaChange = solicitudesViewModel::seleccionarCategoria,
                        onGuardar = solicitudesViewModel::guardar,
                        onCerrarFormulario = solicitudesViewModel::cerrarFormulario,
                        onReintentar = solicitudesViewModel::cargar,
                        onMensajeConsumido = solicitudesViewModel::limpiarMensaje,
                        onAbrirDetalle = { solicitudId ->
                            navController.navigate("solicitud/$solicitudId") {
                                launchSingleTop = true
                            }
                        },
                        onIrPerfil = {
                            navegarPrincipal(DestinoPrincipal.PERFIL)
                        },
                        puedeCrear = sesion.permite(Permiso.CREAR_SOLICITUDES))
                }

                composable(
                    route = RUTA_SOLICITUD_DETALLE, arguments = listOf(
                        navArgument("solicitudId") {
                            type = NavType.LongType
                        })
                ) { entrada ->
                    // #pantalla detalle de solicitud (recibe el id)
                    val solicitudId = requireNotNull(entrada.arguments).getLong("solicitudId")
                    val contenedor =
                        (LocalContext.current.applicationContext as TioTecApplication).contenedor

                    val factory = remember(contenedor, solicitudId) {
                        SolicitudDetalleViewModelFactory(
                            solicitudId = solicitudId, repository = contenedor.solicitudRepository
                        )
                    }

                    val detalleViewModel: SolicitudDetalleViewModel = viewModel(factory = factory)
                    val uiState by detalleViewModel.uiState.collectAsState()

                    SolicitudDetalleScreen(
                        uiState = uiState,
                        onSolicitarCambio = detalleViewModel::solicitarCambio,
                        onConfirmarCambio = detalleViewModel::confirmarCambio,
                        onCancelarCambio = detalleViewModel::cancelarCambio,
                        onReintentar = detalleViewModel::cargar,
                        onMensajeConsumido = detalleViewModel::limpiarMensaje,
                        onSolicitarEliminar = detalleViewModel::solicitarEliminar,
                        onConfirmarEliminar = detalleViewModel::confirmarEliminar,
                        onCancelarEliminar = detalleViewModel::cancelarEliminar,
                        onVolver = { navController.popBackStack() },
                        puedeAtender = sesion.permite(Permiso.ATENDER_SOLICITUDES),
                        onEditar = if (sesion.permite(Permiso.CREAR_SOLICITUDES)) {
                            { navController.navigate("solicitud/$solicitudId/editar") { launchSingleTop = true } }
                        } else {
                            null
                        }
                    )
                }

                // #pantalla editar solicitud (TT-40)
                composable(
                    route = RUTA_EDITAR_SOLICITUD,
                    arguments = listOf(navArgument("solicitudId") { type = NavType.LongType })
                ) { entrada ->
                    val solicitudId = requireNotNull(entrada.arguments).getLong("solicitudId")
                    val contenedor =
                        (LocalContext.current.applicationContext as TioTecApplication).contenedor
                    val viewModel: EditarSolicitudViewModel = viewModel(
                        factory = remember(contenedor, solicitudId) {
                            EditarSolicitudViewModelFactory(solicitudId, contenedor.solicitudRepository)
                        }
                    )
                    val uiState by viewModel.uiState.collectAsState()

                    EditarSolicitudScreen(
                        uiState = uiState,
                        onAliasChange = viewModel::cambiarAlias,
                        onCategoriaChange = viewModel::cambiarCategoria,
                        onGuardar = viewModel::guardar,
                        onReintentar = viewModel::cargar,
                        onVolver = { navController.popBackStack(RUTA_SOLICITUD_DETALLE, inclusive = false) }
                    )
                }

                navigation(
                    startDestination = RUTA_DISPOSITIVOS, route = GRAFO_DISPOSITIVOS
                ) {
                    composable(RUTA_DISPOSITIVOS) {
                        val context = LocalContext.current

                        val contenedor =
                            (context.applicationContext as TioTecApplication).contenedor

                        val factory = remember(contenedor) {
                            DispositivosViewModelFactory(
                                dispositivoRepository = contenedor.dispositivoRepository,
                                perfilRepository = contenedor.perfilRepository,
                                almacenImagenes = contenedor.almacenImagenes
                            )
                        }

                        val dispositivosViewModel: DispositivosViewModel = viewModel(
                            factory = factory
                        )

                        // TT-18: la ruta agrega la cámara a la pantalla de TT-09.
                        DispositivosRuta(
                            viewModel = dispositivosViewModel,
                            almacenImagenes = contenedor.almacenImagenes,
                            onEvaluar = { dispositivoId ->
                                navController.navigate("evaluacion/$dispositivoId") {
                                    launchSingleTop = true
                                }
                            },
                            onIrAPerfil = {
                                navegarPrincipal(DestinoPrincipal.PERFIL)
                            }
                        )
                    }

                    composable(
                        route = RUTA_EVALUACION, arguments = listOf(
                            navArgument("dispositivoId") {
                                type = NavType.LongType
                            })
                    ) { entrada ->
                        val dispositivoId = requireNotNull(
                            entrada.arguments
                        ).getLong("dispositivoId")

                        EvaluacionFlujo(dispositivoId = dispositivoId, onSalir = {
                            navController.popBackStack()
                        }, onVerResultado = { evaluacionId ->
                            // Se quita la evaluación de la pila: "Volver" lleva a Mis dispositivos.
                            navController.navigate("resultado/$evaluacionId") {
                                popUpTo(RUTA_EVALUACION) { inclusive = true }
                                launchSingleTop = true
                            }
                        })
                    }

                    composable(
                        route = RUTA_RESULTADO,
                        arguments = listOf(navArgument("evaluacionId") { type = NavType.LongType })
                    ) { entrada ->
                        val evaluacionId = requireNotNull(entrada.arguments).getLong("evaluacionId")
                        val contenedor =
                            (LocalContext.current.applicationContext as TioTecApplication).contenedor

                        val factory = remember(contenedor, evaluacionId) {
                            ResultadoViewModelFactory(
                                evaluacionId = evaluacionId,
                                evaluacionRepository = contenedor.evaluacionRepository,
                                catalogoRepository = contenedor.catalogoRepository
                            )
                        }

                        val resultadoViewModel: ResultadoViewModel = viewModel(factory = factory)
                        val uiState by resultadoViewModel.uiState.collectAsState()

                        ResultadoScreen(
                            uiState = uiState,
                            onReintentar = resultadoViewModel::reintentar,
                            onVerAcciones = { navegarPrincipal(DestinoPrincipal.ACCIONES) },
                            onAprender = { contenidoId ->
                                navController.navigate("contenido/$contenidoId") {
                                    launchSingleTop = true
                                }
                            },
                            onVolver = { navController.popBackStack() })
                    }
                }

                composable(
                    route = RUTA_CONTENIDO,
                    arguments = listOf(navArgument("contenidoId") { type = NavType.StringType })
                ) { entrada ->
                    val contenidoId = entrada.arguments?.getString("contenidoId").orEmpty()
                    val contenedor =
                        (LocalContext.current.applicationContext as TioTecApplication).contenedor
                    // TT-39: si no está en el catálogo fijo, puede ser uno creado por el administrador.
                    val propios by remember(contenedor) { contenedor.contenidoRepository.observar() }
                        .collectAsState(initial = emptyList())
                    val contenido = contenedor.catalogoRepository.contenido(contenidoId)
                        ?: propios.firstOrNull { it.id == contenidoId }

                    ContenidoScreen(
                        contenido = contenido, onVolver = { navController.popBackStack() })
                }
            }
        }
    }
}

@Preview(
    showBackground = true, widthDp = 360, heightDp = 800, name = "Navegación Compact"
)
@Composable
fun TioTecCompactPreview() {
    TioTecPreventivoTheme {
        TioTecApp(
            windowWidthSizeClass = WindowWidthSizeClass.Compact
        )
    }
}

// TT-27: previews para revisar claro/oscuro, texto aumentado y los tres tamaños.
@Preview(
    showBackground = true, widthDp = 360, heightDp = 800, name = "Navegación Compact oscuro",
    backgroundColor = 0xFF101820
)
@Composable
fun TioTecCompactOscuroPreview() {
    TioTecPreventivoTheme(darkTheme = true) {
        TioTecApp(windowWidthSizeClass = WindowWidthSizeClass.Compact)
    }
}

@Preview(
    showBackground = true, widthDp = 360, heightDp = 800, fontScale = 1.5f,
    name = "Navegación Compact texto 150 %"
)
@Composable
fun TioTecTextoAumentadoPreview() {
    TioTecPreventivoTheme {
        TioTecApp(windowWidthSizeClass = WindowWidthSizeClass.Compact)
    }
}

@Preview(
    showBackground = true, widthDp = 700, heightDp = 1000, name = "Navegación Medium (tablet vertical)"
)
@Composable
fun TioTecMediumPreview() {
    TioTecPreventivoTheme {
        TioTecApp(windowWidthSizeClass = WindowWidthSizeClass.Medium)
    }
}

@Preview(
    showBackground = true, widthDp = 1200, heightDp = 800, name = "Navegación Expanded"
)
@Composable
fun TioTecExpandedPreview() {
    TioTecPreventivoTheme {
        TioTecApp(
            windowWidthSizeClass = WindowWidthSizeClass.Expanded
        )
    }
}