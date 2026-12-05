package cl.ipss.practicas.dto.request;

import cl.ipss.practicas.model.EstadoPractica;
import cl.ipss.practicas.validation.RangoFechasValido;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Payload de entrada compartido por la API REST y el formulario web de prácticas profesionales.
 */
@Getter
@Setter
@RangoFechasValido
public class PracticaRequest {

    @NotNull(message = "La fecha de inicio es obligatoria.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaInicio;

    @NotNull(message = "La fecha de término es obligatoria.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaTermino;

    @NotBlank(message = "La descripción de actividades es obligatoria.")
    @Size(min = 10, max = 2000, message = "La descripción debe tener entre 10 y 2000 caracteres.")
    private String descripcionActividades;

    @NotNull(message = "Las horas totales son obligatorias.")
    @Min(value = 1, message = "Las horas totales deben ser al menos 1.")
    @Max(value = 2000, message = "Las horas totales no pueden superar las 2000 horas.")
    private Integer horasTotales;

    private EstadoPractica estado = EstadoPractica.REGISTRADA;

    private Long estudianteId;

    @NotNull(message = "Debe seleccionar un profesor supervisor.")
    private Long profesorId;

    @NotNull(message = "Debe seleccionar una empresa.")
    private Long empresaId;

    @NotNull(message = "Debe seleccionar un jefe directo.")
    private Long jefeDirectoId;
}
