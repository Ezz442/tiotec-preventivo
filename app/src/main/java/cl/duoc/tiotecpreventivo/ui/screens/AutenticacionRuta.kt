package cl.duoc.tiotecpreventivo.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.tiotecpreventivo.TioTecApplication
import cl.duoc.tiotecpreventivo.ui.components.Movimiento
import cl.duoc.tiotecpreventivo.viewmodel.LoginViewModel
import cl.duoc.tiotecpreventivo.viewmodel.LoginViewModelFactory
import cl.duoc.tiotecpreventivo.viewmodel.RecuperacionViewModel
import cl.duoc.tiotecpreventivo.viewmodel.RecuperacionViewModelFactory
import cl.duoc.tiotecpreventivo.viewmodel.RegistroViewModel
import cl.duoc.tiotecpreventivo.viewmodel.RegistroViewModelFactory

/** Pantallas que se muestran mientras no hay sesión. */
private enum class PantallaAcceso { LOGIN, REGISTRO, RECUPERACION }

// #pantallas de acceso: login, registro y recuperacion (se muestran mientras no haya sesion)
/**
 * TT-36: se muestra mientras nadie haya iniciado sesión. Alterna entre el login, el registro y (TT-37)
 * la recuperación de contraseña con una transición suave; al abrirse la sesión, MainActivity la reemplaza por la app.
 */
@Composable
fun AutenticacionRuta(modifier: Modifier = Modifier) {
    val contenedor = (LocalContext.current.applicationContext as TioTecApplication).contenedor
    var pantalla by rememberSaveable { mutableStateOf(PantallaAcceso.LOGIN) }

    val loginViewModel: LoginViewModel = viewModel(
        factory = remember(contenedor) { LoginViewModelFactory(contenedor.authRepository) }
    )
    val registroViewModel: RegistroViewModel = viewModel(
        factory = remember(contenedor) { RegistroViewModelFactory(contenedor.authRepository) }
    )

    val recuperacionViewModel: RecuperacionViewModel = viewModel(
        factory = remember(contenedor) { RecuperacionViewModelFactory(contenedor.authRepository) }
    )

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        // #animacion de transicion entre login y registro
        AnimatedContent(
            targetState = pantalla,
            transitionSpec = {
                fadeIn(tween(Movimiento.DURACION_MEDIA)) togetherWith fadeOut(tween(Movimiento.DURACION_CORTA))
            },
            label = "login-registro",
            modifier = Modifier.padding(innerPadding)
        ) { destino ->
            when (destino) {
                PantallaAcceso.REGISTRO -> {
                    val uiState by registroViewModel.uiState.collectAsState()
                    RegistroScreen(
                        uiState = uiState,
                        onNombreChange = registroViewModel::onNombreChange,
                        onCorreoChange = registroViewModel::onCorreoChange,
                        onContrasenaChange = registroViewModel::onContrasenaChange,
                        onRepetirChange = registroViewModel::onRepetirChange,
                        onRegistrar = registroViewModel::registrar,
                        onIrALogin = { pantalla = PantallaAcceso.LOGIN }
                    )
                }

                PantallaAcceso.RECUPERACION -> {
                    val uiState by recuperacionViewModel.uiState.collectAsState()
                    RecuperacionScreen(
                        uiState = uiState,
                        onCorreoChange = recuperacionViewModel::onCorreoChange,
                        onCodigoChange = recuperacionViewModel::onCodigoChange,
                        onNuevaChange = recuperacionViewModel::onNuevaChange,
                        onRepetirChange = recuperacionViewModel::onRepetirChange,
                        onPedirCodigo = recuperacionViewModel::pedirCodigo,
                        onConfirmar = recuperacionViewModel::confirmar,
                        onVolverAPedir = recuperacionViewModel::volverAPedirCodigo,
                        onVolverALogin = {
                            recuperacionViewModel.reiniciar()
                            pantalla = PantallaAcceso.LOGIN
                        }
                    )
                }

                PantallaAcceso.LOGIN -> {
                    val uiState by loginViewModel.uiState.collectAsState()
                    LoginScreen(
                        uiState = uiState,
                        onCorreoChange = loginViewModel::onCorreoChange,
                        onContrasenaChange = loginViewModel::onContrasenaChange,
                        onIniciarSesion = loginViewModel::iniciarSesion,
                        onIrARegistro = { pantalla = PantallaAcceso.REGISTRO },
                        onOlvideContrasena = { pantalla = PantallaAcceso.RECUPERACION }
                    )
                }
            }
        }
    }
}
