package cl.ipss.practicas.dto.response;

import cl.ipss.practicas.model.EstadoPractica;
import cl.ipss.practicas.model.PracticaProfesional;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Vista de salida completa de una práctica profesional, libre de proxies lazy de Hibernate.
 */
@Getter
@Builder
public class PracticaResponse {

    private Long id;
    private LocalDate fechaInicio;
    private LocalDate fechaTermino;
    private String descripcionActividades;
    private Integer horasTotales;
    private EstadoPractica estado;

    private Long estudianteId;
    private String estudianteRut;
    private String estudianteNombre;
    private String estudianteCarrera;
    private String estudianteEmail;
    private String estudianteTelefono;
    private Integer estudianteAnioEgreso;
    private String estudianteSeccion;

    private Long profesorId;
    private String profesorNombre;
    private String profesorDepartamento;
    private String profesorEspecialidad;
    private String profesorTitulo;
    private String profesorEmail;

    private Long empresaId;
    private String empresaRut;
    private String empresaNombre;
    private String empresaRubro;
    private String empresaDireccion;
    private String empresaTelefono;
    private String empresaEmail;

    private Long jefeDirectoId;
    private String jefeDirectoNombre;
    private String jefeDirectoCargo;
    private String jefeDirectoTelefono;
    private String jefeDirectoEmail;

    private LocalDateTime creadoEn;
    private LocalDateTime actualizadoEn;
    private String creadoPor;
    private String actualizadoPor;

    public static PracticaResponse fromEntity(PracticaProfesional p) {
        return PracticaResponse.builder()
                .id(p.getId())
                .fechaInicio(p.getFechaInicio())
                .fechaTermino(p.getFechaTermino())
                .descripcionActividades(p.getDescripcionActividades())
                .horasTotales(p.getHorasTotales())
                .estado(p.getEstado())
                .estudianteId(p.getEstudiante().getId())
                .estudianteRut(p.getEstudiante().getRut())
                .estudianteNombre(p.getEstudiante().getNombreCompleto())
                .estudianteCarrera(p.getEstudiante().getCarrera())
                .estudianteEmail(p.getEstudiante().getEmail())
                .estudianteTelefono(p.getEstudiante().getTelefono())
                .estudianteAnioEgreso(p.getEstudiante().getAnioEgreso())
                .estudianteSeccion(p.getEstudiante().getSeccion())
                .profesorId(p.getProfesorSupervisor().getId())
                .profesorNombre(p.getProfesorSupervisor().getNombreCompleto())
                .profesorDepartamento(p.getProfesorSupervisor().getDepartamento())
                .profesorEspecialidad(p.getProfesorSupervisor().getEspecialidad())
                .profesorTitulo(p.getProfesorSupervisor().getTituloProfesional())
                .profesorEmail(p.getProfesorSupervisor().getEmail())
                .empresaId(p.getEmpresa().getId())
                .empresaRut(p.getEmpresa().getRutEmpresa())
                .empresaNombre(p.getEmpresa().getNombre())
                .empresaRubro(p.getEmpresa().getRubro())
                .empresaDireccion(p.getEmpresa().getDireccion())
                .empresaTelefono(p.getEmpresa().getTelefono())
                .empresaEmail(p.getEmpresa().getEmailContacto())
                .jefeDirectoId(p.getJefeDirecto().getId())
                .jefeDirectoNombre(p.getJefeDirecto().getNombreCompleto())
                .jefeDirectoCargo(p.getJefeDirecto().getCargo())
                .jefeDirectoTelefono(p.getJefeDirecto().getTelefono())
                .jefeDirectoEmail(p.getJefeDirecto().getEmail())
                .creadoEn(p.getCreadoEn())
                .actualizadoEn(p.getActualizadoEn())
                .creadoPor(p.getCreadoPor())
                .actualizadoPor(p.getActualizadoPor())
                .build();
    }
}
