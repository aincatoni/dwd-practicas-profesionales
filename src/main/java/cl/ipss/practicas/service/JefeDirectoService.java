package cl.ipss.practicas.service;

import cl.ipss.practicas.audit.AuditoriaEventoPort;
import cl.ipss.practicas.dto.request.JefeDirectoRequest;
import cl.ipss.practicas.dto.response.JefeDirectoResponse;
import cl.ipss.practicas.exception.AccesoDenegadoNegocioException;
import cl.ipss.practicas.exception.ConflictoNegocioException;
import cl.ipss.practicas.exception.RecursoNoEncontradoException;
import cl.ipss.practicas.model.AccionAuditoria;
import cl.ipss.practicas.model.Empresa;
import cl.ipss.practicas.model.JefeDirecto;
import cl.ipss.practicas.repository.EmpresaRepository;
import cl.ipss.practicas.repository.JefeDirectoRepository;
import cl.ipss.practicas.repository.PracticaProfesionalRepository;
import cl.ipss.practicas.security.UsuarioActual;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio para consulta y administración de jefes directos asociados a empresas.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JefeDirectoService {

    private final JefeDirectoRepository jefeDirectoRepository;
    private final EmpresaRepository empresaRepository;
    private final PracticaProfesionalRepository practicaRepository;
    private final AuditoriaEventoPort auditoriaPort;

    public List<JefeDirectoResponse> listar(Long empresaId) {
        List<JefeDirecto> jefes = empresaId != null
                ? jefeDirectoRepository.findByEmpresaIdOrderByNombreCompletoAsc(empresaId)
                : jefeDirectoRepository.findAllByOrderByNombreCompletoAsc();
        return jefes.stream().map(JefeDirectoResponse::fromEntity).toList();
    }

    public JefeDirectoResponse obtenerPorId(Long id) {
        return JefeDirectoResponse.fromEntity(buscarJefe(id));
    }

    @Transactional(rollbackFor = Exception.class)
    public JefeDirectoResponse crear(JefeDirectoRequest request, UsuarioActual actor) {
        exigirProfesor(actor);
        Empresa empresa = buscarEmpresa(request.getEmpresaId());

        JefeDirecto jefe = new JefeDirecto();
        aplicarDatos(jefe, request, empresa);
        JefeDirecto guardado = jefeDirectoRepository.save(jefe);

        auditoriaPort.registrar(
                AccionAuditoria.CREAR,
                "JefeDirecto",
                guardado.getId(),
                actor,
                null,
                resumir(guardado)
        );
        return JefeDirectoResponse.fromEntity(guardado);
    }

    @Transactional(rollbackFor = Exception.class)
    public JefeDirectoResponse actualizar(Long id, JefeDirectoRequest request, UsuarioActual actor) {
        exigirProfesor(actor);
        JefeDirecto jefe = buscarJefe(id);
        Empresa empresa = buscarEmpresa(request.getEmpresaId());

        String anterior = resumir(jefe);
        aplicarDatos(jefe, request, empresa);
        JefeDirecto actualizado = jefeDirectoRepository.save(jefe);

        auditoriaPort.registrar(
                AccionAuditoria.ACTUALIZAR,
                "JefeDirecto",
                actualizado.getId(),
                actor,
                anterior,
                resumir(actualizado)
        );
        return JefeDirectoResponse.fromEntity(actualizado);
    }

    @Transactional(rollbackFor = Exception.class)
    public void eliminar(Long id, UsuarioActual actor) {
        exigirProfesor(actor);
        JefeDirecto jefe = buscarJefe(id);
        if (practicaRepository.existsByJefeDirectoId(id)) {
            throw new ConflictoNegocioException("No se puede eliminar el jefe directo porque tiene prácticas asociadas.");
        }

        String anterior = resumir(jefe);
        jefeDirectoRepository.delete(jefe);
        auditoriaPort.registrar(
                AccionAuditoria.ELIMINAR,
                "JefeDirecto",
                id,
                actor,
                anterior,
                null
        );
    }

    private void exigirProfesor(UsuarioActual actor) {
        if (!actor.esProfesor()) {
            throw new AccesoDenegadoNegocioException("Solo los profesores supervisores pueden administrar jefes directos.");
        }
    }

    private JefeDirecto buscarJefe(Long id) {
        return jefeDirectoRepository.findWithEmpresaById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Jefe directo no encontrado con ID " + id));
    }

    private Empresa buscarEmpresa(Long id) {
        return empresaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada con ID " + id));
    }

    private void aplicarDatos(JefeDirecto jefe, JefeDirectoRequest request, Empresa empresa) {
        jefe.setNombreCompleto(request.getNombreCompleto().trim());
        jefe.setCargo(request.getCargo().trim());
        jefe.setTelefono(request.getTelefono().trim());
        jefe.setEmail(request.getEmail().trim());
        jefe.setEmpresa(empresa);
    }

    private String resumir(JefeDirecto j) {
        return String.format("nombre=%s, cargo=%s, empresa=%s",
                j.getNombreCompleto(), j.getCargo(), j.getEmpresa().getNombre());
    }
}
