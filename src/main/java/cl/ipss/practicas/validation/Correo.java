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

// Correo con forma real, el usuario y el dominio deben tener letras y no se aceptan caracteres repetidos 3 veces seguidas
@NotBlank(message = "El correo es obligatorio")
@Size(max = 120, message = "El correo no puede superar los 120 caracteres")
@Pattern(regexp = "^(?!.*([a-z0-9])\\1{2})(?=[^@]*[a-z])(?=[^@]*@[^.]*[a-z])[a-z0-9]+(?:[._+-][a-z0-9]+)*"
        + "@[a-z0-9]+(?:-[a-z0-9]+)*(?:\\.[a-z0-9]+(?:-[a-z0-9]+)*)*\\.[a-z]{2,}$",
        message = "Ingresa un correo válido, por ejemplo nombre@correo.cl")
@Documented
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface Correo {

    String message() default "";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
