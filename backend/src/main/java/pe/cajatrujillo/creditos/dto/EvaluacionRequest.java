package pe.cajatrujillo.creditos.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** DTO de petición del CU07 Registrar evaluación. */
public record EvaluacionRequest(
        @NotNull(message = "La solicitud es obligatoria") Integer idSolicitud,
        @NotNull(message = "La capacidad de pago es obligatoria")
        @DecimalMin(value = "0.00", message = "La capacidad de pago no puede ser negativa") BigDecimal capacidadPago,
        @Size(max = 250, message = "Las observaciones no deben superar 250 caracteres") String observaciones,
        boolean marcarObservada) {}
