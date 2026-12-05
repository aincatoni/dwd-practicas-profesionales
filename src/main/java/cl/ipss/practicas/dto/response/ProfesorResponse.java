package cl.ipss.practicas.dto.response;

import cl.ipss.practicas.model.ProfesorSupervisor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ProfesorResponse {

    private Long id;
    private String rut;
    private String nombreCompleto;
    private String email;
    private String telefono;
    private String departamento;
    private String especialidad;
    private String tituloProfesional;

    public static ProfesorResponse fromEntity(ProfesorSupervisor p) {
        return ProfesorResponse.builder()
                .id(p.getId())
                .rut(p.getRut())
                .nombreCompleto(p.getNombreCompleto())
                .email(p.getEmail())
                .telefono(p.getTelefono())
                .departamento(p.getDepartamento())
                .especialidad(p.getEspecialidad())
                .tituloProfesional(p.getTituloProfesional())
                .build();
    }
}
