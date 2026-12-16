package cl.duoc.tiotecpreventivo.domain

// #reglas de acceso por rol (TT-38)
/**
 * TT-38: qué permiso exige cada pantalla. La app oculta los botones y además, si alguien llega a una
 * ruta sin permiso, la navegación lo devuelve a Inicio. Los permisos vienen de la sesión (ver docs/TT-34-roles.md).
 *
 * Sin Android, para probarlo con pruebas JVM.
 */
object AccesoPorRol {

    const val RUTA_USUARIOS = "usuarios"
    const val RUTA_GESTION_CONTENIDOS = "gestion_contenidos"

    const val RUTA_EDITAR_SOLICITUD = "solicitud/{solicitudId}/editar"

    /** Pantallas del flujo de evaluación: mismos textos que las rutas de TioTecApp. */
    private val RUTAS_DE_EVALUACION = setOf(
        "acciones", "dispositivos", "evaluacion/{dispositivoId}", "historial"
    )

    /** Permiso que exige abrir [ruta], o null si cualquier cuenta con sesión puede verla. */
    fun permisoRequerido(ruta: String?): Permiso? = when (ruta) {
        RUTA_USUARIOS -> Permiso.GESTIONAR_USUARIOS
        RUTA_GESTION_CONTENIDOS -> Permiso.GESTIONAR_CONTENIDOS
        RUTA_EDITAR_SOLICITUD -> Permiso.CREAR_SOLICITUDES
        in RUTAS_DE_EVALUACION -> Permiso.EVALUAR_DISPOSITIVOS
        else -> null
    }
}

/**
 * true si la cuenta tiene el permiso. Con sesión nula (previews y pruebas de pantallas sueltas)
 * se permite todo, para no esconder nada donde no hay cuenta.
 */
fun Sesion?.permite(permiso: Permiso): Boolean = this == null || tiene(permiso)
