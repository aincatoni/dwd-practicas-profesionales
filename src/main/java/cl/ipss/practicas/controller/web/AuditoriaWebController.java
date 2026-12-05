package cl.ipss.practicas.controller.web;

import cl.ipss.practicas.model.AccionAuditoria;
import cl.ipss.practicas.security.SecurityUtils;
import cl.ipss.practicas.service.AuditoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controlador Web MVC para la bitácora de auditoría en tiempo real (solo profesores).
 */
@Controller
@RequestMapping("/auditoria")
@RequiredArgsConstructor
public class AuditoriaWebController {

    private final AuditoriaService auditoriaService;

    @GetMapping
    public String listar(@RequestParam(required = false) String entidad,
                         @RequestParam(required = false) AccionAuditoria accion,
                         Model model) {
        model.addAttribute("eventos", auditoriaService.listar(entidad, accion, SecurityUtils.obtenerUsuarioActual()));
        model.addAttribute("filtroEntidad", entidad);
        model.addAttribute("filtroAccion", accion);
        model.addAttribute("acciones", AccionAuditoria.values());
        return "auditoria/lista";
    }
}
