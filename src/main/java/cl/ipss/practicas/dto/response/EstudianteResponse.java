package cl.ipss.practicas.dto.response;

import cl.ipss.practicas.model.Estudiante;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class EstudianteResponse {

    private Long id;
    private String rut;
    private String nombreCompleto;
    private String email;
    private String telefono;
    private String username;
    private String carrera;
    private Integer anioEgreso;
    private String seccion;

    public static EstudianteResponse fromEntity(Estudiante e) {
        return EstudianteResponse.builder()
                .id(e.getId())
                .rut(e.getRut())
                .nombreCompleto(e.getNombreCompleto())
                .email(e.getEmail())
                .telefono(e.getTelefono())
                .username(e.getUsername())
                .carrera(e.getCarrera())
                .anioEgreso(e.getAnioEgreso())
                .seccion(e.getSeccion())
                .build();
    }
}
