package cl.ipss.practicas.service;

import cl.ipss.practicas.audit.AuditoriaEventoPort;
import cl.ipss.practicas.dto.request.PracticaRequest;
import cl.ipss.practicas.model.AccionAuditoria;
import cl.ipss.practicas.model.Empresa;
import cl.ipss.practicas.model.EstadoPractica;
import cl.ipss.practicas.model.Estudiante;
import cl.ipss.practicas.model.JefeDirecto;
import cl.ipss.practicas.model.ProfesorSupervisor;
import cl.ipss.practicas.model.RolUsuario;
import cl.ipss.practicas.repository.AuditoriaEventoRepository;
import cl.ipss.practicas.repository.EmpresaRepository;
import cl.ipss.practicas.repository.EstudianteRepository;
import cl.ipss.practicas.repository.JefeDirectoRepository;
import cl.ipss.practicas.repository.PracticaProfesionalRepository;
import cl.ipss.practicas.repository.ProfesorSupervisorRepository;
import cl.ipss.practicas.security.UsuarioActual;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

@SpringBootTest
@ActiveProfiles("test")
class PracticaTransaccionIntegrationTest {

    @Autowired
    private PracticaService practicaService;
    @Autowired
    private PracticaProfesionalRepository practicaRepository;
    @Autowired
    private EstudianteRepository estudianteRepository;
    @Autowired
    private ProfesorSupervisorRepository profesorRepository;
    @Autowired
    private EmpresaRepository empresaRepository;
    @Autowired
    private JefeDirectoRepository jefeDirectoRepository;
    @Autowired
    private AuditoriaEventoRepository auditoriaRepository;

    @MockitoSpyBean
    private AuditoriaEventoPort auditoriaPort;

    @AfterEach
    void limpiar() {
        practicaRepository.deleteAll();
        jefeDirectoRepository.deleteAll();
        empresaRepository.deleteAll();
        estudianteRepository.deleteAll();
        profesorRepository.deleteAll();
        auditoriaRepository.deleteAll();
    }

    @Test
    void siFallaAuditoriaDebeHacerRollbackDeLaPractica() {
        Estudiante est = new Estudiante();
        est.setRut("19876543-0");
        est.setNombreCompleto("Camila Rojas");
        est.setEmail("camila.tx@ipss.cl");
        est.setTelefono("+56911112222");
        est.setUsername("camila_tx");
        est.setPasswordHash("$2a$10$hashdemo");
        est.setRol(RolUsuario.ESTUDIANTE);
        est.setCarrera("Programacion");
        est.setAnioEgreso(2025);
        est.setSeccion("4A");
        est = estudianteRepository.save(est);

        ProfesorSupervisor prof = new ProfesorSupervisor();
        prof.setRut("12345678-5");
        prof.setNombreCompleto("Victor Cofre");
        prof.setEmail("victor.tx@ipss.cl");
        prof.setTelefono("+56933334444");
        prof.setUsername("victor_tx");
        prof.setPasswordHash("$2a$10$hashdemo");
        prof.setRol(RolUsuario.PROFESOR);
        prof.setDepartamento("Informatica");
        prof.setEspecialidad("Java");
        prof.setTituloProfesional("Ingeniero");
        prof = profesorRepository.save(prof);

        Empresa emp = new Empresa();
        emp.setRutEmpresa("76543210-3");
        emp.setNombre("TechSur SpA");
        emp.setRubro("TI");
        emp.setDireccion("Av. Providencia 123");
        emp.setTelefono("+56222223333");
        emp.setEmailContacto("contacto@techsur.cl");
        emp = empresaRepository.save(emp);

        JefeDirecto jefe = new JefeDirecto();
        jefe.setNombreCompleto("Ana Silva");
        jefe.setCargo("Lider Tecnica");
        jefe.setTelefono("+56944445555");
        jefe.setEmail("ana@techsur.cl");
        jefe.setEmpresa(emp);
        jefe = jefeDirectoRepository.save(jefe);

        PracticaRequest req = new PracticaRequest();
        req.setFechaInicio(LocalDate.of(2026, 1, 10));
        req.setFechaTermino(LocalDate.of(2026, 3, 10));
        req.setDescripcionActividades("Actividades con prueba de rollback transaccional.");
        req.setHorasTotales(360);
        req.setEstado(EstadoPractica.REGISTRADA);
        req.setEstudianteId(est.getId());
        req.setProfesorId(prof.getId());
        req.setEmpresaId(emp.getId());
        req.setJefeDirectoId(jefe.getId());

        UsuarioActual actor = new UsuarioActual(est.getId(), est.getUsername(), RolUsuario.ESTUDIANTE);

        doThrow(new RuntimeException("Falla simulada en auditoria"))
                .when(auditoriaPort)
                .registrar(any(AccionAuditoria.class), any(), any(), any(), any(), any());

        assertThatThrownBy(() -> practicaService.crear(req, actor))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Falla simulada");

        assertThat(practicaRepository.count()).isZero();
        assertThat(auditoriaRepository.count()).isZero();
    }
}
