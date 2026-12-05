package cl.ipss.practicas.exception;

/**
 * Se lanza cuando el perfil autenticado intenta una operación fuera de sus permisos (HTTP 403).
 */
public class AccesoDenegadoNegocioException extends RuntimeException {
    public AccesoDenegadoNegocioException(String message) {
        super(message);
    }
}
