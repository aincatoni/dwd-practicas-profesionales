package cl.ipss.practicas.exception;

/**
 * Se lanza cuando el recurso solicitado no existe en base de datos (HTTP 404).
 */
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String message) {
        super(message);
    }
}
