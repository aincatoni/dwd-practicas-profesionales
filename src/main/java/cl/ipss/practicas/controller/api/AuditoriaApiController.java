package cl.ipss.practicas.controller.api;

import cl.ipss.practicas.dto.response.AuditoriaResponse;
import cl.ipss.practicas.model.AccionAuditoria;
import cl.ipss.practicas.security.SecurityUtils;
import cl.ipss.practicas.service.AuditoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API REST de consulta de bitácora de auditoría en tiempo real (solo profesores).
 */
@RestController
@RequestMapping("/api/auditoria")
@RequiredArgsConstructor
public class AuditoriaApiController {

    private final AuditoriaService auditoriaService;

    @GetMapping
    public List<AuditoriaResponse> listar(
            @RequestParam(required = false) String entidad,
            @RequestParam(required = false) AccionAuditoria accion) {
        return auditoriaService.listar(entidad, accion, SecurityUtils.obtenerUsuarioActual());
    }
}
