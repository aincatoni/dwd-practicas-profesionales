package cl.ipss.practicas.dto.response;

import cl.ipss.practicas.model.JefeDirecto;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class JefeDirectoResponse {

    private Long id;
    private String nombreCompleto;
    private String cargo;
    private String telefono;
    private String email;
    private Long empresaId;
    private String empresaNombre;

    public static JefeDirectoResponse fromEntity(JefeDirecto j) {
        return JefeDirectoResponse.builder()
                .id(j.getId())
                .nombreCompleto(j.getNombreCompleto())
                .cargo(j.getCargo())
                .telefono(j.getTelefono())
                .email(j.getEmail())
                .empresaId(j.getEmpresa().getId())
                .empresaNombre(j.getEmpresa().getNombre())
                .build();
    }
}
