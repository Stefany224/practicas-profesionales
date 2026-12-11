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

// Descripcion de actividades con palabras de verdad, sin simbolos raros ni caracteres repetidos
@NotBlank(message = "La descripción de las actividades es obligatoria")
@Size(min = 20, max = 500, message = "La descripción debe tener entre 20 y 500 caracteres")
@Pattern(regexp = "(?s)^(?!.*(.)\\1{3})(?=(?:.*\\p{L}){3})[\\p{L}\\d\\s.,;:¡!¿?()'\"-]+$",
        message = "Escribe las actividades con letras, números y puntuación común, sin caracteres repetidos")
@Documented
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface Descripcion {

    String message() default "";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
