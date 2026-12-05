package cl.ipss.practicas.repository;

import cl.ipss.practicas.audit.AuditorAwareImpl;
import cl.ipss.practicas.config.JpaAuditingConfig;
import cl.ipss.practicas.model.Estudiante;
import cl.ipss.practicas.model.Persona;
import cl.ipss.practicas.model.ProfesorSupervisor;
import cl.ipss.practicas.model.RolUsuario;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
@Import({JpaAuditingConfig.class, AuditorAwareImpl.class})
class PersonaHerenciaRepositoryTest {

    @Autowired
    private PersonaRepository personaRepository;

    @Autowired
    private EstudianteRepository estudianteRepository;

    @Autowired
    private ProfesorSupervisorRepository profesorRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void debePersistirEstudianteYProfesorConHerenciaJoinedYAuditoriaJpa() {
        Estudiante estudiante = crearEstudiante("19876543-0", "est1@ipss.cl", "estudiante1");
        ProfesorSupervisor profesor = crearProfesor("12345678-5", "prof1@ipss.cl", "profesor1");

        estudianteRepository.saveAndFlush(estudiante);
        profesorRepository.saveAndFlush(profesor);
        entityManager.clear();

        Number totalPersonas = (Number) entityManager
                .createNativeQuery("SELECT COUNT(*) FROM personas")
                .getSingleResult();
        Number totalEstudiantes = (Number) entityManager
                .createNativeQuery("SELECT COUNT(*) FROM estudiantes")
                .getSingleResult();
        Number totalProfesores = (Number) entityManager
                .createNativeQuery("SELECT COUNT(*) FROM profesores_supervisores")
                .getSingleResult();

        assertThat(totalPersonas.longValue()).isEqualTo(2L);
        assertThat(totalEstudiantes.longValue()).isEqualTo(1L);
        assertThat(totalProfesores.longValue()).isEqualTo(1L);

        Persona encontrado = personaRepository.findByUsername("estudiante1").orElseThrow();
        assertThat(encontrado).isInstanceOf(Estudiante.class);
        assertThat(encontrado.getRol()).isEqualTo(RolUsuario.ESTUDIANTE);
        assertThat(encontrado.getCreadoEn()).isNotNull();
        assertThat(encontrado.getActualizadoEn()).isNotNull();
        assertThat(encontrado.getCreadoPor()).isEqualTo("sistema");
        assertThat(encontrado.getActualizadoPor()).isEqualTo("sistema");
    }

    @Test
    void debeRechazarRutEmailOUsernameDuplicados() {
        estudianteRepository.saveAndFlush(crearEstudiante("19876543-0", "est1@ipss.cl", "estudiante1"));

        Estudiante rutDuplicado = crearEstudiante("19876543-0", "otro@ipss.cl", "otrouser");
        assertThatThrownBy(() -> estudianteRepository.saveAndFlush(rutDuplicado))
                .isInstanceOf(DataIntegrityViolationException.class);
        entityManager.clear();

        Estudiante emailDuplicado = crearEstudiante("20000000-5", "est1@ipss.cl", "otrouser2");
        assertThatThrownBy(() -> estudianteRepository.saveAndFlush(emailDuplicado))
                .isInstanceOf(DataIntegrityViolationException.class);
        entityManager.clear();

        ProfesorSupervisor usernameDuplicado = crearProfesor("12345678-5", "prof@ipss.cl", "estudiante1");
        assertThatThrownBy(() -> profesorRepository.saveAndFlush(usernameDuplicado))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Estudiante crearEstudiante(String rut, String email, String username) {
        Estudiante e = new Estudiante();
        e.setRut(rut);
        e.setNombreCompleto("Camila Rojas");
        e.setEmail(email);
        e.setTelefono("+56911112222");
        e.setUsername(username);
        e.setPasswordHash("$2a$10$hashdemo");
        e.setRol(RolUsuario.ESTUDIANTE);
        e.setCarrera("Tecnico en Programacion");
        e.setAnioEgreso(2025);
        e.setSeccion("4A");
        return e;
    }

    private ProfesorSupervisor crearProfesor(String rut, String email, String username) {
        ProfesorSupervisor p = new ProfesorSupervisor();
        p.setRut(rut);
        p.setNombreCompleto("Victor Cofre");
        p.setEmail(email);
        p.setTelefono("+56933334444");
        p.setUsername(username);
        p.setPasswordHash("$2a$10$hashdemo");
        p.setRol(RolUsuario.PROFESOR);
        p.setDepartamento("Informatica");
        p.setEspecialidad("Desarrollo Web");
        p.setTituloProfesional("Ingeniero en Informatica");
        return p;
    }
}
