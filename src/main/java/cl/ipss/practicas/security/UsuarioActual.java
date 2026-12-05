package cl.ipss.practicas.security;

import cl.ipss.practicas.model.RolUsuario;

/**
 * Representación ligera del usuario autenticado desacoplada de la capa HTTP.
 */
public record UsuarioActual(Long id, String username, RolUsuario rol) {

    public boolean esProfesor() {
        return rol == RolUsuario.PROFESOR;
    }

    public boolean esEstudiante() {
        return rol == RolUsuario.ESTUDIANTE;
    }
}
