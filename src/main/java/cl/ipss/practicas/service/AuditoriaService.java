package cl.ipss.practicas.service;

import cl.ipss.practicas.dto.response.AuditoriaResponse;
import cl.ipss.practicas.exception.AccesoDenegadoNegocioException;
import cl.ipss.practicas.model.AccionAuditoria;
import cl.ipss.practicas.repository.AuditoriaEventoRepository;
import cl.ipss.practicas.security.UsuarioActual;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuditoriaService {

    private final AuditoriaEventoRepository auditoriaRepository;

    public List<AuditoriaResponse> listar(String entidad, AccionAuditoria accion, UsuarioActual actor) {
        if (!actor.esProfesor()) {
            throw new AccesoDenegadoNegocioException("Solo los profesores supervisores pueden consultar la auditoría.");
        }
        String entidadNormalizada = (entidad != null && !entidad.isBlank()) ? entidad.trim() : null;
        return auditoriaRepository.buscarConFiltros(entidadNormalizada, accion).stream()
                .map(AuditoriaResponse::fromEntity)
                .toList();
    }
}
