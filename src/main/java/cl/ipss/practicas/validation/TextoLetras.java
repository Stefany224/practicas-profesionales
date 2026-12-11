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

// Textos cortos como rubro, cargo o comuna, solo letras y espacios sin repetir una letra 3 veces seguidas
@NotBlank(message = "Este campo es obligatorio")
@Size(min = 3, max = 60, message = "Debe tener entre 3 y 60 caracteres")
@Pattern(regexp = "^(?!.*(\\p{L})\\1{2})\\p{L}+(?: \\p{L}+)*$",
        message = "Solo puede tener letras separadas por un espacio, sin repetir una letra 3 veces seguidas")
@Documented
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface TextoLetras {

    String message() default "";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
