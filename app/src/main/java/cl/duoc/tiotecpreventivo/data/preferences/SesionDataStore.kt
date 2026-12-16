package cl.duoc.tiotecpreventivo.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

// #DataStore: guarda la sesion iniciada
/** DataStore aparte de las preferencias: se borra completo al cerrar sesión (`sesion_tiotec.preferences_pb`). */
val Context.sesionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sesion_tiotec"
)
