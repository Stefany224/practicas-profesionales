package cl.ipss.practicas.exception;

public abstract class ReglaNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    protected ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
