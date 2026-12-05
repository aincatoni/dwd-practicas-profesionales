package cl.ipss.practicas.controller.api;

import cl.ipss.practicas.dto.request.JefeDirectoRequest;
import cl.ipss.practicas.dto.response.JefeDirectoResponse;
import cl.ipss.practicas.security.SecurityUtils;
import cl.ipss.practicas.service.JefeDirectoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API REST para consulta y administración de jefes directos.
 */
@RestController
@RequestMapping("/api/jefes-directos")
@RequiredArgsConstructor
public class JefeDirectoApiController {

    private final JefeDirectoService jefeDirectoService;

    @GetMapping
    public List<JefeDirectoResponse> listar(@RequestParam(required = false) Long empresaId) {
        return jefeDirectoService.listar(empresaId);
    }

    @GetMapping("/{id}")
    public JefeDirectoResponse obtenerPorId(@PathVariable Long id) {
        return jefeDirectoService.obtenerPorId(id);
    }

    @PostMapping
    public ResponseEntity<JefeDirectoResponse> crear(@Valid @RequestBody JefeDirectoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(jefeDirectoService.crear(request, SecurityUtils.obtenerUsuarioActual()));
    }

    @PutMapping("/{id}")
    public JefeDirectoResponse actualizar(@PathVariable Long id,
                                          @Valid @RequestBody JefeDirectoRequest request) {
        return jefeDirectoService.actualizar(id, request, SecurityUtils.obtenerUsuarioActual());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        jefeDirectoService.eliminar(id, SecurityUtils.obtenerUsuarioActual());
        return ResponseEntity.noContent().build();
    }
}
