package cl.ipss.practicas.audit;

// Un campo que cambio en una operacion, antes queda vacio al crear y despues queda vacio al eliminar
public record CambioCampo(String campo, String antes, String despues) {
}
