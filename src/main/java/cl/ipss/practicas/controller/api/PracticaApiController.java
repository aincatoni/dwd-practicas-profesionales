package cl.ipss.practicas.controller.api;

import cl.ipss.practicas.dto.request.PracticaRequest;
import cl.ipss.practicas.dto.response.PracticaResponse;
import cl.ipss.practicas.model.EstadoPractica;
import cl.ipss.practicas.security.SecurityUtils;
import cl.ipss.practicas.service.PracticaService;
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
 * API REST para gestión de prácticas profesionales diferenciada por rol.
 */
@RestController
@RequestMapping("/api/practicas")
@RequiredArgsConstructor
public class PracticaApiController {

    private final PracticaService practicaService;

    @GetMapping
    public List<PracticaResponse> listar(
            @RequestParam(required = false) Long estudianteId,
            @RequestParam(required = false) Long empresaId,
            @RequestParam(required = false) EstadoPractica estado) {
        return practicaService.listar(estudianteId, empresaId, estado, SecurityUtils.obtenerUsuarioActual());
    }

    @GetMapping("/{id}")
    public PracticaResponse obtenerPorId(@PathVariable Long id) {
        return practicaService.obtenerPorId(id, SecurityUtils.obtenerUsuarioActual());
    }

    @PostMapping
    public ResponseEntity<PracticaResponse> crear(@Valid @RequestBody PracticaRequest request) {
        PracticaResponse creada = practicaService.crear(request, SecurityUtils.obtenerUsuarioActual());
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @PutMapping("/{id}")
    public PracticaResponse actualizar(@PathVariable Long id,
                                       @Valid @RequestBody PracticaRequest request) {
        return practicaService.actualizar(id, request, SecurityUtils.obtenerUsuarioActual());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        practicaService.eliminar(id, SecurityUtils.obtenerUsuarioActual());
        return ResponseEntity.noContent().build();
    }
}
