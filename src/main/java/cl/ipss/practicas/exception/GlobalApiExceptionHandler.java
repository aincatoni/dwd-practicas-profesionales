package cl.ipss.practicas.exception;

import cl.ipss.practicas.dto.response.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manejador global uniforme de errores JSON exclusivo para los controladores REST (/api/**).
 */
@RestControllerAdvice(basePackages = "cl.ipss.practicas.controller.api")
public class GlobalApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex,
                                                             HttpServletRequest request) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errores.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return construirRespuesta(
                HttpStatus.BAD_REQUEST,
                "La solicitud contiene errores de validación.",
                request.getRequestURI(),
                errores
        );
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<ApiErrorResponse> handleReglaNegocio(ReglaNegocioException ex,
                                                               HttpServletRequest request) {
        return construirRespuesta(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler(AccesoDenegadoNegocioException.class)
    public ResponseEntity<ApiErrorResponse> handleAccesoDenegado(AccesoDenegadoNegocioException ex,
                                                                 HttpServletRequest request) {
        return construirRespuesta(HttpStatus.FORBIDDEN, ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ApiErrorResponse> handleNoEncontrado(RecursoNoEncontradoException ex,
                                                               HttpServletRequest request) {
        return construirRespuesta(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler(ConflictoNegocioException.class)
    public ResponseEntity<ApiErrorResponse> handleConflicto(ConflictoNegocioException ex,
                                                            HttpServletRequest request) {
        return construirRespuesta(HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiErrorResponse> handleFormatoInvalido(Exception ex,
                                                                  HttpServletRequest request) {
        return construirRespuesta(
                HttpStatus.BAD_REQUEST,
                "Formato de datos inválido en la petición.",
                request.getRequestURI(),
                null
        );
    }

    private ResponseEntity<ApiErrorResponse> construirRespuesta(HttpStatus status,
                                                              String mensaje,
                                                              String ruta,
                                                              Map<String, String> erroresPorCampo) {
        ApiErrorResponse body = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .mensaje(mensaje)
                .ruta(ruta)
                .erroresPorCampo(erroresPorCampo)
                .build();
        return ResponseEntity.status(status).body(body);
    }
}
