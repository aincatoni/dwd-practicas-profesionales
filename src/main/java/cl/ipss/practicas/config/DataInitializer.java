package cl.ipss.practicas.config;

import cl.ipss.practicas.model.AccionAuditoria;
import cl.ipss.practicas.model.AuditoriaEvento;
import cl.ipss.practicas.model.Empresa;
import cl.ipss.practicas.model.EstadoPractica;
import cl.ipss.practicas.model.Estudiante;
import cl.ipss.practicas.model.JefeDirecto;
import cl.ipss.practicas.model.PracticaProfesional;
import cl.ipss.practicas.model.ProfesorSupervisor;
import cl.ipss.practicas.model.RolUsuario;
import cl.ipss.practicas.repository.AuditoriaEventoRepository;
import cl.ipss.practicas.repository.EmpresaRepository;
import cl.ipss.practicas.repository.EstudianteRepository;
import cl.ipss.practicas.repository.JefeDirectoRepository;
import cl.ipss.practicas.repository.PersonaRepository;
import cl.ipss.practicas.repository.PracticaProfesionalRepository;
import cl.ipss.practicas.repository.ProfesorSupervisorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Carga datos de demostración idempotentes cuando la base de datos está vacía.
 * Desactivado automáticamente en el perfil de pruebas (app.seed.enabled=false).
 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private final PersonaRepository personaRepository;
    private final EstudianteRepository estudianteRepository;
    private final ProfesorSupervisorRepository profesorRepository;
    private final EmpresaRepository empresaRepository;
    private final JefeDirectoRepository jefeDirectoRepository;
    private final PracticaProfesionalRepository practicaRepository;
    private final AuditoriaEventoRepository auditoriaRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (personaRepository.count() > 0) {
            return;
        }

        Estudiante est1 = new Estudiante();
        est1.setRut("19876543-0");
        est1.setNombreCompleto("Camila Rojas Morales");
        est1.setEmail("camila.rojas@alumnos.ipss.cl");
        est1.setTelefono("+56 9 8123 4567");
        est1.setUsername("estudiante1");
        est1.setPasswordHash(passwordEncoder.encode("Est12345!"));
        est1.setRol(RolUsuario.ESTUDIANTE);
        est1.setCarrera("Técnico en Programación y Análisis de Sistemas");
        est1.setAnioEgreso(2025);
        est1.setSeccion("4A");
        est1 = estudianteRepository.save(est1);

        Estudiante est2 = new Estudiante();
        est2.setRut("20000000-5");
        est2.setNombreCompleto("Diego Muñoz Paredes");
        est2.setEmail("diego.munoz@alumnos.ipss.cl");
        est2.setTelefono("+56 9 7654 3210");
        est2.setUsername("estudiante2");
        est2.setPasswordHash(passwordEncoder.encode("Est12345!"));
        est2.setRol(RolUsuario.ESTUDIANTE);
        est2.setCarrera("Técnico en Conectividad y Redes");
        est2.setAnioEgreso(2025);
        est2.setSeccion("4B");
        est2 = estudianteRepository.save(est2);

        ProfesorSupervisor prof1 = new ProfesorSupervisor();
        prof1.setRut("12345678-5");
        prof1.setNombreCompleto("Víctor Cofré Farías");
        prof1.setEmail("victor.cofre@docentes.ipss.cl");
        prof1.setTelefono("+56 9 9876 5432");
        prof1.setUsername("profesor1");
        prof1.setPasswordHash(passwordEncoder.encode("Prof12345!"));
        prof1.setRol(RolUsuario.PROFESOR);
        prof1.setDepartamento("Informática y Telecomunicaciones");
        prof1.setEspecialidad("Desarrollo de Software Web");
        prof1.setTituloProfesional("Ingeniero Civil en Informática");
        prof1 = profesorRepository.save(prof1);

        Empresa emp1 = new Empresa();
        emp1.setRutEmpresa("76543210-3");
        emp1.setNombre("TechSur Soluciones SpA");
        emp1.setRubro("Desarrollo de Software");
        emp1.setDireccion("Av. Providencia 1450, Oficina 602, Santiago");
        emp1.setTelefono("+56 2 2456 7890");
        emp1.setEmailContacto("rrhh@techsur.cl");
        emp1 = empresaRepository.save(emp1);

        Empresa emp2 = new Empresa();
        emp2.setRutEmpresa("78000000-7");
        emp2.setNombre("DataChile Infraestructura Ltda.");
        emp2.setRubro("Servicios TI y Cloud");
        emp2.setDireccion("Av. Apoquindo 3800, Piso 9, Las Condes");
        emp2.setTelefono("+56 2 2987 6543");
        emp2.setEmailContacto("practicas@datachile.cl");
        emp2 = empresaRepository.save(emp2);

        JefeDirecto jefe1 = new JefeDirecto();
        jefe1.setNombreCompleto("Ana Silva Contreras");
        jefe1.setCargo("Líder Técnica Backend");
        jefe1.setTelefono("+56 9 6234 1122");
        jefe1.setEmail("ana.silva@techsur.cl");
        jefe1.setEmpresa(emp1);
        jefe1 = jefeDirectoRepository.save(jefe1);

        JefeDirecto jefe2 = new JefeDirecto();
        jefe2.setNombreCompleto("Luis Pérez Soto");
        jefe2.setCargo("Jefe de Operaciones TI");
        jefe2.setTelefono("+56 9 5123 9988");
        jefe2.setEmail("luis.perez@datachile.cl");
        jefe2.setEmpresa(emp2);
        jefe2 = jefeDirectoRepository.save(jefe2);

        PracticaProfesional p1 = new PracticaProfesional();
        p1.setFechaInicio(LocalDate.of(2026, 1, 5));
        p1.setFechaTermino(LocalDate.of(2026, 3, 27));
        p1.setDescripcionActividades("Implementación de microservicios REST con Spring Boot, pruebas unitarias y mantención de base de datos MySQL.");
        p1.setHorasTotales(360);
        p1.setEstado(EstadoPractica.EN_CURSO);
        p1.setEstudiante(est1);
        p1.setProfesorSupervisor(prof1);
        p1.setEmpresa(emp1);
        p1.setJefeDirecto(jefe1);
        p1 = practicaRepository.save(p1);

        PracticaProfesional p2 = new PracticaProfesional();
        p2.setFechaInicio(LocalDate.of(2026, 2, 2));
        p2.setFechaTermino(LocalDate.of(2026, 4, 24));
        p2.setDescripcionActividades("Monitoreo de redes corporativas, automatización de respaldos y soporte de infraestructura Linux.");
        p2.setHorasTotales(400);
        p2.setEstado(EstadoPractica.REGISTRADA);
        p2.setEstudiante(est2);
        p2.setProfesorSupervisor(prof1);
        p2.setEmpresa(emp2);
        p2.setJefeDirecto(jefe2);
        p2 = practicaRepository.save(p2);

        registrarSeedAuditoria(p1, "sistema");
        registrarSeedAuditoria(p2, "sistema");
    }

    private void registrarSeedAuditoria(PracticaProfesional p, String usuario) {
        AuditoriaEvento ev = new AuditoriaEvento();
        ev.setAccion(AccionAuditoria.CREAR);
        ev.setEntidad("PracticaProfesional");
        ev.setEntidadId(p.getId());
        ev.setUsuarioResponsable(usuario);
        ev.setRolResponsable("SISTEMA");
        ev.setFechaHora(LocalDateTime.now());
        ev.setDetalleNuevo("Carga inicial de práctica para " + p.getEstudiante().getNombreCompleto()
                + " en " + p.getEmpresa().getNombre() + " (" + p.getEstado() + ")");
        auditoriaRepository.save(ev);
    }
}
