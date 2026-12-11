package cl.ipss.practicas.exception;

public class PracticaModificadaException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    public PracticaModificadaException() {
        super("Otra persona modificó esta práctica mientras la editabas. Revisa los datos actuales y vuelve a intentarlo.");
    }
}
