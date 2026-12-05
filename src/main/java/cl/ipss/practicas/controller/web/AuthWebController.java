package cl.ipss.practicas.controller.web;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador web para inicio de sesión, redirección raíz y pantalla de acceso denegado.
 */
@Controller
public class AuthWebController {

    @GetMapping("/")
    public String inicio() {
        return "redirect:/practicas";
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/error/403")
    public String accesoDenegado(HttpServletResponse response, Model model) {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        model.addAttribute("mensajeError", "No tienes permisos para acceder a esta sección o realizar esta operación.");
        return "error/403";
    }
}
