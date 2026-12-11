package cl.ipss.practicas.enums;

public enum Carrera {
    ADMINISTRACION("Administración"),
    ELECTRICIDAD("Electricidad"),
    MECANICA_AUTOMOTRIZ("Mecánica Automotriz"),
    PROGRAMACION("Programación");

    private final String etiqueta;

    Carrera(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
