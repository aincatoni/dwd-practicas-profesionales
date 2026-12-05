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

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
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
class PracticaApiControllerTest {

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

    private Estudiante est1;
    private Estudiante est2;
    private ProfesorSupervisor prof1;
    private Empresa emp1;
    private Empresa emp2;
    private JefeDirecto jefe1;
    private JefeDirecto jefe2;
    private PracticaProfesional practicaEst1;
    private PracticaProfesional practicaEst2;

    @BeforeEach
    void setUp() {
        est1 = crearEstudiante("19876543-0", "Camila Rojas", "est1@ipss.cl", "estudiante1");
        est2 = crearEstudiante("20000000-5", "Diego Munoz", "est2@ipss.cl", "estudiante2");
        prof1 = crearProfesor("12345678-5", "Victor Cofre", "prof1@ipss.cl", "profesor1");
        emp1 = crearEmpresa("76543210-3", "TechSur SpA");
        emp2 = crearEmpresa("78000000-7", "DataChile Ltda");
        jefe1 = crearJefe("Ana Silva", "ana@techsur.cl", emp1);
        jefe2 = crearJefe("Luis Perez", "luis@datachile.cl", emp2);
        practicaEst1 = crearPractica(est1, prof1, emp1, jefe1, EstadoPractica.EN_CURSO);
        practicaEst2 = crearPractica(est2, prof1, emp2, jefe2, EstadoPractica.REGISTRADA);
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
    void sinCredencialesDebeResponder401Json() throws Exception {
        mockMvc.perform(get("/api/practicas"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.ruta").value("/api/practicas"));

        mockMvc.perform(get("/api/auditoria"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void flujoEstudianteSoloLeeYSubePropiasYRecibe403EnAjenasOMutaciones() throws Exception {
        String payload = """
                {
                  "fechaInicio": "2026-04-01",
                  "fechaTermino": "2026-06-30",
                  "descripcionActividades": "Desarrollo de servicios REST y documentacion tecnica.",
                  "horasTotales": 320,
                  "estado": "REGISTRADA",
                  "estudianteId": %d,
                  "profesorId": %d,
                  "empresaId": %d,
                  "jefeDirectoId": %d
                }
                """.formatted(est2.getId(), prof1.getId(), emp1.getId(), jefe1.getId());

        mockMvc.perform(post("/api/practicas")
                        .with(httpBasic("estudiante1", "Est12345!"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estudianteId").value(est1.getId()));

        mockMvc.perform(get("/api/practicas")
                        .with(httpBasic("estudiante1", "Est12345!")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].estudianteId", containsInAnyOrder(est1.getId().intValue(), est1.getId().intValue())));

        mockMvc.perform(get("/api/practicas/{id}", practicaEst1.getId())
                        .with(httpBasic("estudiante1", "Est12345!")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(practicaEst1.getId()));

        mockMvc.perform(get("/api/practicas/{id}", practicaEst2.getId())
                        .with(httpBasic("estudiante1", "Est12345!")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(put("/api/practicas/{id}", practicaEst1.getId())
                        .with(httpBasic("estudiante1", "Est12345!"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/practicas/{id}", practicaEst1.getId())
                        .with(httpBasic("estudiante1", "Est12345!")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/auditoria")
                        .with(httpBasic("estudiante1", "Est12345!")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/estudiantes")
                        .with(httpBasic("estudiante1", "Est12345!")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].username").value("estudiante1"));
    }

    @Test
    void flujoProfesorCrudCompletoYAutorizacionAuditoria() throws Exception {
        String crearPayload = """
                {
                  "fechaInicio": "2026-05-01",
                  "fechaTermino": "2026-07-30",
                  "descripcionActividades": "Automatizacion de despliegues y soporte productivo.",
                  "horasTotales": 400,
                  "estado": "REGISTRADA",
                  "estudianteId": %d,
                  "profesorId": %d,
                  "empresaId": %d,
                  "jefeDirectoId": %d
                }
                """.formatted(est2.getId(), prof1.getId(), emp2.getId(), jefe2.getId());

        String responseJson = mockMvc.perform(post("/api/practicas")
                        .with(httpBasic("profesor1", "Prof12345!"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(crearPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estudianteId").value(est2.getId()))
                .andReturn().getResponse().getContentAsString();

        long nuevaId = com.jayway.jsonpath.JsonPath.parse(responseJson).read("$.id", Long.class);

        mockMvc.perform(get("/api/practicas")
                        .with(httpBasic("profesor1", "Prof12345!"))
                        .param("estudianteId", String.valueOf(est2.getId()))
                        .param("estado", "REGISTRADA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        String updatePayload = """
                {
                  "fechaInicio": "2026-05-01",
                  "fechaTermino": "2026-08-15",
                  "descripcionActividades": "Actualizacion de actividades y extension de jornada.",
                  "horasTotales": 450,
                  "estado": "FINALIZADA",
                  "estudianteId": %d,
                  "profesorId": %d,
                  "empresaId": %d,
                  "jefeDirectoId": %d
                }
                """.formatted(est2.getId(), prof1.getId(), emp2.getId(), jefe2.getId());

        mockMvc.perform(put("/api/practicas/{id}", nuevaId)
                        .with(httpBasic("profesor1", "Prof12345!"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("FINALIZADA"))
                .andExpect(jsonPath("$.horasTotales").value(450));

        mockMvc.perform(delete("/api/practicas/{id}", nuevaId)
                        .with(httpBasic("profesor1", "Prof12345!")))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/auditoria")
                        .with(httpBasic("profesor1", "Prof12345!"))
                        .param("entidad", "PracticaProfesional"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].accion", hasItem("CREAR")))
                .andExpect(jsonPath("$[*].accion", hasItem("ACTUALIZAR")))
                .andExpect(jsonPath("$[*].accion", hasItem("ELIMINAR")));
    }

    @Test
    void erroresDeValidacion400Inexistente404YReglaEmpresaJefe400() throws Exception {
        String fechasInvertidas = """
                {
                  "fechaInicio": "2026-05-10",
                  "fechaTermino": "2026-05-01",
                  "descripcionActividades": "Corta",
                  "horasTotales": 0,
                  "estudianteId": %d,
                  "profesorId": %d,
                  "empresaId": %d,
                  "jefeDirectoId": %d
                }
                """.formatted(est1.getId(), prof1.getId(), emp1.getId(), jefe1.getId());

        mockMvc.perform(post("/api/practicas")
                        .with(httpBasic("profesor1", "Prof12345!"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(fechasInvertidas))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erroresPorCampo.fechaTermino").exists())
                .andExpect(jsonPath("$.erroresPorCampo.horasTotales").exists());

        mockMvc.perform(get("/api/practicas/999999")
                        .with(httpBasic("profesor1", "Prof12345!")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        String jefeOtraEmpresa = """
                {
                  "fechaInicio": "2026-05-01",
                  "fechaTermino": "2026-06-30",
                  "descripcionActividades": "Desarrollo de funcionalidades con jefe de otra empresa.",
                  "horasTotales": 300,
                  "estado": "REGISTRADA",
                  "estudianteId": %d,
                  "profesorId": %d,
                  "empresaId": %d,
                  "jefeDirectoId": %d
                }
                """.formatted(est1.getId(), prof1.getId(), emp1.getId(), jefe2.getId());

        mockMvc.perform(post("/api/practicas")
                        .with(httpBasic("profesor1", "Prof12345!"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jefeOtraEmpresa))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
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
        emp.setEmailContacto("contacto@" + nombre.toLowerCase().replace(" ", "") + ".cl");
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
