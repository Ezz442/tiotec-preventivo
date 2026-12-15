package cl.duoc.tiotec.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RecuperacionRequest(
        @NotBlank(message = "Ingresa tu correo.") @Email(message = "Ingresa un correo valido.") String correo) {

    public RecuperacionRequest {
        correo = correo == null ? null : correo.trim().toLowerCase();
    }
}
