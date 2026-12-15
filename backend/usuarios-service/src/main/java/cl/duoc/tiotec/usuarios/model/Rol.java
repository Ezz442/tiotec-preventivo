package cl.duoc.tiotec.usuarios.model;

import java.util.EnumSet;
import java.util.Set;

import static cl.duoc.tiotec.usuarios.model.Permiso.*;

// #roles de la app y sus permisos (ver docs/TT-34-roles.md)
/** Cada rol declara sus permisos; asi la regla vive en un solo lugar (polimorfismo por rol). */
public enum Rol {
    USUARIO(EnumSet.of(EVALUAR_DISPOSITIVOS, CREAR_SOLICITUDES)),
    TECNICO(EnumSet.of(EVALUAR_DISPOSITIVOS, CREAR_SOLICITUDES, ATENDER_SOLICITUDES)),
    SUPERVISOR(EnumSet.of(EVALUAR_DISPOSITIVOS, CREAR_SOLICITUDES, ATENDER_SOLICITUDES,
            VER_TODAS_LAS_SOLICITUDES, REASIGNAR_SOLICITUDES)),
    ADMINISTRADOR(EnumSet.allOf(Permiso.class));

    private final Set<Permiso> permisos;

    Rol(Set<Permiso> permisos) {
        this.permisos = permisos;
    }

    public Set<Permiso> permisos() {
        return permisos;
    }

    public boolean tiene(Permiso permiso) {
        return permisos.contains(permiso);
    }
}
