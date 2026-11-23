package pe.cajatrujillo.creditos.model;

import java.util.List;
import java.util.Map;

/**
 * MODELO (MVC): reglas del ciclo de vida de una solicitud.
 * Registrada → En evaluación → Observada → Aprobada / Rechazada.
 * Aprobada y Rechazada son estados cerrados (no admiten más cambios).
 */
public final class EstadoSolicitud {
    public static final String REGISTRADA = "Registrada";
    public static final String EN_EVALUACION = "En evaluación";
    public static final String OBSERVADA = "Observada";
    public static final String APROBADA = "Aprobada";
    public static final String RECHAZADA = "Rechazada";

    public static final List<String> TODOS = List.of(REGISTRADA, EN_EVALUACION, OBSERVADA, APROBADA, RECHAZADA);

    /** Transiciones permitidas en el cambio manual de estado (CU06). Aprobar/Rechazar solo por CU08. */
    private static final Map<String, List<String>> TRANSICIONES_MANUALES = Map.of(
            REGISTRADA, List.of(EN_EVALUACION, OBSERVADA),
            EN_EVALUACION, List.of(OBSERVADA),
            OBSERVADA, List.of(EN_EVALUACION, REGISTRADA),
            APROBADA, List.of(),
            RECHAZADA, List.of());

    private EstadoSolicitud() {}

    public static boolean esValido(String estado) { return TODOS.contains(estado); }

    public static boolean esCerrado(String estado) { return APROBADA.equals(estado) || RECHAZADA.equals(estado); }

    public static List<String> siguientesManuales(String estadoActual) {
        return TRANSICIONES_MANUALES.getOrDefault(estadoActual, List.of());
    }

    public static boolean puedeCambiarManualmente(String actual, String nuevo) {
        return siguientesManuales(actual).contains(nuevo);
    }
}
