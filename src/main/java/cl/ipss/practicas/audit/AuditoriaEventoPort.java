package cl.ipss.practicas.audit;

import cl.ipss.practicas.model.AccionAuditoria;
import cl.ipss.practicas.security.UsuarioActual;

/**
 * Puerto de auditoría en tiempo real.
 * Permite desacoplar la lógica de negocio del motor de persistencia (MySQL o MongoDB).
 */
public interface AuditoriaEventoPort {

    void registrar(AccionAuditoria accion,
                   String entidad,
                   Long entidadId,
                   UsuarioActual actor,
                   String detalleAnterior,
                   String detalleNuevo);
}
