package cl.ipss.practicas.controller.api;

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
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CatalogosApiControllerTest {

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

    private Empresa emp1;
    private JefeDirecto jefe1;

    @BeforeEach
    void setUp() {
        Estudiante est = new Estudiante();
        est.setRut("19876543-0");
        est.setNombreCompleto("Camila Rojas");
        est.setEmail("est1@ipss.cl");
        est.setTelefono("+56911112222");
        est.setUsername("estudiante1");
        est.setPasswordHash(passwordEncoder.encode("Est12345!"));
        est.setRol(RolUsuario.ESTUDIANTE);
        est.setCarrera("Programacion");
        est.setAnioEgreso(2025);
        est.setSeccion("4A");
        est = estudianteRepository.save(est);

        ProfesorSupervisor prof = new ProfesorSupervisor();
        prof.setRut("12345678-5");
        prof.setNombreCompleto("Victor Cofre");
        prof.setEmail("prof1@ipss.cl");
        prof.setTelefono("+56933334444");
        prof.setUsername("profesor1");
        prof.setPasswordHash(passwordEncoder.encode("Prof12345!"));
        prof.setRol(RolUsuario.PROFESOR);
        prof.setDepartamento("Informatica");
        prof.setEspecialidad("Web");
        prof.setTituloProfesional("Ingeniero");
        prof = profesorRepository.save(prof);

        emp1 = new Empresa();
        emp1.setRutEmpresa("76543210-3");
        emp1.setNombre("TechSur SpA");
        emp1.setRubro("TI");
        emp1.setDireccion("Av. Providencia 123");
        emp1.setTelefono("+56222223333");
        emp1.setEmailContacto("contacto@techsur.cl");
        emp1 = empresaRepository.save(emp1);

        jefe1 = new JefeDirecto();
        jefe1.setNombreCompleto("Ana Silva");
        jefe1.setCargo("Lider Tecnica");
        jefe1.setTelefono("+56944445555");
        jefe1.setEmail("ana@techsur.cl");
        jefe1.setEmpresa(emp1);
        jefe1 = jefeDirectoRepository.save(jefe1);

        PracticaProfesional p = new PracticaProfesional();
        p.setFechaInicio(LocalDate.of(2026, 1, 10));
        p.setFechaTermino(LocalDate.of(2026, 3, 10));
        p.setDescripcionActividades("Actividades de soporte y desarrollo backend.");
        p.setHorasTotales(360);
        p.setEstado(EstadoPractica.EN_CURSO);
        p.setEstudiante(est);
        p.setProfesorSupervisor(prof);
        p.setEmpresa(emp1);
        p.setJefeDirecto(jefe1);
        practicaRepository.save(p);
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
    void ambosRolesPuedenConsultarCatalogosYEstudianteEsBloqueadoAlMutar() throws Exception {
        mockMvc.perform(get("/api/empresas")
                        .with(httpBasic("estudiante1", "Est12345!")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/jefes-directos")
                        .with(httpBasic("estudiante1", "Est12345!"))
                        .param("empresaId", String.valueOf(emp1.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/profesores")
                        .with(httpBasic("estudiante1", "Est12345!")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        String nuevaEmpresa = """
                {
                  "rutEmpresa": "78.000.000-7",
                  "nombre": "DataChile",
                  "rubro": "Cloud",
                  "direccion": "Av. Apoquindo 200",
                  "telefono": "+56225556666",
                  "emailContacto": "contacto@datachile.cl"
                }
                """;

        mockMvc.perform(post("/api/empresas")
                        .with(httpBasic("estudiante1", "Est12345!"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevaEmpresa))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/jefes-directos/{id}", jefe1.getId())
                        .with(httpBasic("estudiante1", "Est12345!")))
                .andExpect(status().isForbidden());
    }

    @Test
    void profesorCrudCatalogosYConflictos409() throws Exception {
        String nuevaEmpresa = """
                {
                  "rutEmpresa": "78.000.000-7",
                  "nombre": "DataChile",
                  "rubro": "Cloud",
                  "direccion": "Av. Apoquindo 200",
                  "telefono": "+56225556666",
                  "emailContacto": "contacto@datachile.cl"
                }
                """;

        String empJson = mockMvc.perform(post("/api/empresas")
                        .with(httpBasic("profesor1", "Prof12345!"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevaEmpresa))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rutEmpresa").value("78000000-7"))
                .andReturn().getResponse().getContentAsString();

        long emp2Id = com.jayway.jsonpath.JsonPath.parse(empJson).read("$.id", Long.class);

        mockMvc.perform(post("/api/empresas")
                        .with(httpBasic("profesor1", "Prof12345!"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevaEmpresa))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        String nuevoJefe = """
                {
                  "nombreCompleto": "Luis Perez",
                  "cargo": "Gerente TI",
                  "telefono": "+56955556666",
                  "email": "luis@datachile.cl",
                  "empresaId": %d
                }
                """.formatted(emp2Id);

        String jefeJson = mockMvc.perform(post("/api/jefes-directos")
                        .with(httpBasic("profesor1", "Prof12345!"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevoJefe))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        long jefe2Id = com.jayway.jsonpath.JsonPath.parse(jefeJson).read("$.id", Long.class);

        String updateEmpresa = """
                {
                  "rutEmpresa": "78000000-7",
                  "nombre": "DataChile SpA",
                  "rubro": "Cloud & Datos",
                  "direccion": "Av. Apoquindo 200",
                  "telefono": "+56225556666",
                  "emailContacto": "contacto@datachile.cl"
                }
                """;
        mockMvc.perform(put("/api/empresas/{id}", emp2Id)
                        .with(httpBasic("profesor1", "Prof12345!"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateEmpresa))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("DataChile SpA"));

        mockMvc.perform(delete("/api/empresas/{id}", emp1.getId())
                        .with(httpBasic("profesor1", "Prof12345!")))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/jefes-directos/{id}", jefe1.getId())
                        .with(httpBasic("profesor1", "Prof12345!")))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/jefes-directos/{id}", jefe2Id)
                        .with(httpBasic("profesor1", "Prof12345!")))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/empresas/{id}", emp2Id)
                        .with(httpBasic("profesor1", "Prof12345!")))
                .andExpect(status().isNoContent());
    }
}
