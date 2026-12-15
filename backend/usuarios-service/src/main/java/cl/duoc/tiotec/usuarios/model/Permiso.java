package cl.duoc.tiotec.usuarios.model;

/** Acciones que un rol puede realizar. La app las usa para mostrar u ocultar pantallas. */
public enum Permiso {
    EVALUAR_DISPOSITIVOS,
    CREAR_SOLICITUDES,
    ATENDER_SOLICITUDES,
    VER_TODAS_LAS_SOLICITUDES,
    REASIGNAR_SOLICITUDES,
    GESTIONAR_CONTENIDOS,
    GESTIONAR_USUARIOS
}
