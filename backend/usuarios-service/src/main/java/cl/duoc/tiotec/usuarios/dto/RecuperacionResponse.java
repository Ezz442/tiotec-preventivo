package cl.duoc.tiotec.usuarios.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Respuesta al pedir recuperacion. Como el proyecto es academico y no envia correos,
 * el codigo se devuelve en `codigoDemo` (solo si la cuenta existe). En un sistema real iria por correo.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record RecuperacionResponse(String mensaje, String codigoDemo) {
}
