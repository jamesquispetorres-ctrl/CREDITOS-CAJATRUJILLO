package pe.cajatrujillo.creditos.dto;

import java.time.LocalDate;

/** DTO: criterios de búsqueda de solicitudes (CU05 / CU10). Todos opcionales. */
public record FiltroSolicitud(String estado, LocalDate desde, LocalDate hasta, String cliente) {
    public static FiltroSolicitud vacio() { return new FiltroSolicitud(null, null, null, null); }
}
