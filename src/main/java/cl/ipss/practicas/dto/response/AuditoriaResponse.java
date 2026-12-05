package cl.ipss.practicas.dto.response;

import cl.ipss.practicas.model.AccionAuditoria;
import cl.ipss.practicas.model.AuditoriaEvento;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class AuditoriaResponse {

    private Long id;
    private AccionAuditoria accion;
    private String entidad;
    private Long entidadId;
    private String usuarioResponsable;
    private String rolResponsable;
    private LocalDateTime fechaHora;
    private String detalleAnterior;
    private String detalleNuevo;

    public static AuditoriaResponse fromEntity(AuditoriaEvento a) {
        return AuditoriaResponse.builder()
                .id(a.getId())
                .accion(a.getAccion())
                .entidad(a.getEntidad())
                .entidadId(a.getEntidadId())
                .usuarioResponsable(a.getUsuarioResponsable())
                .rolResponsable(a.getRolResponsable())
                .fechaHora(a.getFechaHora())
                .detalleAnterior(a.getDetalleAnterior())
                .detalleNuevo(a.getDetalleNuevo())
                .build();
    }
}
