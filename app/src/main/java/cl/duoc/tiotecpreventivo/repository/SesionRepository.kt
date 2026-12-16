package cl.duoc.tiotecpreventivo.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import cl.duoc.tiotecpreventivo.domain.Permiso
import cl.duoc.tiotecpreventivo.domain.RolUsuario
import cl.duoc.tiotecpreventivo.domain.Sesion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException

// #contrato para guardar la sesion (las pruebas usan una version en memoria)
/** Dónde se guarda la sesión. La app usa DataStore ([SesionRepository]); las pruebas, una copia en memoria. */
interface AlmacenSesion {
    /** Emite la sesión guardada, o null si nadie ha iniciado sesión. */
    val sesion: Flow<Sesion?>

    suspend fun guardar(sesion: Sesion)

    suspend fun cerrar()
}

// #repositorio de la sesion (DataStore)
/**
 * TT-36: guarda quién inició sesión (id, nombre, correo, rol y permisos) con DataStore, para que
 * la sesión siga abierta al cerrar y volver a abrir la app. No guarda la contraseña.
 */
class SesionRepository(private val dataStore: DataStore<Preferences>) : AlmacenSesion {

    private object Claves {
        val ID = longPreferencesKey("usuario_id")
        val NOMBRE = stringPreferencesKey("nombre")
        val CORREO = stringPreferencesKey("correo")
        val ROL = stringPreferencesKey("rol")
        val PERMISOS = stringSetPreferencesKey("permisos")
    }

    override val sesion: Flow<Sesion?> = dataStore.data
        .catch { error ->
            // Si el archivo no se puede leer, se trata como sin sesión en vez de cerrar la app.
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { guardadas ->
            val id = guardadas[Claves.ID]
            val rol = RolUsuario.entries.firstOrNull { it.name == guardadas[Claves.ROL] }
            if (id == null || rol == null) {
                null
            } else {
                Sesion(
                    usuarioId = id,
                    nombre = guardadas[Claves.NOMBRE].orEmpty(),
                    correo = guardadas[Claves.CORREO].orEmpty(),
                    rol = rol,
                    permisos = guardadas[Claves.PERMISOS].orEmpty()
                        .mapNotNull { nombre -> Permiso.entries.firstOrNull { it.name == nombre } }
                        .toSet()
                )
            }
        }
        .distinctUntilChanged()

    override suspend fun guardar(sesion: Sesion) {
        dataStore.edit {
            it[Claves.ID] = sesion.usuarioId
            it[Claves.NOMBRE] = sesion.nombre
            it[Claves.CORREO] = sesion.correo
            it[Claves.ROL] = sesion.rol.name
            it[Claves.PERMISOS] = sesion.permisos.map { permiso -> permiso.name }.toSet()
        }
    }

    override suspend fun cerrar() {
        dataStore.edit { it.clear() }
    }
}
