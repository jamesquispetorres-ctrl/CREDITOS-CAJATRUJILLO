package pe.cajatrujillo.creditos.exception;

/** Usuario o contraseña incorrectos, o usuario inactivo (HTTP 401). */
public class CredencialesInvalidasException extends RuntimeException {
    public CredencialesInvalidasException(String mensaje) { super(mensaje); }
}
