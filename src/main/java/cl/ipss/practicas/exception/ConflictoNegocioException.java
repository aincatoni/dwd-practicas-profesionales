package cl.ipss.practicas.exception;

/**
 * Se lanza ante duplicados de claves únicas o conflictos de integridad referencial (HTTP 409).
 */
public class ConflictoNegocioException extends RuntimeException {
    public ConflictoNegocioException(String message) {
        super(message);
    }
}
