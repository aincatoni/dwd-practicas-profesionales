package cl.ipss.practicas.repository;

import cl.ipss.practicas.audit.AuditorAwareImpl;
import cl.ipss.practicas.config.JpaAuditingConfig;
import cl.ipss.practicas.model.Empresa;
import cl.ipss.practicas.model.EstadoPractica;
import cl.ipss.practicas.model.Estudiante;
import cl.ipss.practicas.model.JefeDirecto;
import cl.ipss.practicas.model.PracticaProfesional;
import cl.ipss.practicas.model.ProfesorSupervisor;
import cl.ipss.practicas.model.RolUsuario;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import({JpaAuditingConfig.class, AuditorAwareImpl.class})
class PracticaRepositoryTest {

    @Autowired
    private EstudianteRepository estudianteRepository;

    @Autowired
    private ProfesorSupervisorRepository profesorRepository;

    @Autowired
    private EmpresaRepository empresaRepository;

    @Autowired
    private JefeDirectoRepository jefeDirectoRepository;

    @Autowired
    private PracticaProfesionalRepository practicaRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void debeConsultarPracticasConRelacionesYFiltrosYValidarExistencias() {
        Estudiante est1 = guardarEstudiante("19876543-0", "est1@ipss.cl", "estudiante1");
        Estudiante est2 = guardarEstudiante("20000000-5", "est2@ipss.cl", "estudiante2");
        ProfesorSupervisor prof = guardarProfesor("12345678-5", "prof@ipss.cl", "profesor1");
        Empresa emp1 = guardarEmpresa("76543210-3", "TechSur SpA");
        Empresa emp2 = guardarEmpresa("78000000-7", "DataChile Ltda");
        JefeDirecto jefe1 = guardarJefe("Ana Silva", "ana@techsur.cl", emp1);
        JefeDirecto jefe2 = guardarJefe("Luis Perez", "luis@datachile.cl", emp2);

        PracticaProfesional p1 = guardarPractica(est1, prof, emp1, jefe1, EstadoPractica.EN_CURSO);
        PracticaProfesional p2 = guardarPractica(est2, prof, emp2, jefe2, EstadoPractica.REGISTRADA);
        entityManager.flush();
        entityManager.clear();

        PracticaProfesional detalle = practicaRepository.findByIdConRelaciones(p1.getId()).orElseThrow();
        assertThat(detalle.getEstudiante().getNombreCompleto()).isEqualTo("Estudiante estudiante1");
        assertThat(detalle.getProfesorSupervisor().getDepartamento()).isEqualTo("Informatica");
        assertThat(detalle.getEmpresa().getNombre()).isEqualTo("TechSur SpA");
        assertThat(detalle.getJefeDirecto().getNombreCompleto()).isEqualTo("Ana Silva");
        assertThat(detalle.getCreadoEn()).isNotNull();
        assertThat(detalle.getActualizadoEn()).isNotNull();

        List<PracticaProfesional> delEst1 = practicaRepository.findByEstudianteIdOrderByIdDesc(est1.getId());
        assertThat(delEst1).hasSize(1);
        assertThat(delEst1.get(0).getId()).isEqualTo(p1.getId());

        List<PracticaProfesional> filtradas = practicaRepository.buscarConFiltros(null, emp2.getId(), EstadoPractica.REGISTRADA);
        assertThat(filtradas).hasSize(1);
        assertThat(filtradas.get(0).getId()).isEqualTo(p2.getId());

        assertThat(practicaRepository.existsByEmpresaId(emp1.getId())).isTrue();
        assertThat(practicaRepository.existsByJefeDirectoId(jefe1.getId())).isTrue();
        assertThat(practicaRepository.existsByEstudianteId(est1.getId())).isTrue();
        assertThat(practicaRepository.existsByProfesorSupervisorId(prof.getId())).isTrue();
    }

    private Estudiante guardarEstudiante(String rut, String email, String username) {
        Estudiante e = new Estudiante();
        e.setRut(rut);
        e.setNombreCompleto("Estudiante " + username);
        e.setEmail(email);
        e.setTelefono("+56911111111");
        e.setUsername(username);
        e.setPasswordHash("$2a$10$hashdemo");
        e.setRol(RolUsuario.ESTUDIANTE);
        e.setCarrera("Programacion");
        e.setAnioEgreso(2025);
        e.setSeccion("4A");
        return estudianteRepository.save(e);
    }

    private ProfesorSupervisor guardarProfesor(String rut, String email, String username) {
        ProfesorSupervisor p = new ProfesorSupervisor();
        p.setRut(rut);
        p.setNombreCompleto("Profesor " + username);
        p.setEmail(email);
        p.setTelefono("+56922222222");
        p.setUsername(username);
        p.setPasswordHash("$2a$10$hashdemo");
        p.setRol(RolUsuario.PROFESOR);
        p.setDepartamento("Informatica");
        p.setEspecialidad("Spring Boot");
        p.setTituloProfesional("Ingeniero Civil Informatico");
        return profesorRepository.save(p);
    }

    private Empresa guardarEmpresa(String rut, String nombre) {
        Empresa emp = new Empresa();
        emp.setRutEmpresa(rut);
        emp.setNombre(nombre);
        emp.setRubro("Tecnologia");
        emp.setDireccion("Av. Siempre Viva 123");
        emp.setTelefono("+56222223333");
        emp.setEmailContacto("contacto@" + nombre.toLowerCase().replace(" ", "") + ".cl");
        return empresaRepository.save(emp);
    }

    private JefeDirecto guardarJefe(String nombre, String email, Empresa empresa) {
        JefeDirecto j = new JefeDirecto();
        j.setNombreCompleto(nombre);
        j.setCargo("Jefe de TI");
        j.setTelefono("+56944445555");
        j.setEmail(email);
        j.setEmpresa(empresa);
        return jefeDirectoRepository.save(j);
    }

    private PracticaProfesional guardarPractica(Estudiante est, ProfesorSupervisor prof,
                                                Empresa emp, JefeDirecto jefe, EstadoPractica estado) {
        PracticaProfesional p = new PracticaProfesional();
        p.setFechaInicio(LocalDate.of(2026, 1, 10));
        p.setFechaTermino(LocalDate.of(2026, 3, 10));
        p.setDescripcionActividades("Desarrollo de modulos backend en Spring Boot y pruebas.");
        p.setHorasTotales(360);
        p.setEstado(estado);
        p.setEstudiante(est);
        p.setProfesorSupervisor(prof);
        p.setEmpresa(emp);
        p.setJefeDirecto(jefe);
        return practicaRepository.save(p);
    }
}
