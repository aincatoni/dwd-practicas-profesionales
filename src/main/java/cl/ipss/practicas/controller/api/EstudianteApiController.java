package cl.ipss.practicas.controller.api;

import cl.ipss.practicas.dto.response.EstudianteResponse;
import cl.ipss.practicas.security.SecurityUtils;
import cl.ipss.practicas.service.EstudianteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API REST para consultar estudiantes visibles según el rol autenticado.
 */
@RestController
@RequestMapping("/api/estudiantes")
@RequiredArgsConstructor
public class EstudianteApiController {

    private final EstudianteService estudianteService;

    @GetMapping
    public List<EstudianteResponse> listar() {
        return estudianteService.listarVisibles(SecurityUtils.obtenerUsuarioActual());
    }
}
