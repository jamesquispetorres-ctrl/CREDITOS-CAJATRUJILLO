package pe.cajatrujillo.creditos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** DTO de petición del CU06 Actualizar estado de solicitud. */
public record CambioEstadoRequest(
        @NotBlank(message = "El nuevo estado es obligatorio") String estado,
        @NotBlank(message = "El comentario es obligatorio")
        @Size(max = 250, message = "El comentario no debe superar 250 caracteres") String comentario) {}
