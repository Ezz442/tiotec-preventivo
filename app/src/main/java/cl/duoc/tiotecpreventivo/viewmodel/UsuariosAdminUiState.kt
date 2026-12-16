package cl.duoc.tiotecpreventivo.viewmodel

import cl.duoc.tiotecpreventivo.domain.CuentaUsuario
import cl.duoc.tiotecpreventivo.domain.RolUsuario

/** Estado de la pantalla de gestión de usuarios (TT-38). */
data class UsuariosAdminUiState(
    val cuentas: List<CuentaUsuario> = emptyList(),
    /** Rol por el que se filtra la lista; null muestra todas. */
    val filtroRol: RolUsuario? = null,
    val cargando: Boolean = true,
    val errorCarga: String? = null,
    /** Id de la cuenta con una operación en curso (solo una a la vez). */
    val operandoId: Long? = null,
    val cuentaPorEliminar: CuentaUsuario? = null,
    val errorOperacion: String? = null,
    /** Resultado que se muestra en un Snackbar. */
    val mensaje: String? = null
) {
    val visibles: List<CuentaUsuario>
        get() = if (filtroRol == null) cuentas else cuentas.filter { it.rol == filtroRol }
}
