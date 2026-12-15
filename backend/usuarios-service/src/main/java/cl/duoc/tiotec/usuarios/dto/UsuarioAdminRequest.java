package cl.duoc.tiotec.usuarios.dto;

import cl.duoc.tiotec.usuarios.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Cuerpo del administrador para crear (POST) o editar (PUT) un usuario.
 * `contrasena` es obligatoria al crear y se ignora al editar.
 */
public record UsuarioAdminRequest(
        @NotBlank(message = "Ingresa el nombre.")
        @Size(min = 2, max = 40, message = "El nombre debe tener entre 2 y 40 caracteres.")
        String nombre,

        @NotBlank(message = "Ingresa el correo.")
        @Email(message = "Ingresa un correo valido.")
        @Size(max = 80, message = "El correo es demasiado largo.")
        String correo,

        @NotNull(message = "Selecciona un rol.")
        Rol rol,

        Boolean activo,

        @Size(min = 8, max = 64, message = "La contrasena debe tener entre 8 y 64 caracteres.")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).*$", message = "La contrasena debe tener letras y numeros.")
        String contrasena) {

    public UsuarioAdminRequest {
        nombre = nombre == null ? null : nombre.trim().replaceAll("\\s+", " ");
        correo = correo == null ? null : correo.trim().toLowerCase();
    }
}
