package cl.ipss.practicas.controller.web;

import cl.ipss.practicas.dto.request.PracticaRequest;
import cl.ipss.practicas.dto.response.PracticaResponse;
import cl.ipss.practicas.exception.ReglaNegocioException;
import cl.ipss.practicas.model.EstadoPractica;
import cl.ipss.practicas.security.SecurityUtils;
import cl.ipss.practicas.security.UsuarioActual;
import cl.ipss.practicas.service.EmpresaService;
import cl.ipss.practicas.service.EstudianteService;
import cl.ipss.practicas.service.JefeDirectoService;
import cl.ipss.practicas.service.PracticaService;
import cl.ipss.practicas.service.ProfesorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador Web MVC para gestión de prácticas profesionales con Thymeleaf, @InitBinder y PRG.
 */
@Controller
@RequestMapping("/practicas")
@RequiredArgsConstructor
public class PracticaWebController {

    private final PracticaService practicaService;
    private final EstudianteService estudianteService;
    private final ProfesorService profesorService;
    private final EmpresaService empresaService;
    private final JefeDirectoService jefeDirectoService;

    /** Previene mass assignment en los formularios HTML de creación y edición. */
    @InitBinder("practicaForm")
    public void configurarFormulario(WebDataBinder binder) {
        binder.setAllowedFields(
                "fechaInicio", "fechaTermino", "descripcionActividades",
                "horasTotales", "estado", "estudianteId",
                "profesorId", "empresaId", "jefeDirectoId"
        );
    }

    @GetMapping
    public String listar(@RequestParam(required = false) Long estudianteId,
                         @RequestParam(required = false) Long empresaId,
                         @RequestParam(required = false) EstadoPractica estado,
                         Model model) {
        UsuarioActual actor = SecurityUtils.obtenerUsuarioActual();
        model.addAttribute("practicas", practicaService.listar(estudianteId, empresaId, estado, actor));
        model.addAttribute("esProfesor", actor.esProfesor());
        model.addAttribute("filtroEstudianteId", estudianteId);
        model.addAttribute("filtroEmpresaId", empresaId);
        model.addAttribute("filtroEstado", estado);
        model.addAttribute("estados", EstadoPractica.values());
        if (actor.esProfesor()) {
            model.addAttribute("estudiantes", estudianteService.listarVisibles(actor));
            model.addAttribute("empresas", empresaService.listar());
        }
        return "practicas/lista";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        UsuarioActual actor = SecurityUtils.obtenerUsuarioActual();
        model.addAttribute("practica", practicaService.obtenerPorId(id, actor));
        model.addAttribute("esProfesor", actor.esProfesor());
        return "practicas/detalle";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        UsuarioActual actor = SecurityUtils.obtenerUsuarioActual();
        PracticaRequest form = new PracticaRequest();
        if (actor.esEstudiante()) {
            form.setEstudianteId(actor.id());
        }
        model.addAttribute("practicaForm", form);
        prepararFormulario(model, null, actor);
        return "practicas/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("practicaForm") PracticaRequest form,
                        BindingResult errores,
                        Model model,
                        RedirectAttributes redirect) {
        UsuarioActual actor = SecurityUtils.obtenerUsuarioActual();
        if (errores.hasErrors()) {
            prepararFormulario(model, null, actor);
            return "practicas/formulario";
        }
        try {
            practicaService.crear(form, actor);
            redirect.addFlashAttribute("mensaje", "Práctica profesional registrada correctamente.");
            return "redirect:/practicas";
        } catch (ReglaNegocioException ex) {
            errores.reject("reglaNegocio", ex.getMessage());
            prepararFormulario(model, null, actor);
            return "practicas/formulario";
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        UsuarioActual actor = SecurityUtils.obtenerUsuarioActual();
        PracticaResponse actual = practicaService.obtenerPorId(id, actor);
        PracticaRequest form = new PracticaRequest();
        form.setFechaInicio(actual.getFechaInicio());
        form.setFechaTermino(actual.getFechaTermino());
        form.setDescripcionActividades(actual.getDescripcionActividades());
        form.setHorasTotales(actual.getHorasTotales());
        form.setEstado(actual.getEstado());
        form.setEstudianteId(actual.getEstudianteId());
        form.setProfesorId(actual.getProfesorId());
        form.setEmpresaId(actual.getEmpresaId());
        form.setJefeDirectoId(actual.getJefeDirectoId());

        model.addAttribute("practicaForm", form);
        prepararFormulario(model, id, actor);
        return "practicas/formulario";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("practicaForm") PracticaRequest form,
                             BindingResult errores,
                             Model model,
                             RedirectAttributes redirect) {
        UsuarioActual actor = SecurityUtils.obtenerUsuarioActual();
        if (errores.hasErrors()) {
            practicaService.obtenerPorId(id, actor);
            prepararFormulario(model, id, actor);
            return "practicas/formulario";
        }
        try {
            practicaService.actualizar(id, form, actor);
            redirect.addFlashAttribute("mensaje", "Práctica profesional actualizada correctamente.");
            return "redirect:/practicas";
        } catch (ReglaNegocioException ex) {
            errores.reject("reglaNegocio", ex.getMessage());
            prepararFormulario(model, id, actor);
            return "practicas/formulario";
        }
    }

    @GetMapping("/{id}/eliminar")
    public String confirmarEliminacion(@PathVariable Long id, Model model) {
        UsuarioActual actor = SecurityUtils.obtenerUsuarioActual();
        model.addAttribute("practica", practicaService.obtenerPorId(id, actor));
        return "practicas/eliminar";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        practicaService.eliminar(id, SecurityUtils.obtenerUsuarioActual());
        redirect.addFlashAttribute("mensaje", "Práctica profesional eliminada correctamente.");
        return "redirect:/practicas";
    }

    private void prepararFormulario(Model model, Long id, UsuarioActual actor) {
        model.addAttribute("editando", id != null);
        model.addAttribute("accion", id == null ? "/practicas" : "/practicas/" + id);
        model.addAttribute("esProfesor", actor.esProfesor());
        model.addAttribute("estados", EstadoPractica.values());
        model.addAttribute("estudiantes", estudianteService.listarVisibles(actor));
        model.addAttribute("profesores", profesorService.listar());
        model.addAttribute("empresas", empresaService.listar());
        model.addAttribute("jefes", jefeDirectoService.listar(null));
    }
}
