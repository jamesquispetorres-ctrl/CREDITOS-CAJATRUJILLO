package pe.cajatrujillo.creditos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** DTO de petición del CU08 Registrar resultado (Aprobada / Rechazada). */
public record ResultadoRequest(
        @NotBlank(message = "El resultado es obligatorio")
        @Pattern(regexp = "Aprobada|Rechazada", message = "El resultado debe ser Aprobada o Rechazada") String resultado,
        @Size(max = 250, message = "El motivo no debe superar 250 caracteres") String motivo) {}
