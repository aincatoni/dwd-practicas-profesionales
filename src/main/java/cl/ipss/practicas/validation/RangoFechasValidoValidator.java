package cl.ipss.practicas.validation;

import cl.ipss.practicas.dto.request.PracticaRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RangoFechasValidoValidator implements ConstraintValidator<RangoFechasValido, PracticaRequest> {

    @Override
    public boolean isValid(PracticaRequest value, ConstraintValidatorContext context) {
        if (value == null || value.getFechaInicio() == null || value.getFechaTermino() == null) {
            return true;
        }
        boolean valido = value.getFechaTermino().isAfter(value.getFechaInicio());
        if (!valido) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                    .addPropertyNode("fechaTermino")
                    .addConstraintViolation();
        }
        return valido;
    }
}
