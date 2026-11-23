package pe.cajatrujillo.creditos.exception;

/** Violación de una regla de negocio (responde HTTP 400 / 409). */
public class NegocioException extends RuntimeException {
    private final boolean conflicto;

    public NegocioException(String mensaje) { this(mensaje, false); }
    public NegocioException(String mensaje, boolean conflicto) {
        super(mensaje);
        this.conflicto = conflicto;
    }

    /** true cuando el error es por un dato duplicado o un estado incompatible (HTTP 409). */
    public boolean isConflicto() { return conflicto; }
}
