package cl.ipss.practicas.service;

import cl.ipss.practicas.audit.AuditoriaEventoPort;
import cl.ipss.practicas.dto.request.EmpresaRequest;
import cl.ipss.practicas.dto.request.PracticaRequest;
import cl.ipss.practicas.dto.response.PracticaResponse;
import cl.ipss.practicas.exception.AccesoDenegadoNegocioException;
import cl.ipss.practicas.exception.ConflictoNegocioException;
import cl.ipss.practicas.exception.ReglaNegocioException;
import cl.ipss.practicas.model.AccionAuditoria;
import cl.ipss.practicas.model.Empresa;
import cl.ipss.practicas.model.EstadoPractica;
import cl.ipss.practicas.model.Estudiante;
import cl.ipss.practicas.model.JefeDirecto;
import cl.ipss.practicas.model.PracticaProfesional;
import cl.ipss.practicas.model.ProfesorSupervisor;
import cl.ipss.practicas.model.RolUsuario;
import cl.ipss.practicas.repository.EmpresaRepository;
import cl.ipss.practicas.repository.EstudianteRepository;
import cl.ipss.practicas.repository.JefeDirectoRepository;
import cl.ipss.practicas.repository.PracticaProfesionalRepository;
import cl.ipss.practicas.repository.ProfesorSupervisorRepository;
import cl.ipss.practicas.security.UsuarioActual;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PracticaServiceTest {

    @Mock
    private PracticaProfesionalRepository practicaRepository;
    @Mock
    private EstudianteRepository estudianteRepository;
    @Mock
    private ProfesorSupervisorRepository profesorRepository;
    @Mock
    private EmpresaRepository empresaRepository;
    @Mock
    private JefeDirectoRepository jefeDirectoRepository;
    @Mock
    private AuditoriaEventoPort auditoriaPort;

    @InjectMocks
    private PracticaService practicaService;

    @InjectMocks
    private EmpresaService empresaService;

    private Estudiante est1;
    private Estudiante est2;
    private ProfesorSupervisor prof1;
    private Empresa emp1;
    private Empresa emp2;
    private JefeDirecto jefeEmp1;
    private JefeDirecto jefeEmp2;

    @BeforeEach
    void setUp() {
        est1 = new Estudiante();
        est1.setId(1L);
        est1.setUsername("estudiante1");
        est1.setNombreCompleto("Camila Rojas");
        est1.setRol(RolUsuario.ESTUDIANTE);

        est2 = new Estudiante();
        est2.setId(2L);
        est2.setUsername("estudiante2");
        est2.setNombreCompleto("Diego Munoz");
        est2.setRol(RolUsuario.ESTUDIANTE);

        prof1 = new ProfesorSupervisor();
        prof1.setId(10L);
        prof1.setUsername("profesor1");
        prof1.setNombreCompleto("Victor Cofre");
        prof1.setRol(RolUsuario.PROFESOR);

        emp1 = new Empresa();
        emp1.setId(100L);
        emp1.setNombre("TechSur SpA");
        emp1.setRutEmpresa("76543210-3");

        emp2 = new Empresa();
        emp2.setId(200L);
        emp2.setNombre("DataChile Ltda");
        emp2.setRutEmpresa("78000000-7");

        jefeEmp1 = new JefeDirecto();
        jefeEmp1.setId(1000L);
        jefeEmp1.setNombreCompleto("Ana Silva");
        jefeEmp1.setEmpresa(emp1);

        jefeEmp2 = new JefeDirecto();
        jefeEmp2.setId(2000L);
        jefeEmp2.setNombreCompleto("Luis Perez");
        jefeEmp2.setEmpresa(emp2);
    }

    @Test
    void estudianteAlCrearPracticaSiempreAsignaSuPropioIdYAudita() {
        UsuarioActual actor = new UsuarioActual(1L, "estudiante1", RolUsuario.ESTUDIANTE);
        PracticaRequest request = requestValido(999L, 10L, 100L, 1000L);

        when(estudianteRepository.findById(1L)).thenReturn(Optional.of(est1));
        when(profesorRepository.findById(10L)).thenReturn(Optional.of(prof1));
        when(empresaRepository.findById(100L)).thenReturn(Optional.of(emp1));
        when(jefeDirectoRepository.findWithEmpresaById(1000L)).thenReturn(Optional.of(jefeEmp1));
        when(practicaRepository.save(any(PracticaProfesional.class))).thenAnswer(inv -> {
            PracticaProfesional p = inv.getArgument(0);
            p.setId(50L);
            return p;
        });

        PracticaResponse res = practicaService.crear(request, actor);

        assertThat(res.getId()).isEqualTo(50L);
        assertThat(res.getEstudianteId()).isEqualTo(1L);
        verify(auditoriaPort).registrar(
                eq(AccionAuditoria.CREAR),
                eq("PracticaProfesional"),
                eq(50L),
                eq(actor),
                isNull(),
                any(String.class)
        );
    }

    @Test
    void estudianteNoPuedeLeerPracticaAjenaNiActualizarOEliminar() {
        UsuarioActual actor = new UsuarioActual(1L, "estudiante1", RolUsuario.ESTUDIANTE);
        PracticaProfesional ajena = practicaExistente(77L, est2);
        when(practicaRepository.findByIdConRelaciones(77L)).thenReturn(Optional.of(ajena));

        assertThatThrownBy(() -> practicaService.obtenerPorId(77L, actor))
                .isInstanceOf(AccesoDenegadoNegocioException.class);

        PracticaRequest req = requestValido(1L, 10L, 100L, 1000L);
        assertThatThrownBy(() -> practicaService.actualizar(77L, req, actor))
                .isInstanceOf(AccesoDenegadoNegocioException.class);
        assertThatThrownBy(() -> practicaService.eliminar(77L, actor))
                .isInstanceOf(AccesoDenegadoNegocioException.class);
    }

    @Test
    void profesorPuedeListarConFiltrosActualizarYEliminarConAuditoria() {
        UsuarioActual actor = new UsuarioActual(10L, "profesor1", RolUsuario.PROFESOR);
        PracticaProfesional existente = practicaExistente(50L, est1);

        when(practicaRepository.buscarConFiltros(1L, null, EstadoPractica.REGISTRADA))
                .thenReturn(List.of(existente));
        assertThat(practicaService.listar(1L, null, EstadoPractica.REGISTRADA, actor)).hasSize(1);

        when(practicaRepository.findByIdConRelaciones(50L)).thenReturn(Optional.of(existente));
        when(estudianteRepository.findById(2L)).thenReturn(Optional.of(est2));
        when(profesorRepository.findById(10L)).thenReturn(Optional.of(prof1));
        when(empresaRepository.findById(100L)).thenReturn(Optional.of(emp1));
        when(jefeDirectoRepository.findWithEmpresaById(1000L)).thenReturn(Optional.of(jefeEmp1));
        when(practicaRepository.save(any(PracticaProfesional.class))).thenAnswer(inv -> inv.getArgument(0));

        PracticaRequest cambio = requestValido(2L, 10L, 100L, 1000L);
        cambio.setEstado(EstadoPractica.EN_CURSO);

        PracticaResponse actualizada = practicaService.actualizar(50L, cambio, actor);
        assertThat(actualizada.getEstado()).isEqualTo(EstadoPractica.EN_CURSO);
        assertThat(actualizada.getEstudianteId()).isEqualTo(2L);
        verify(auditoriaPort).registrar(
                eq(AccionAuditoria.ACTUALIZAR),
                eq("PracticaProfesional"),
                eq(50L),
                eq(actor),
                any(String.class),
                any(String.class)
        );

        practicaService.eliminar(50L, actor);
        verify(practicaRepository).delete(existente);
        verify(auditoriaPort).registrar(
                eq(AccionAuditoria.ELIMINAR),
                eq("PracticaProfesional"),
                eq(50L),
                eq(actor),
                any(String.class),
                isNull()
        );
    }

    @Test
    void debeRechazarJefeDirectoDeOtraEmpresaYBorradoEmpresaConPracticas() {
        UsuarioActual actor = new UsuarioActual(10L, "profesor1", RolUsuario.PROFESOR);
        PracticaRequest invalida = requestValido(1L, 10L, 100L, 2000L);

        when(estudianteRepository.findById(1L)).thenReturn(Optional.of(est1));
        when(profesorRepository.findById(10L)).thenReturn(Optional.of(prof1));
        when(empresaRepository.findById(100L)).thenReturn(Optional.of(emp1));
        when(jefeDirectoRepository.findWithEmpresaById(2000L)).thenReturn(Optional.of(jefeEmp2));

        assertThatThrownBy(() -> practicaService.crear(invalida, actor))
                .isInstanceOf(ReglaNegocioException.class);

        when(empresaRepository.findById(100L)).thenReturn(Optional.of(emp1));
        when(practicaRepository.existsByEmpresaId(100L)).thenReturn(true);

        assertThatThrownBy(() -> empresaService.eliminar(100L, actor))
                .isInstanceOf(ConflictoNegocioException.class);
    }

    @Test
    void empresaConRutDuplicadoDebeLanzarConflicto() {
        UsuarioActual actor = new UsuarioActual(10L, "profesor1", RolUsuario.PROFESOR);
        EmpresaRequest req = new EmpresaRequest();
        req.setRutEmpresa("76.543.210-3");
        req.setNombre("TechSur SpA");
        req.setRubro("TI");
        req.setDireccion("Av. Apoquindo 10");
        req.setTelefono("+56222222222");
        req.setEmailContacto("contacto@techsur.cl");

        when(empresaRepository.existsByRutEmpresa("76543210-3")).thenReturn(true);

        assertThatThrownBy(() -> empresaService.crear(req, actor))
                .isInstanceOf(ConflictoNegocioException.class);
    }

    private PracticaRequest requestValido(Long estId, Long profId, Long empId, Long jefeId) {
        PracticaRequest req = new PracticaRequest();
        req.setFechaInicio(LocalDate.of(2026, 1, 10));
        req.setFechaTermino(LocalDate.of(2026, 3, 10));
        req.setDescripcionActividades("Implementacion de APIs REST y pruebas automatizadas.");
        req.setHorasTotales(360);
        req.setEstado(EstadoPractica.REGISTRADA);
        req.setEstudianteId(estId);
        req.setProfesorId(profId);
        req.setEmpresaId(empId);
        req.setJefeDirectoId(jefeId);
        return req;
    }

    private PracticaProfesional practicaExistente(Long id, Estudiante est) {
        PracticaProfesional p = new PracticaProfesional();
        p.setId(id);
        p.setFechaInicio(LocalDate.of(2026, 1, 10));
        p.setFechaTermino(LocalDate.of(2026, 3, 10));
        p.setDescripcionActividades("Actividades iniciales");
        p.setHorasTotales(360);
        p.setEstado(EstadoPractica.REGISTRADA);
        p.setEstudiante(est);
        p.setProfesorSupervisor(prof1);
        p.setEmpresa(emp1);
        p.setJefeDirecto(jefeEmp1);
        return p;
    }
}
