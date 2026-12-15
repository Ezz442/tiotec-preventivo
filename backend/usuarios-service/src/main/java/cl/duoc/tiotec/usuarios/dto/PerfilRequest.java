package cl.duoc.tiotec.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Editar nombre y correo del perfil. */
public record PerfilRequest(
        @NotBlank(message = "Ingresa tu nombre.")
        @Size(min = 2, max = 40, message = "El nombre debe tener entre 2 y 40 caracteres.")
        String nombre,

        @NotBlank(message = "Ingresa tu correo.")
        @Email(message = "Ingresa un correo valido.")
        @Size(max = 80, message = "El correo es demasiado largo.")
        String correo) {

    public PerfilRequest {
        nombre = nombre == null ? null : nombre.trim().replaceAll("\\s+", " ");
        correo = correo == null ? null : correo.trim().toLowerCase();
    }
}
