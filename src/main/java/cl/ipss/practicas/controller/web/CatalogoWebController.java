package cl.ipss.practicas.controller.web;

import cl.ipss.practicas.dto.request.EmpresaRequest;
import cl.ipss.practicas.dto.request.JefeDirectoRequest;
import cl.ipss.practicas.exception.ConflictoNegocioException;
import cl.ipss.practicas.security.SecurityUtils;
import cl.ipss.practicas.security.UsuarioActual;
import cl.ipss.practicas.service.EmpresaService;
import cl.ipss.practicas.service.JefeDirectoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador Web MVC de consulta y alta rápida de empresas y jefes directos.
 */
@Controller
@RequiredArgsConstructor
public class CatalogoWebController {

    private final EmpresaService empresaService;
    private final JefeDirectoService jefeDirectoService;

    @InitBinder("empresaForm")
    public void binderEmpresa(WebDataBinder binder) {
        binder.setAllowedFields("rutEmpresa", "nombre", "rubro", "direccion", "telefono", "emailContacto");
    }

    @InitBinder("jefeForm")
    public void binderJefe(WebDataBinder binder) {
        binder.setAllowedFields("nombreCompleto", "cargo", "telefono", "email", "empresaId");
    }

    @GetMapping("/empresas")
    public String listarEmpresas(Model model) {
        UsuarioActual actor = SecurityUtils.obtenerUsuarioActual();
        model.addAttribute("empresas", empresaService.listar());
        model.addAttribute("esProfesor", actor.esProfesor());
        return "catalogos/empresas";
    }

    @GetMapping("/empresas/nueva")
    public String nuevaEmpresa(Model model) {
        model.addAttribute("empresaForm", new EmpresaRequest());
        return "catalogos/empresa-formulario";
    }

    @PostMapping("/empresas")
    public String crearEmpresa(@Valid @ModelAttribute("empresaForm") EmpresaRequest form,
                               BindingResult errores,
                               RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return "catalogos/empresa-formulario";
        }
        try {
            empresaService.crear(form, SecurityUtils.obtenerUsuarioActual());
            redirect.addFlashAttribute("mensaje", "Empresa registrada correctamente.");
            return "redirect:/empresas";
        } catch (ConflictoNegocioException ex) {
            errores.rejectValue("rutEmpresa", "duplicado", ex.getMessage());
            return "catalogos/empresa-formulario";
        }
    }

    @GetMapping("/jefes-directos")
    public String listarJefes(Model model) {
        UsuarioActual actor = SecurityUtils.obtenerUsuarioActual();
        model.addAttribute("jefes", jefeDirectoService.listar(null));
        model.addAttribute("esProfesor", actor.esProfesor());
        return "catalogos/jefes";
    }

    @GetMapping("/jefes-directos/nuevo")
    public String nuevoJefe(Model model) {
        model.addAttribute("jefeForm", new JefeDirectoRequest());
        model.addAttribute("empresas", empresaService.listar());
        return "catalogos/jefe-formulario";
    }

    @PostMapping("/jefes-directos")
    public String crearJefe(@Valid @ModelAttribute("jefeForm") JefeDirectoRequest form,
                            BindingResult errores,
                            Model model,
                            RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            model.addAttribute("empresas", empresaService.listar());
            return "catalogos/jefe-formulario";
        }
        jefeDirectoService.crear(form, SecurityUtils.obtenerUsuarioActual());
        redirect.addFlashAttribute("mensaje", "Jefe directo registrado correctamente.");
        return "redirect:/jefes-directos";
    }
}
