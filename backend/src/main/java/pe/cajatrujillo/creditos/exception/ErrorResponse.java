package pe.cajatrujillo.creditos.exception;

import java.time.LocalDateTime;
import java.util.Map;

/** Formato único de error que recibe el frontend. */
public record ErrorResponse(LocalDateTime fecha, int estado, String mensaje, Map<String, String> errores) {
    public static ErrorResponse of(int estado, String mensaje) {
        return new ErrorResponse(LocalDateTime.now(), estado, mensaje, Map.of());
    }
}
