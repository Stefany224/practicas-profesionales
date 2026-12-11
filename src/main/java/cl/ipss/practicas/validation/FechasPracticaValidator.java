package cl.ipss.practicas.validation;

import cl.ipss.practicas.dto.PracticaForm;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.Clock;
import java.time.LocalDate;

// FechasPracticaValidator revisa que el termino sea despues del inicio, que dure entre 1 y 12 meses
// y que el inicio no este a mas de un año de hoy ni hacia atras ni hacia adelante
public class FechasPracticaValidator implements ConstraintValidator<FechasPractica, PracticaForm> {

    private final Clock reloj;

    public FechasPracticaValidator() {
        this(Clock.systemDefaultZone());
    }

    FechasPracticaValidator(Clock reloj) {
        this.reloj = reloj;
    }

    @Override
    public boolean isValid(PracticaForm form, ConstraintValidatorContext context) {
        LocalDate inicio = form.getFechaInicio();
        LocalDate termino = form.getFechaTermino();
        if (inicio == null || termino == null) {
            return true;
        }
        LocalDate hoy = LocalDate.now(reloj);
        context.disableDefaultConstraintViolation();
        if (inicio.isBefore(hoy.minusYears(1)) || inicio.isAfter(hoy.plusYears(1))) {
            return error(context, "fechaInicio", "La fecha de inicio debe estar dentro de un año desde hoy");
        }
        if (!termino.isAfter(inicio)) {
            return error(context, "fechaTermino", "La fecha de término debe ser posterior a la de inicio");
        }
        if (termino.isBefore(inicio.plusMonths(1)) || termino.isAfter(inicio.plusMonths(12))) {
            return error(context, "fechaTermino", "La práctica debe durar entre 1 y 12 meses");
        }
        return true;
    }

    private boolean error(ConstraintValidatorContext context, String campo, String mensaje) {
        context.buildConstraintViolationWithTemplate(mensaje).addPropertyNode(campo).addConstraintViolation();
        return false;
    }
}
