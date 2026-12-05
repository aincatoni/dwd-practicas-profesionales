package cl.ipss.practicas.exception;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Manejador de errores HTML exclusivo para los controladores Web MVC.
 */
@ControllerAdvice(basePackages = "cl.ipss.practicas.controller.web")
public class WebExceptionHandler {

    @ExceptionHandler(AccesoDenegadoNegocioException.class)
    public String handleAccesoDenegado(AccesoDenegadoNegocioException ex,
                                       HttpServletResponse response,
                                       Model model) {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        model.addAttribute("mensajeError", ex.getMessage());
        return "error/403";
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public String handleNoEncontrado(RecursoNoEncontradoException ex,
                                     HttpServletResponse response,
                                     Model model) {
        response.setStatus(HttpStatus.NOT_FOUND.value());
        model.addAttribute("mensajeError", ex.getMessage());
        return "error/404";
    }
}
