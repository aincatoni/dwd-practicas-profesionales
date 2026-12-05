package cl.ipss.practicas.security;

import cl.ipss.practicas.exception.AccesoDenegadoNegocioException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Helper centralizado para extraer el usuario autenticado en controladores REST y Web.
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static UsuarioActual obtenerUsuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails details) {
            return details.toUsuarioActual();
        }
        throw new AccesoDenegadoNegocioException("Sesión no autenticada.");
    }
}
