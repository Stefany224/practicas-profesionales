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

// Direccion con calle y numero, debe tener al menos una letra y un numero
@NotBlank(message = "La dirección es obligatoria")
@Size(min = 5, max = 120, message = "La dirección debe tener entre 5 y 120 caracteres")
@Pattern(regexp = "^(?!.*(.)\\1{3})(?=.*\\p{L})(?=.*\\d)[\\p{L}\\d .,#°-]+$",
        message = "Escribe calle y número, por ejemplo Av. Grecia 1200, sin símbolos raros")
@Documented
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface Direccion {

    String message() default "";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
