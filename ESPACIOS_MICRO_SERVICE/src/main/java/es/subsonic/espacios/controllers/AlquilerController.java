package es.subsonic.espacios.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import es.subsonic.espacios.models.dto.AlquilerRequest;
import es.subsonic.espacios.models.dto.AlquilerResponse;
import es.subsonic.espacios.models.dto.EstadoAlquilerRequest;
import es.subsonic.espacios.security.Autenticacion;
import es.subsonic.espacios.services.AlquilerService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class AlquilerController {

    private static final String AUTH = "Authorization";

    private final AlquilerService servicio;
    private final Autenticacion auth;

    public AlquilerController(AlquilerService servicio, Autenticacion auth) {
        this.servicio = servicio;
        this.auth = auth;
    }

    @PostMapping("/espacios/{id_espacio}/alquileres")
    @ResponseStatus(HttpStatus.CREATED)
    public AlquilerResponse solicitarAlquiler(@RequestHeader(value = AUTH, required = false) String authorization,
            @PathVariable("id_espacio") int idEspacio, @Valid @RequestBody AlquilerRequest body) {
        return servicio.solicitar(idEspacio, body, auth.requerirUsuario(authorization));
    }

    @GetMapping("/espacios/{id_espacio}/alquileres")
    public List<AlquilerResponse> obtenerAlquileresEspacio(
            @RequestHeader(value = AUTH, required = false) String authorization,
            @PathVariable("id_espacio") int idEspacio) {
        return servicio.deEspacio(idEspacio, auth.requerirUsuario(authorization));
    }

    @GetMapping("/alquileres/{id_alquiler}")
    public AlquilerResponse obtenerAlquiler(@RequestHeader(value = AUTH, required = false) String authorization,
            @PathVariable("id_alquiler") int idAlquiler) {
        return servicio.obtener(idAlquiler, auth.requerirUsuario(authorization));
    }

    @PatchMapping("/alquileres/{id_alquiler}")
    public AlquilerResponse actualizarEstadoAlquiler(
            @RequestHeader(value = AUTH, required = false) String authorization,
            @PathVariable("id_alquiler") int idAlquiler, @Valid @RequestBody EstadoAlquilerRequest body) {
        return servicio.cambiarEstado(idAlquiler, body, auth.requerirUsuario(authorization));
    }

    @GetMapping("/proveedores/{id_proveedor}/alquileres")
    public List<AlquilerResponse> obtenerAlquileresProveedor(
            @RequestHeader(value = AUTH, required = false) String authorization,
            @PathVariable("id_proveedor") String idProveedor) {
        return servicio.deProveedor(idProveedor, auth.requerirUsuario(authorization));
    }
}
