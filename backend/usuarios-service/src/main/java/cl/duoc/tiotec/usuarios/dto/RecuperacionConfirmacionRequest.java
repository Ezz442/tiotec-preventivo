package cl.duoc.tiotec.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RecuperacionConfirmacionRequest(
        @NotBlank(message = "Ingresa tu correo.") @Email(message = "Ingresa un correo valido.") String correo,

        @NotBlank(message = "Ingresa el codigo.")
        @Pattern(regexp = "^\\d{6}$", message = "El codigo tiene 6 digitos.")
        String codigo,

        @NotBlank(message = "Ingresa la nueva contrasena.")
        @Size(min = 8, max = 64, message = "La contrasena debe tener entre 8 y 64 caracteres.")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).*$", message = "La contrasena debe tener letras y numeros.")
        String nueva) {

    public RecuperacionConfirmacionRequest {
        correo = correo == null ? null : correo.trim().toLowerCase();
    }
}
