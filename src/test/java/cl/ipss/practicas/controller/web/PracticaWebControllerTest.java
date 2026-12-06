package cl.ipss.practicas.controller.web;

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
import cl.ipss.practicas.repository.PracticaProfesionalRepository;
import cl.ipss.practicas.repository.ProfesorSupervisorRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PracticaWebControllerTest {

    @Autowired
    private MockMvc mockMvc;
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
    private AuditoriaEventoRepository auditoriaRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private cl.ipss.practicas.security.CustomUserDetails est1Details;
    private cl.ipss.practicas.security.CustomUserDetails prof1Details;

    private Estudiante est1;
    private Estudiante est2;
    private ProfesorSupervisor prof1;
    private Empresa emp1;
    private JefeDirecto jefe1;
    private PracticaProfesional practicaEst1;
    private PracticaProfesional practicaEst2;

    @BeforeEach
    void setUp() {
        est1 = crearEstudiante("19876543-0", "Camila Rojas", "est1@ipss.cl", "estudiante1");
        est2 = crearEstudiante("20000000-5", "Diego Munoz", "est2@ipss.cl", "estudiante2");
        prof1 = crearProfesor("12345678-5", "Victor Cofre", "prof1@ipss.cl", "profesor1");
        emp1 = crearEmpresa("76543210-3", "TechSur SpA");
        jefe1 = crearJefe("Ana Silva", "ana@techsur.cl", emp1);
        practicaEst1 = crearPractica(est1, prof1, emp1, jefe1, EstadoPractica.EN_CURSO);
        practicaEst2 = crearPractica(est2, prof1, emp1, jefe1, EstadoPractica.REGISTRADA);

        est1Details = new cl.ipss.practicas.security.CustomUserDetails(est1);
        prof1Details = new cl.ipss.practicas.security.CustomUserDetails(prof1);
    }

    @AfterEach
    void tearDown() {
        practicaRepository.deleteAll();
        jefeDirectoRepository.deleteAll();
        empresaRepository.deleteAll();
        estudianteRepository.deleteAll();
        profesorRepository.deleteAll();
        auditoriaRepository.deleteAll();
    }

    @Test
    void anonimoEsRedirigidoALoginYLoginResponde200() throws Exception {
        mockMvc.perform(get("/practicas"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"))
                .andExpect(content().string(containsString("estudiante1")))
                .andExpect(content().string(containsString("profesor1")));

        var loginFallido = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "estudiante1")
                        .param("password", "Incorrecta!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andReturn();

        var sesion = loginFallido.getRequest().getSession(false);
        mockMvc.perform(get("/login").session((org.springframework.mock.web.MockHttpSession) sesion))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Usuario o contraseña incorrectos")));

        mockMvc.perform(get("/login").session((org.springframework.mock.web.MockHttpSession) sesion))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Usuario o contraseña incorrectos"))));
    }

    @Test
    void flujoWebEstudianteRespetaPermisosYVistasCondicionales() throws Exception {
        mockMvc.perform(get("/practicas").with(user(est1Details)))
                .andExpect(status().isOk())
                .andExpect(view().name("practicas/lista"))
                .andExpect(content().string(containsString("Camila Rojas")))
                .andExpect(content().string(not(containsString("Diego Munoz"))))
                .andExpect(content().string(not(containsString("/editar"))))
                .andExpect(content().string(not(containsString("/eliminar"))))
                .andExpect(content().string(not(containsString("href=\"/auditoria\""))));

        mockMvc.perform(get("/practicas/{id}", practicaEst1.getId()).with(user(est1Details)))
                .andExpect(status().isOk())
                .andExpect(view().name("practicas/detalle"));

        mockMvc.perform(get("/practicas/{id}", practicaEst2.getId()).with(user(est1Details)))
                .andExpect(status().isForbidden())
                .andExpect(view().name("error/403"));

        mockMvc.perform(get("/practicas/nueva").with(user(est1Details)))
                .andExpect(status().isOk())
                .andExpect(view().name("practicas/formulario"));

        mockMvc.perform(post("/practicas")
                        .with(user(est1Details))
                        .with(csrf())
                        .param("fechaInicio", "2026-04-01")
                        .param("fechaTermino", "2026-06-30")
                        .param("descripcionActividades", "Desarrollo de servicios web Spring Boot con Thymeleaf.")
                        .param("horasTotales", "360")
                        .param("estado", "REGISTRADA")
                        .param("estudianteId", String.valueOf(est2.getId()))
                        .param("profesorId", String.valueOf(prof1.getId()))
                        .param("empresaId", String.valueOf(emp1.getId()))
                        .param("jefeDirectoId", String.valueOf(jefe1.getId())))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/practicas"))
                .andExpect(flash().attributeExists("mensaje"));

        assertThat(practicaRepository.findByEstudianteIdOrderByIdDesc(est1.getId())).hasSize(2);

        mockMvc.perform(post("/practicas")
                        .with(user(est1Details))
                        .with(csrf())
                        .param("fechaInicio", "2026-06-10")
                        .param("fechaTermino", "2026-06-01")
                        .param("descripcionActividades", "Corta")
                        .param("horasTotales", "0")
                        .param("profesorId", String.valueOf(prof1.getId()))
                        .param("empresaId", String.valueOf(emp1.getId()))
                        .param("jefeDirectoId", String.valueOf(jefe1.getId())))
                .andExpect(status().isOk())
                .andExpect(view().name("practicas/formulario"))
                .andExpect(content().string(containsString("Corta")));

        mockMvc.perform(get("/practicas/{id}/editar", practicaEst1.getId()).with(user(est1Details)))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/practicas/{id}/eliminar", practicaEst1.getId())
                        .with(user(est1Details))
                        .with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/auditoria").with(user(est1Details)))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/empresas")
                        .with(user(est1Details))
                        .with(csrf())
                        .param("rutEmpresa", "78000000-7")
                        .param("nombre", "Nueva")
                        .param("rubro", "TI")
                        .param("direccion", "Dir 1")
                        .param("telefono", "+56222222222")
                        .param("emailContacto", "info@nueva.cl"))
                .andExpect(status().isForbidden());
    }

    @Test
    void flujoWebProfesorEditaConfirmaYEliminaYConsultaAuditoriaYCatalogos() throws Exception {
        mockMvc.perform(get("/practicas").with(user(prof1Details)))
                .andExpect(status().isOk())
                .andExpect(view().name("practicas/lista"))
                .andExpect(content().string(containsString("Camila Rojas")))
                .andExpect(content().string(containsString("Diego Munoz")))
                .andExpect(content().string(containsString("/editar")))
                .andExpect(content().string(containsString("/eliminar")))
                .andExpect(content().string(containsString("/auditoria")));

        mockMvc.perform(get("/practicas/{id}/editar", practicaEst2.getId()).with(user(prof1Details)))
                .andExpect(status().isOk())
                .andExpect(view().name("practicas/formulario"));

        mockMvc.perform(post("/practicas/{id}", practicaEst2.getId())
                        .with(user(prof1Details))
                        .with(csrf())
                        .param("fechaInicio", "2026-01-10")
                        .param("fechaTermino", "2026-04-10")
                        .param("descripcionActividades", "Actualizacion realizada por profesor supervisor.")
                        .param("horasTotales", "420")
                        .param("estado", "FINALIZADA")
                        .param("estudianteId", String.valueOf(est2.getId()))
                        .param("profesorId", String.valueOf(prof1.getId()))
                        .param("empresaId", String.valueOf(emp1.getId()))
                        .param("jefeDirectoId", String.valueOf(jefe1.getId())))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/practicas"))
                .andExpect(flash().attributeExists("mensaje"));

        mockMvc.perform(get("/practicas/{id}/eliminar", practicaEst2.getId()).with(user(prof1Details)))
                .andExpect(status().isOk())
                .andExpect(view().name("practicas/eliminar"));
        assertThat(practicaRepository.findById(practicaEst2.getId())).isPresent();

        mockMvc.perform(post("/practicas/{id}/eliminar", practicaEst2.getId())
                        .with(user(prof1Details))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/practicas"))
                .andExpect(flash().attributeExists("mensaje"));
        assertThat(practicaRepository.findById(practicaEst2.getId())).isEmpty();

        mockMvc.perform(get("/practicas/999999").with(user(prof1Details)))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"));

        mockMvc.perform(get("/auditoria").with(user(prof1Details)))
                .andExpect(status().isOk())
                .andExpect(view().name("auditoria/lista"))
                .andExpect(content().string(containsString("ACTUALIZAR")))
                .andExpect(content().string(containsString("ELIMINAR")));

        mockMvc.perform(get("/auditoria")
                        .param("entidad", "PracticaProfesional #" + practicaEst2.getId())
                        .with(user(prof1Details)))
                .andExpect(status().isOk())
                .andExpect(view().name("auditoria/lista"))
                .andExpect(content().string(containsString("PracticaProfesional #" + practicaEst2.getId())))
                .andExpect(content().string(containsString("ACTUALIZAR")));

        mockMvc.perform(get("/auditoria")
                        .param("entidad", "PracticaProfesional #999999")
                        .with(user(prof1Details)))
                .andExpect(status().isOk())
                .andExpect(view().name("auditoria/lista"))
                .andExpect(content().string(containsString("0 eventos")))
                .andExpect(content().string(containsString("No se encontraron eventos de auditoría con los criterios seleccionados.")));

        mockMvc.perform(post("/empresas")
                        .with(user(prof1Details))
                        .with(csrf())
                        .param("rutEmpresa", "78.000.000-7")
                        .param("nombre", "DataChile SpA")
                        .param("rubro", "Cloud")
                        .param("direccion", "Av. Apoquindo 300")
                        .param("telefono", "+56225556666")
                        .param("emailContacto", "contacto@datachile.cl"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/empresas"));
    }

    private Estudiante crearEstudiante(String rut, String nombre, String email, String username) {
        Estudiante e = new Estudiante();
        e.setRut(rut);
        e.setNombreCompleto(nombre);
        e.setEmail(email);
        e.setTelefono("+56911112222");
        e.setUsername(username);
        e.setPasswordHash(passwordEncoder.encode("Est12345!"));
        e.setRol(RolUsuario.ESTUDIANTE);
        e.setCarrera("Programacion");
        e.setAnioEgreso(2025);
        e.setSeccion("4A");
        return estudianteRepository.save(e);
    }

    private ProfesorSupervisor crearProfesor(String rut, String nombre, String email, String username) {
        ProfesorSupervisor p = new ProfesorSupervisor();
        p.setRut(rut);
        p.setNombreCompleto(nombre);
        p.setEmail(email);
        p.setTelefono("+56933334444");
        p.setUsername(username);
        p.setPasswordHash(passwordEncoder.encode("Prof12345!"));
        p.setRol(RolUsuario.PROFESOR);
        p.setDepartamento("Informatica");
        p.setEspecialidad("Web");
        p.setTituloProfesional("Ingeniero");
        return profesorRepository.save(p);
    }

    private Empresa crearEmpresa(String rut, String nombre) {
        Empresa emp = new Empresa();
        emp.setRutEmpresa(rut);
        emp.setNombre(nombre);
        emp.setRubro("TI");
        emp.setDireccion("Av. Providencia 100");
        emp.setTelefono("+56222223333");
        emp.setEmailContacto("contacto@techsur.cl");
        return empresaRepository.save(emp);
    }

    private JefeDirecto crearJefe(String nombre, String email, Empresa emp) {
        JefeDirecto j = new JefeDirecto();
        j.setNombreCompleto(nombre);
        j.setCargo("Jefe TI");
        j.setTelefono("+56944445555");
        j.setEmail(email);
        j.setEmpresa(emp);
        return jefeDirectoRepository.save(j);
    }

    private PracticaProfesional crearPractica(Estudiante est, ProfesorSupervisor prof,
                                              Empresa emp, JefeDirecto jefe, EstadoPractica estado) {
        PracticaProfesional p = new PracticaProfesional();
        p.setFechaInicio(LocalDate.of(2026, 1, 10));
        p.setFechaTermino(LocalDate.of(2026, 3, 10));
        p.setDescripcionActividades("Actividades iniciales de practica.");
        p.setHorasTotales(360);
        p.setEstado(estado);
        p.setEstudiante(est);
        p.setProfesorSupervisor(prof);
        p.setEmpresa(emp);
        p.setJefeDirecto(jefe);
        return practicaRepository.save(p);
    }
}
