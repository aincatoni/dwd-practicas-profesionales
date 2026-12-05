package cl.ipss.practicas.validation;

import cl.ipss.practicas.dto.request.EmpresaRequest;
import cl.ipss.practicas.dto.request.PracticaRequest;
import cl.ipss.practicas.model.EstadoPractica;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ValidacionDominioTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void rutChilenoDebeAceptarFormatosValidosYRechazarDigitoVerificadorIncorrecto() {
        EmpresaRequest validoConPuntos = crearEmpresa("76.543.210-3");
        EmpresaRequest validoConK = crearEmpresa("11111112-k");
        EmpresaRequest invalidoDv = crearEmpresa("76.543.210-9");
        EmpresaRequest invalidoFormato = crearEmpresa("ABC-1");

        assertThat(validator.validate(validoConPuntos)).isEmpty();
        assertThat(validator.validate(validoConK)).isEmpty();

        Set<ConstraintViolation<EmpresaRequest>> erroresDv = validator.validate(invalidoDv);
        assertThat(erroresDv).anyMatch(v -> v.getPropertyPath().toString().equals("rutEmpresa"));

        Set<ConstraintViolation<EmpresaRequest>> erroresFormato = validator.validate(invalidoFormato);
        assertThat(erroresFormato).anyMatch(v -> v.getPropertyPath().toString().equals("rutEmpresa"));
    }

    @Test
    void rangoFechasValidoDebeExigirFechaTerminoPosteriorAInicio() {
        PracticaRequest valido = crearPractica(LocalDate.of(2026, 1, 10), LocalDate.of(2026, 3, 10));
        PracticaRequest mismoDia = crearPractica(LocalDate.of(2026, 1, 10), LocalDate.of(2026, 1, 10));
        PracticaRequest invertido = crearPractica(LocalDate.of(2026, 3, 10), LocalDate.of(2026, 1, 10));

        assertThat(validator.validate(valido)).isEmpty();

        assertThat(validator.validate(mismoDia))
                .anyMatch(v -> v.getPropertyPath().toString().equals("fechaTermino"));
        assertThat(validator.validate(invertido))
                .anyMatch(v -> v.getPropertyPath().toString().equals("fechaTermino"));
    }

    private EmpresaRequest crearEmpresa(String rut) {
        EmpresaRequest req = new EmpresaRequest();
        req.setRutEmpresa(rut);
        req.setNombre("TechSur SpA");
        req.setRubro("Tecnologia");
        req.setDireccion("Av. Providencia 1000");
        req.setTelefono("+56223334444");
        req.setEmailContacto("contacto@techsur.cl");
        return req;
    }

    private PracticaRequest crearPractica(LocalDate inicio, LocalDate termino) {
        PracticaRequest req = new PracticaRequest();
        req.setFechaInicio(inicio);
        req.setFechaTermino(termino);
        req.setDescripcionActividades("Desarrollo de endpoints REST y pruebas de integracion.");
        req.setHorasTotales(360);
        req.setEstado(EstadoPractica.REGISTRADA);
        req.setEstudianteId(1L);
        req.setProfesorId(2L);
        req.setEmpresaId(3L);
        req.setJefeDirectoId(4L);
        return req;
    }
}
