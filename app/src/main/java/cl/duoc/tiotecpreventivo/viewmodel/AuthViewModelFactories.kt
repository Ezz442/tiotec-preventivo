package cl.duoc.tiotecpreventivo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cl.duoc.tiotecpreventivo.domain.Sesion
import cl.duoc.tiotecpreventivo.repository.AuthRepository

class LoginViewModelFactory(
    private val repository: AuthRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoginViewModel(repository) as T
        }

        throw IllegalArgumentException("ViewModel no compatible")
    }
}

class RegistroViewModelFactory(
    private val repository: AuthRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RegistroViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RegistroViewModel(repository) as T
        }

        throw IllegalArgumentException("ViewModel no compatible")
    }
}

class SesionViewModelFactory(
    private val repository: AuthRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SesionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SesionViewModel(repository) as T
        }

        throw IllegalArgumentException("ViewModel no compatible")
    }
}

class RecuperacionViewModelFactory(
    private val repository: AuthRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RecuperacionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RecuperacionViewModel(repository) as T
        }

        throw IllegalArgumentException("ViewModel no compatible")
    }
}

class CuentaViewModelFactory(
    private val repository: AuthRepository,
    private val sesion: Sesion
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CuentaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CuentaViewModel(repository, sesion) as T
        }

        throw IllegalArgumentException("ViewModel no compatible")
    }
}
