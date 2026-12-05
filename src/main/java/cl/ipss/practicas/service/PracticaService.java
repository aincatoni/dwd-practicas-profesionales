package cl.ipss.practicas.service;

import cl.ipss.practicas.audit.AuditoriaEventoPort;
import cl.ipss.practicas.dto.request.PracticaRequest;
import cl.ipss.practicas.dto.response.PracticaResponse;
import cl.ipss.practicas.exception.AccesoDenegadoNegocioException;
import cl.ipss.practicas.exception.RecursoNoEncontradoException;
import cl.ipss.practicas.exception.ReglaNegocioException;
import cl.ipss.practicas.model.AccionAuditoria;
import cl.ipss.practicas.model.Empresa;
import cl.ipss.practicas.model.EstadoPractica;
import cl.ipss.practicas.model.Estudiante;
import cl.ipss.practicas.model.JefeDirecto;
import cl.ipss.practicas.model.PracticaProfesional;
import cl.ipss.practicas.model.ProfesorSupervisor;
import cl.ipss.practicas.repository.EmpresaRepository;
import cl.ipss.practicas.repository.EstudianteRepository;
import cl.ipss.practicas.repository.JefeDirectoRepository;
import cl.ipss.practicas.repository.PracticaProfesionalRepository;
import cl.ipss.practicas.repository.ProfesorSupervisorRepository;
import cl.ipss.practicas.security.UsuarioActual;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio central de prácticas profesionales.
 * Encapsula las reglas de propiedad por rol, consistencia empresa-jefe y auditoría atómica.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PracticaService {

    private final PracticaProfesionalRepository practicaRepository;
    private final EstudianteRepository estudianteRepository;
    private final ProfesorSupervisorRepository profesorRepository;
    private final EmpresaRepository empresaRepository;
    private final JefeDirectoRepository jefeDirectoRepository;
    private final AuditoriaEventoPort auditoriaPort;

    public List<PracticaResponse> listar(Long estudianteId,
                                         Long empresaId,
                                         EstadoPractica estado,
                                         UsuarioActual actor) {
        List<PracticaProfesional> practicas;
        if (actor.esEstudiante()) {
            practicas = (empresaId == null && estado == null)
                    ? practicaRepository.findByEstudianteIdOrderByIdDesc(actor.id())
                    : practicaRepository.buscarConFiltros(actor.id(), empresaId, estado);
        } else {
            practicas = practicaRepository.buscarConFiltros(estudianteId, empresaId, estado);
        }
        return practicas.stream().map(PracticaResponse::fromEntity).toList();
    }

    public PracticaResponse obtenerPorId(Long id, UsuarioActual actor) {
        PracticaProfesional practica = buscarPractica(id);
        validarLecturaPermitida(practica, actor);
        return PracticaResponse.fromEntity(practica);
    }

    @Transactional(rollbackFor = Exception.class)
    public PracticaResponse crear(PracticaRequest request, UsuarioActual actor) {
        Long estudianteObjetivoId = resolverEstudianteObjetivo(request, actor);
        Estudiante estudiante = buscarEstudiante(estudianteObjetivoId);
        ProfesorSupervisor profesor = buscarProfesor(request.getProfesorId());
        Empresa empresa = buscarEmpresa(request.getEmpresaId());
        JefeDirecto jefe = buscarJefeDirecto(request.getJefeDirectoId());

        validarConsistenciaEmpresaJefe(empresa, jefe);

        PracticaProfesional practica = new PracticaProfesional();
        aplicarDatos(practica, request, estudiante, profesor, empresa, jefe);

        PracticaProfesional guardada = practicaRepository.save(practica);
        auditoriaPort.registrar(
                AccionAuditoria.CREAR,
                "PracticaProfesional",
                guardada.getId(),
                actor,
                null,
                resumirEstado(guardada)
        );
        return PracticaResponse.fromEntity(guardada);
    }

    @Transactional(rollbackFor = Exception.class)
    public PracticaResponse actualizar(Long id, PracticaRequest request, UsuarioActual actor) {
        exigirProfesor(actor, "Solo un profesor supervisor puede actualizar prácticas profesionales.");
        PracticaProfesional practica = buscarPractica(id);
        String detalleAnterior = resumirEstado(practica);

        Long estudianteId = request.getEstudianteId() != null
                ? request.getEstudianteId()
                : practica.getEstudiante().getId();
        Estudiante estudiante = buscarEstudiante(estudianteId);
        ProfesorSupervisor profesor = buscarProfesor(request.getProfesorId());
        Empresa empresa = buscarEmpresa(request.getEmpresaId());
        JefeDirecto jefe = buscarJefeDirecto(request.getJefeDirectoId());

        validarConsistenciaEmpresaJefe(empresa, jefe);
        aplicarDatos(practica, request, estudiante, profesor, empresa, jefe);

        PracticaProfesional actualizada = practicaRepository.save(practica);
        auditoriaPort.registrar(
                AccionAuditoria.ACTUALIZAR,
                "PracticaProfesional",
                actualizada.getId(),
                actor,
                detalleAnterior,
                resumirEstado(actualizada)
        );
        return PracticaResponse.fromEntity(actualizada);
    }

    @Transactional(rollbackFor = Exception.class)
    public void eliminar(Long id, UsuarioActual actor) {
        exigirProfesor(actor, "Solo un profesor supervisor puede eliminar prácticas profesionales.");
        PracticaProfesional practica = buscarPractica(id);
        String detalleAnterior = resumirEstado(practica);

        practicaRepository.delete(practica);
        auditoriaPort.registrar(
                AccionAuditoria.ELIMINAR,
                "PracticaProfesional",
                id,
                actor,
                detalleAnterior,
                null
        );
    }

    private Long resolverEstudianteObjetivo(PracticaRequest request, UsuarioActual actor) {
        // Por seguridad de dominio, el estudiante autenticado siempre queda vinculado a su propio perfil.
        if (actor.esEstudiante()) {
            return actor.id();
        }
        if (request.getEstudianteId() == null) {
            throw new ReglaNegocioException("Debe seleccionar un estudiante para registrar la práctica.");
        }
        return request.getEstudianteId();
    }

    private void validarLecturaPermitida(PracticaProfesional practica, UsuarioActual actor) {
        if (actor.esEstudiante() && !practica.getEstudiante().getId().equals(actor.id())) {
            throw new AccesoDenegadoNegocioException("No tienes permiso para acceder a la práctica de otro estudiante.");
        }
    }

    private void exigirProfesor(UsuarioActual actor, String mensaje) {
        if (!actor.esProfesor()) {
            throw new AccesoDenegadoNegocioException(mensaje);
        }
    }

    private void validarConsistenciaEmpresaJefe(Empresa empresa, JefeDirecto jefe) {
        if (!jefe.getEmpresa().getId().equals(empresa.getId())) {
            throw new ReglaNegocioException(
                    "El jefe directo seleccionado (" + jefe.getNombreCompleto()
                            + ") no pertenece a la empresa " + empresa.getNombre() + "."
            );
        }
    }

    private void aplicarDatos(PracticaProfesional practica,
                              PracticaRequest request,
                              Estudiante estudiante,
                              ProfesorSupervisor profesor,
                              Empresa empresa,
                              JefeDirecto jefe) {
        practica.setFechaInicio(request.getFechaInicio());
        practica.setFechaTermino(request.getFechaTermino());
        practica.setDescripcionActividades(request.getDescripcionActividades().trim());
        practica.setHorasTotales(request.getHorasTotales());
        practica.setEstado(request.getEstado() != null ? request.getEstado() : EstadoPractica.REGISTRADA);
        practica.setEstudiante(estudiante);
        practica.setProfesorSupervisor(profesor);
        practica.setEmpresa(empresa);
        practica.setJefeDirecto(jefe);
    }

    private PracticaProfesional buscarPractica(Long id) {
        return practicaRepository.findByIdConRelaciones(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Práctica profesional no encontrada con ID " + id));
    }

    private Estudiante buscarEstudiante(Long id) {
        return estudianteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Estudiante no encontrado con ID " + id));
    }

    private ProfesorSupervisor buscarProfesor(Long id) {
        return profesorRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Profesor supervisor no encontrado con ID " + id));
    }

    private Empresa buscarEmpresa(Long id) {
        return empresaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada con ID " + id));
    }

    private JefeDirecto buscarJefeDirecto(Long id) {
        return jefeDirectoRepository.findWithEmpresaById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Jefe directo no encontrado con ID " + id));
    }

    private String resumirEstado(PracticaProfesional p) {
        return String.format(
                "estudiante=%s, profesor=%s, empresa=%s, jefe=%s, inicio=%s, termino=%s, horas=%d, estado=%s",
                p.getEstudiante().getNombreCompleto(),
                p.getProfesorSupervisor().getNombreCompleto(),
                p.getEmpresa().getNombre(),
                p.getJefeDirecto().getNombreCompleto(),
                p.getFechaInicio(),
                p.getFechaTermino(),
                p.getHorasTotales(),
                p.getEstado()
        );
    }
}
