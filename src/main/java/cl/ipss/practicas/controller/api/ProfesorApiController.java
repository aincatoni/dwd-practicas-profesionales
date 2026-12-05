package cl.ipss.practicas.controller.api;

import cl.ipss.practicas.dto.response.ProfesorResponse;
import cl.ipss.practicas.service.ProfesorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API REST para consultar el catálogo de profesores supervisores.
 */
@RestController
@RequestMapping("/api/profesores")
@RequiredArgsConstructor
public class ProfesorApiController {

    private final ProfesorService profesorService;

    @GetMapping
    public List<ProfesorResponse> listar() {
        return profesorService.listar();
    }
}
