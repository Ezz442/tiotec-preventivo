package cl.duoc.tiotec.usuarios.dto;

import java.util.List;

import cl.duoc.tiotec.usuarios.model.Permiso;
import cl.duoc.tiotec.usuarios.model.Rol;
import cl.duoc.tiotec.usuarios.model.Usuario;

/** Lo que sale por la API: nunca incluye la contrasena ni el codigo de recuperacion. */
public record UsuarioResponse(
        Long id,
        String nombre,
        String correo,
        Rol rol,
        List<Permiso> permisos,
        boolean activo,
        long creadoEn) {

    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getCorreo(), u.getRol(),
                List.copyOf(u.getRol().permisos()), u.isActivo(), u.getCreadoEn());
    }
}
