package cl.ipss.practicas.validation;

public final class Formatos {

    private Formatos() {
    }

    // Deja solo los numeros, si son 8 le agrega el 9 adelante y si son 9 les pone los espacios
    public static String telefono(String texto) {
        if (texto == null) {
            return null;
        }
        String digitos = texto.replaceAll("\\D", "");
        if (digitos.length() == 8) {
            digitos = "9" + digitos;
        }
        if (digitos.length() == 9) {
            return digitos.charAt(0) + " " + digitos.substring(1, 5) + " " + digitos.substring(5);
        }
        // si no son 8 o 9 digitos se deja como venia para que la validacion muestre el error
        return texto;
    }

    // Quita puntos y espacios y deja la K en mayuscula, asi 21.456.789-k queda 21456789-K
    public static String rut(String texto) {
        if (texto == null) {
            return null;
        }
        return texto.replaceAll("[.\\s]", "").toUpperCase();
    }

    public static String correo(String texto) {
        return texto == null ? null : texto.toLowerCase();
    }
}
