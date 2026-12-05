package cl.ipss.practicas.exception;

/**
 * Se lanza cuando una regla de dominio es infringida, como asignar un jefe directo de otra empresa (HTTP 400).
 */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String message) {
        super(message);
    }
}
