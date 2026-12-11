package cl.ipss.practicas.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Telefono que Formatos deja como X XXXX XXXX, si no calza es porque no tenia 8 o 9 digitos
@NotBlank(message = "El teléfono es obligatorio")
@Pattern(regexp = "^\\d \\d{4} \\d{4}$", message = "El teléfono debe tener 8 o 9 dígitos, por ejemplo 9 1234 5678")
@Documented
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface Telefono {

    String message() default "";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
