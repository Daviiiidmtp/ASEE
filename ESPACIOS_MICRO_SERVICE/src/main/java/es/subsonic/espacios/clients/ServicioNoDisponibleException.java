package es.subsonic.espacios.clients;

import org.springframework.http.HttpStatus;

import es.subsonic.espacios.services.ErrorServicio;

/** Otro microservicio no responde o devuelve un error inesperado (se responde 500). */
public class ServicioNoDisponibleException extends ErrorServicio {

    public ServicioNoDisponibleException(String servicio, Throwable causa) {
        super(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor");
        initCause(causa);
        this.servicio = servicio;
    }

    private final String servicio;

    public String getServicio() {
        return servicio;
    }
}
