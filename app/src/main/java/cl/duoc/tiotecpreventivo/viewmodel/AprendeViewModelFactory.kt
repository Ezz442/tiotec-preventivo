package cl.duoc.tiotecpreventivo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cl.duoc.tiotecpreventivo.data.catalogo.Contenido
import cl.duoc.tiotecpreventivo.repository.CatalogoRepository
import kotlinx.coroutines.flow.Flow

class AprendeViewModelFactory(
    private val repository: CatalogoRepository,
    private val propios: Flow<List<Contenido>>? = null
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AprendeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST") return AprendeViewModel(repository, propios) as T
        }
        throw IllegalArgumentException("ViewModel desconocido")
    }
}