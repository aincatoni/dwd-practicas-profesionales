package cl.ipss.practicas.controller.api;

import cl.ipss.practicas.dto.request.EmpresaRequest;
import cl.ipss.practicas.dto.response.EmpresaResponse;
import cl.ipss.practicas.security.SecurityUtils;
import cl.ipss.practicas.service.EmpresaService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API REST para consulta y administración de empresas receptoras.
 */
@RestController
@RequestMapping("/api/empresas")
@RequiredArgsConstructor
public class EmpresaApiController {

    private final EmpresaService empresaService;

    @GetMapping
    public List<EmpresaResponse> listar() {
        return empresaService.listar();
    }

    @GetMapping("/{id}")
    public EmpresaResponse obtenerPorId(@PathVariable Long id) {
        return empresaService.obtenerPorId(id);
    }

    @PostMapping
    public ResponseEntity<EmpresaResponse> crear(@Valid @RequestBody EmpresaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(empresaService.crear(request, SecurityUtils.obtenerUsuarioActual()));
    }

    @PutMapping("/{id}")
    public EmpresaResponse actualizar(@PathVariable Long id,
                                      @Valid @RequestBody EmpresaRequest request) {
        return empresaService.actualizar(id, request, SecurityUtils.obtenerUsuarioActual());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        empresaService.eliminar(id, SecurityUtils.obtenerUsuarioActual());
        return ResponseEntity.noContent().build();
    }
}
