package pe.cajatrujillo.creditos.dto;

import java.math.BigDecimal;

/** DTO: cantidad y monto total de solicitudes agrupadas por estado (Dashboard y CU10). */
public record ResumenEstadoDTO(String estado, long cantidad, BigDecimal montoTotal) {}
