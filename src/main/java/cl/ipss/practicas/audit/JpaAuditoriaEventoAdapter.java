package cl.ipss.practicas.audit;

import cl.ipss.practicas.model.AccionAuditoria;
import cl.ipss.practicas.model.AuditoriaEvento;
import cl.ipss.practicas.repository.AuditoriaEventoRepository;
import cl.ipss.practicas.security.UsuarioActual;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Adaptador JPA que persiste eventos de auditoría dentro de la misma transacción del caso de uso.
 */
@Component
@RequiredArgsConstructor
public class JpaAuditoriaEventoAdapter implements AuditoriaEventoPort {

    private final AuditoriaEventoRepository auditoriaRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public void registrar(AccionAuditoria accion,
                          String entidad,
                          Long entidadId,
                          UsuarioActual actor,
                          String detalleAnterior,
                          String detalleNuevo) {
        AuditoriaEvento evento = new AuditoriaEvento();
        evento.setAccion(accion);
        evento.setEntidad(entidad);
        evento.setEntidadId(entidadId);
        evento.setUsuarioResponsable(actor != null ? actor.username() : "sistema");
        evento.setRolResponsable(actor != null ? actor.rol().name() : "SISTEMA");
        evento.setFechaHora(LocalDateTime.now());
        evento.setDetalleAnterior(detalleAnterior);
        evento.setDetalleNuevo(detalleNuevo);
        auditoriaRepository.save(evento);
    }
}
