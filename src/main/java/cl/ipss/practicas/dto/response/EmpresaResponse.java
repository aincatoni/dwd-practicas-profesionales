package cl.ipss.practicas.dto.response;

import cl.ipss.practicas.model.Empresa;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class EmpresaResponse {

    private Long id;
    private String rutEmpresa;
    private String nombre;
    private String rubro;
    private String direccion;
    private String telefono;
    private String emailContacto;

    public static EmpresaResponse fromEntity(Empresa e) {
        return EmpresaResponse.builder()
                .id(e.getId())
                .rutEmpresa(e.getRutEmpresa())
                .nombre(e.getNombre())
                .rubro(e.getRubro())
                .direccion(e.getDireccion())
                .telefono(e.getTelefono())
                .emailContacto(e.getEmailContacto())
                .build();
    }
}
