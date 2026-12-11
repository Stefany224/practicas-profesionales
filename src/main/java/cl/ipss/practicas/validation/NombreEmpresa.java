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

// Razon social que acepta letras, numeros y los simbolos que usan las empresas como punto, guion y &
@NotBlank(message = "El nombre de la empresa es obligatorio")
@Size(min = 2, max = 80, message = "El nombre debe tener entre 2 y 80 caracteres")
@Pattern(regexp = "^(?!.*(.)\\1{2})(?=.*\\p{L})[\\p{L}\\d]+(?:[ .&-]{1,2}[\\p{L}\\d]+)*\\.?$",
        message = "El nombre solo puede tener letras, números, punto, guion y &, sin caracteres repetidos")
@Documented
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface NombreEmpresa {

    String message() default "";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
