package cl.ipss.practicas.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RutChilenoValidator implements ConstraintValidator<RutChileno, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // @NotBlank se encarga de la obligatoriedad.
        }
        return RutUtils.esValido(value);
    }
}
