package cl.ipss.practicas.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Valida que el texto corresponda a un RUT chileno con dígito verificador válido (módulo 11).
 */
@Documented
@Constraint(validatedBy = RutChilenoValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface RutChileno {

    String message() default "El RUT ingresado no es válido (ej: 12.345.678-5 o 12345678-5).";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
