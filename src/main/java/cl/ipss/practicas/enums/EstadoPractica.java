package cl.ipss.practicas.enums;

import java.time.LocalDate;

// Estado de una practica, no se guarda porque se calcula con las fechas y asi nunca queda desactualizado
public enum EstadoPractica {
    POR_INICIAR("Por iniciar"),
    EN_CURSO("En curso"),
    FINALIZADA("Finalizada");

    private final String etiqueta;

    EstadoPractica(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static EstadoPractica segun(LocalDate inicio, LocalDate termino, LocalDate hoy) {
        if (hoy.isBefore(inicio)) {
            return POR_INICIAR;
        }
        return hoy.isAfter(termino) ? FINALIZADA : EN_CURSO;
    }
}
