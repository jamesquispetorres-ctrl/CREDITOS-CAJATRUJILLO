package pe.cajatrujillo.creditos.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** DTO de petición del CU04 Registrar solicitud de crédito. */
public record SolicitudRequest(
        @NotNull(message = "Debe seleccionar un cliente")
        Integer idCliente,

        @NotBlank(message = "El tipo de crédito es obligatorio")
        @Size(max = 40, message = "El tipo de crédito no debe superar 40 caracteres")
        String tipoCredito,

        @NotNull(message = "El monto es obligatorio")
        @DecimalMin(value = "300.00", message = "El monto mínimo es S/ 300.00")
        @DecimalMax(value = "500000.00", message = "El monto máximo es S/ 500,000.00")
        BigDecimal monto,

        @NotNull(message = "El plazo es obligatorio")
        @Min(value = 1, message = "El plazo mínimo es 1 mes")
        @Max(value = 240, message = "El plazo máximo es 240 meses")
        Integer plazoMeses) {}
