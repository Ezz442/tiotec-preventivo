package cl.duoc.tiotec.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Registro publico: siempre crea un usuario con rol USUARIO. */
public record RegistroRequest(
        // #validacion del registro
        @NotBlank(message = "Ingresa tu nombre.")
        @Size(min = 2, max = 40, message = "El nombre debe tener entre 2 y 40 caracteres.")
        String nombre,

        @NotBlank(message = "Ingresa tu correo.")
        @Email(message = "Ingresa un correo valido.")
        @Size(max = 80, message = "El correo es demasiado largo.")
        String correo,

        @NotBlank(message = "Ingresa una contrasena.")
        @Size(min = 8, max = 64, message = "La contrasena debe tener entre 8 y 64 caracteres.")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).*$", message = "La contrasena debe tener letras y numeros.")
        String contrasena) {

    public RegistroRequest {
        nombre = nombre == null ? null : nombre.trim().replaceAll("\\s+", " ");
        correo = correo == null ? null : correo.trim().toLowerCase();
    }
}
