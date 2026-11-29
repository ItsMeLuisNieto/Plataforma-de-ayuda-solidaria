package pe.utp.proyectofinal.config;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import io.jsonwebtoken.JwtException;
import pe.utp.proyectofinal.exception.BusinessException;
import pe.utp.proyectofinal.exception.NotFoundException;

@RestControllerAdvice(annotations = RestController.class)
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> validar(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errores.put(error.getField(),
                        error.getDefaultMessage() != null ? error.getDefaultMessage() : "Valor inválido"));
        return ResponseEntity.badRequest().body(errores);
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<Map<String, String>> solicitudInvalida(Exception ex) {
        return ResponseEntity.badRequest().body(respuesta("Solicitud inválida", null));
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Map<String, String>> noEncontrado(NotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(respuesta(ex.getMessage(), null));
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, String>> reglaNegocio(BusinessException ex) {
        return ResponseEntity.badRequest()
                .body(respuesta(ex.getMessage(), ex.getCode()));
    }

    @ExceptionHandler({BadCredentialsException.class, UsernameNotFoundException.class})
    public ResponseEntity<Map<String, String>> credencialesInvalidas(Exception ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(respuesta("Credenciales inválidas", null));
    }

    @ExceptionHandler(JwtException.class)
    public ResponseEntity<Map<String, String>> tokenInvalido(JwtException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(respuesta("Token inválido o expirado", null));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> sinPermisos(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(respuesta("No tienes permisos para realizar esta acción", null));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> errorInterno(Exception ex) {
        log.error("Error no controlado en la API", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(respuesta("Error interno del servidor", null));
    }

    private Map<String, String> respuesta(String mensaje, String codigo) {
        Map<String, String> cuerpo = new LinkedHashMap<>();
        cuerpo.put("mensaje", mensaje != null ? mensaje : "Error inesperado");
        if (codigo != null) {
            cuerpo.put("codigo", codigo);
        }
        return cuerpo;
    }
}
