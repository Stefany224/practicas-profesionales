package cl.ipss.practicas.exception;

public class DatoInvalidoException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    private final String campo;

    public DatoInvalidoException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
