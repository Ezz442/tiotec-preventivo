package cl.duoc.tiotec.usuarios.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Ingresa tu correo.") String correo,
        @NotBlank(message = "Ingresa tu contrasena.") String contrasena) {

    public LoginRequest {
        correo = correo == null ? null : correo.trim().toLowerCase();
    }
}
