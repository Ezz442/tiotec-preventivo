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
import cl.duoc.tiotecpreventivo.viewmodel.RegistroViewModel
import cl.duoc.tiotecpreventivo.viewmodel.RegistroViewModelFactory

// #pantallas de acceso: login y registro (se muestran mientras no haya sesion)
/**
 * TT-36: se muestra mientras nadie haya iniciado sesión. Alterna entre el login y el registro con una
 * transición suave; al abrirse la sesión, MainActivity la reemplaza por la app.
 */
@Composable
fun AutenticacionRuta(modifier: Modifier = Modifier) {
    val contenedor = (LocalContext.current.applicationContext as TioTecApplication).contenedor
    var mostrandoRegistro by rememberSaveable { mutableStateOf(false) }

    val loginViewModel: LoginViewModel = viewModel(
        factory = remember(contenedor) { LoginViewModelFactory(contenedor.authRepository) }
    )
    val registroViewModel: RegistroViewModel = viewModel(
        factory = remember(contenedor) { RegistroViewModelFactory(contenedor.authRepository) }
    )

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        // #animacion de transicion entre login y registro
        AnimatedContent(
            targetState = mostrandoRegistro,
            transitionSpec = {
                fadeIn(tween(Movimiento.DURACION_MEDIA)) togetherWith fadeOut(tween(Movimiento.DURACION_CORTA))
            },
            label = "login-registro",
            modifier = Modifier.padding(innerPadding)
        ) { registro ->
            if (registro) {
                val uiState by registroViewModel.uiState.collectAsState()
                RegistroScreen(
                    uiState = uiState,
                    onNombreChange = registroViewModel::onNombreChange,
                    onCorreoChange = registroViewModel::onCorreoChange,
                    onContrasenaChange = registroViewModel::onContrasenaChange,
                    onRepetirChange = registroViewModel::onRepetirChange,
                    onRegistrar = registroViewModel::registrar,
                    onIrALogin = { mostrandoRegistro = false }
                )
            } else {
                val uiState by loginViewModel.uiState.collectAsState()
                LoginScreen(
                    uiState = uiState,
                    onCorreoChange = loginViewModel::onCorreoChange,
                    onContrasenaChange = loginViewModel::onContrasenaChange,
                    onIniciarSesion = loginViewModel::iniciarSesion,
                    onIrARegistro = { mostrandoRegistro = true }
                )
            }
        }
    }
}
