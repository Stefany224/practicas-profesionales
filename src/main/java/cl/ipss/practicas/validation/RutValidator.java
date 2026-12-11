package cl.ipss.practicas.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RutValidator implements ConstraintValidator<Rut, String> {

    @Override
    public boolean isValid(String rut, ConstraintValidatorContext context) {
        // el vacio lo revisa NotBlank para no mostrar dos errores
        if (rut == null || rut.isBlank()) {
            return true;
        }
        if (!rut.matches("^\\d{7,8}-[\\dK]$")) {
            return false;
        }
        String numero = rut.substring(0, rut.length() - 2);
        // un rut con todos los numeros iguales como 11111111-1 tiene digito valido pero no es real
        if (numero.chars().distinct().count() == 1) {
            return false;
        }
        return digitoVerificador(numero) == rut.charAt(rut.length() - 1);
    }

    static char digitoVerificador(String numero) {
        int suma = 0;
        int factor = 2;
        for (int i = numero.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(numero.charAt(i)) * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int resto = 11 - suma % 11;
        if (resto == 11) {
            return '0';
        }
        return resto == 10 ? 'K' : Character.forDigit(resto, 10);
    }
}
