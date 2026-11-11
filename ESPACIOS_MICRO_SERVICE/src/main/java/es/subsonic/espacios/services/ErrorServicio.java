package es.subsonic.espacios.services;

import org.springframework.http.HttpStatus;

/**
 * Error de negocio con su código HTTP. ManejadorErrores lo convierte en
 * {"mensaje": "..."} (esquema Mensaje).
 */
public class ErrorServicio extends RuntimeException {

    private final HttpStatus estado;

    public ErrorServicio(HttpStatus estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }

    public HttpStatus getEstado() {
        return estado;
    }

    public static ErrorServicio peticionInvalida(String mensaje) {
        return new ErrorServicio(HttpStatus.BAD_REQUEST, mensaje);
    }

    public static ErrorServicio noAutorizado() {
        return new ErrorServicio(HttpStatus.UNAUTHORIZED, "No autorizado");
    }

    public static ErrorServicio accesoDenegado(String mensaje) {
        return new ErrorServicio(HttpStatus.FORBIDDEN, mensaje);
    }

    public static ErrorServicio noEncontrado(String mensaje) {
        return new ErrorServicio(HttpStatus.NOT_FOUND, mensaje);
    }

    public static ErrorServicio errorInterno() {
        return new ErrorServicio(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor");
    }
}
