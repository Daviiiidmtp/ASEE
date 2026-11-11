package es.subsonic.espacios.controllers;

import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import es.subsonic.espacios.clients.ServicioNoDisponibleException;
import es.subsonic.espacios.models.dto.Mensaje;
import es.subsonic.espacios.services.ErrorServicio;

/** Todos los errores salen como {"mensaje": "..."} (esquema Mensaje) con su código HTTP. */
@RestControllerAdvice
public class ManejadorErrores {

    private static final Logger log = LoggerFactory.getLogger(ManejadorErrores.class);
    private static final String INCORRECTA = "Solicitud incorrecta";

    private static ResponseEntity<Mensaje> respuesta(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(new Mensaje(mensaje));
    }

    @ExceptionHandler(ServicioNoDisponibleException.class)
    public ResponseEntity<Mensaje> servicioNoDisponible(ServicioNoDisponibleException e) {
        log.error("Microservicio de {} no disponible", e.getServicio(), e.getCause());
        return respuesta(e.getEstado(), e.getMessage());
    }

    @ExceptionHandler(ErrorServicio.class)
    public ResponseEntity<Mensaje> errorServicio(ErrorServicio e) {
        return respuesta(e.getEstado(), e.getMessage());
    }

    /** Campos del cuerpo que no cumplen el esquema (@Valid). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Mensaje> cuerpoNoValido(MethodArgumentNotValidException e) {
        String detalle = e.getBindingResult().getFieldErrors().stream()
                .map(ManejadorErrores::campo)
                .distinct()
                .collect(Collectors.joining(", "));
        return respuesta(HttpStatus.BAD_REQUEST, INCORRECTA + (detalle.isEmpty() ? "" : ": " + detalle));
    }

    private static String campo(FieldError error) {
        return error.getField() + " " + error.getDefaultMessage();
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<Mensaje> parametroNoValido(HandlerMethodValidationException e) {
        return respuesta(HttpStatus.BAD_REQUEST, INCORRECTA);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Mensaje> jsonNoValido(HttpMessageNotReadableException e) {
        return respuesta(HttpStatus.BAD_REQUEST, INCORRECTA + ": el cuerpo no es un JSON válido para esta operación");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Mensaje> tipoNoSoportado(HttpMediaTypeNotSupportedException e) {
        return respuesta(HttpStatus.BAD_REQUEST, INCORRECTA + ": el cuerpo debe enviarse como application/json");
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Mensaje> faltaParametro(MissingServletRequestParameterException e) {
        return respuesta(HttpStatus.BAD_REQUEST, INCORRECTA + ": falta el parámetro " + e.getParameterName());
    }

    /** Un id de la ruta que no es un número no corresponde a ningún recurso: 404. En la query: 400. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Mensaje> tipoIncorrecto(MethodArgumentTypeMismatchException e) {
        boolean enLaRuta = e.getParameter().hasParameterAnnotation(
                org.springframework.web.bind.annotation.PathVariable.class);
        return enLaRuta
                ? respuesta(HttpStatus.NOT_FOUND, "Recurso no encontrado")
                : respuesta(HttpStatus.BAD_REQUEST, INCORRECTA + ": " + e.getName() + " no es válido");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Mensaje> rutaNoExiste(NoResourceFoundException e) {
        return respuesta(HttpStatus.NOT_FOUND, "Recurso no encontrado");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Mensaje> metodoNoPermitido(HttpRequestMethodNotSupportedException e) {
        return respuesta(HttpStatus.METHOD_NOT_ALLOWED, "Método no permitido");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Mensaje> noControlado(Exception e) {
        log.error("Error no controlado", e);
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor");
    }
}
