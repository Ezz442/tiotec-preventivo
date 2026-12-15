package cl.duoc.tiotec.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CambioContrasenaRequest(
        @NotBlank(message = "Ingresa tu contrasena actual.") String actual,

        @NotBlank(message = "Ingresa la nueva contrasena.")
        @Size(min = 8, max = 64, message = "La contrasena debe tener entre 8 y 64 caracteres.")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).*$", message = "La contrasena debe tener letras y numeros.")
        String nueva) {
}
