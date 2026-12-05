package cl.ipss.practicas.service;

import cl.ipss.practicas.audit.AuditoriaEventoPort;
import cl.ipss.practicas.dto.request.EmpresaRequest;
import cl.ipss.practicas.dto.response.EmpresaResponse;
import cl.ipss.practicas.exception.AccesoDenegadoNegocioException;
import cl.ipss.practicas.exception.ConflictoNegocioException;
import cl.ipss.practicas.exception.RecursoNoEncontradoException;
import cl.ipss.practicas.model.AccionAuditoria;
import cl.ipss.practicas.model.Empresa;
import cl.ipss.practicas.repository.EmpresaRepository;
import cl.ipss.practicas.repository.JefeDirectoRepository;
import cl.ipss.practicas.repository.PracticaProfesionalRepository;
import cl.ipss.practicas.security.UsuarioActual;
import cl.ipss.practicas.validation.RutUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio para consulta y administración de empresas receptoras.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmpresaService {

    private final EmpresaRepository empresaRepository;
    private final JefeDirectoRepository jefeDirectoRepository;
    private final PracticaProfesionalRepository practicaRepository;
    private final AuditoriaEventoPort auditoriaPort;

    public List<EmpresaResponse> listar() {
        return empresaRepository.findAllByOrderByNombreAsc().stream()
                .map(EmpresaResponse::fromEntity)
                .toList();
    }

    public EmpresaResponse obtenerPorId(Long id) {
        return EmpresaResponse.fromEntity(buscarEmpresa(id));
    }

    @Transactional(rollbackFor = Exception.class)
    public EmpresaResponse crear(EmpresaRequest request, UsuarioActual actor) {
        exigirProfesor(actor);
        String rutNormalizado = RutUtils.normalizar(request.getRutEmpresa());
        if (empresaRepository.existsByRutEmpresa(rutNormalizado)) {
            throw new ConflictoNegocioException("Ya existe una empresa registrada con el RUT " + rutNormalizado + ".");
        }

        Empresa empresa = new Empresa();
        aplicarDatos(empresa, request, rutNormalizado);
        Empresa guardada = empresaRepository.save(empresa);

        auditoriaPort.registrar(
                AccionAuditoria.CREAR,
                "Empresa",
                guardada.getId(),
                actor,
                null,
                resumir(guardada)
        );
        return EmpresaResponse.fromEntity(guardada);
    }

    @Transactional(rollbackFor = Exception.class)
    public EmpresaResponse actualizar(Long id, EmpresaRequest request, UsuarioActual actor) {
        exigirProfesor(actor);
        Empresa empresa = buscarEmpresa(id);
        String rutNormalizado = RutUtils.normalizar(request.getRutEmpresa());
        if (empresaRepository.existsByRutEmpresaAndIdNot(rutNormalizado, id)) {
            throw new ConflictoNegocioException("Ya existe otra empresa registrada con el RUT " + rutNormalizado + ".");
        }

        String anterior = resumir(empresa);
        aplicarDatos(empresa, request, rutNormalizado);
        Empresa actualizada = empresaRepository.save(empresa);

        auditoriaPort.registrar(
                AccionAuditoria.ACTUALIZAR,
                "Empresa",
                actualizada.getId(),
                actor,
                anterior,
                resumir(actualizada)
        );
        return EmpresaResponse.fromEntity(actualizada);
    }

    @Transactional(rollbackFor = Exception.class)
    public void eliminar(Long id, UsuarioActual actor) {
        exigirProfesor(actor);
        Empresa empresa = buscarEmpresa(id);
        if (practicaRepository.existsByEmpresaId(id)) {
            throw new ConflictoNegocioException("No se puede eliminar la empresa porque tiene prácticas profesionales asociadas.");
        }
        if (jefeDirectoRepository.existsByEmpresaId(id)) {
            throw new ConflictoNegocioException("No se puede eliminar la empresa porque tiene jefes directos asociados.");
        }

        String anterior = resumir(empresa);
        empresaRepository.delete(empresa);
        auditoriaPort.registrar(
                AccionAuditoria.ELIMINAR,
                "Empresa",
                id,
                actor,
                anterior,
                null
        );
    }

    private void exigirProfesor(UsuarioActual actor) {
        if (!actor.esProfesor()) {
            throw new AccesoDenegadoNegocioException("Solo los profesores supervisores pueden administrar empresas.");
        }
    }

    private Empresa buscarEmpresa(Long id) {
        return empresaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada con ID " + id));
    }

    private void aplicarDatos(Empresa empresa, EmpresaRequest request, String rutNormalizado) {
        empresa.setRutEmpresa(rutNormalizado);
        empresa.setNombre(request.getNombre().trim());
        empresa.setRubro(request.getRubro().trim());
        empresa.setDireccion(request.getDireccion().trim());
        empresa.setTelefono(request.getTelefono().trim());
        empresa.setEmailContacto(request.getEmailContacto().trim());
    }

    private String resumir(Empresa e) {
        return String.format("rut=%s, nombre=%s, rubro=%s", e.getRutEmpresa(), e.getNombre(), e.getRubro());
    }
}
