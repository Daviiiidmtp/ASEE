package es.subsonic.eventos.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import es.subsonic.eventos.models.dto.Mensaje;
import es.subsonic.eventos.models.dto.Pase;
import es.subsonic.eventos.models.dto.PaseRequest;
import es.subsonic.eventos.security.Autenticacion;
import es.subsonic.eventos.services.PaseService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/pases")
public class PaseController {

    private static final String AUTH = "Authorization";

    private final PaseService servicio;
    private final Autenticacion auth;

    public PaseController(PaseService servicio, Autenticacion auth) {
        this.servicio = servicio;
        this.auth = auth;
    }

    @GetMapping
    public List<Pase> obtenerPases() {
        return servicio.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pase crearPase(@RequestHeader(value = AUTH, required = false) String authorization,
            @Valid @RequestBody PaseRequest body) {
        auth.requerirAdmin(authorization);
        return servicio.crear(body);
    }

    @GetMapping("/{id_pase}")
    public Pase obtenerPasePorId(@PathVariable("id_pase") int idPase) {
        return servicio.obtener(idPase);
    }

    @PutMapping("/{id_pase}")
    public Pase actualizarPase(@RequestHeader(value = AUTH, required = false) String authorization,
            @PathVariable("id_pase") int idPase, @Valid @RequestBody PaseRequest body) {
        auth.requerirAdmin(authorization);
        return servicio.actualizar(idPase, body);
    }

    @DeleteMapping("/{id_pase}")
    public Mensaje eliminarPase(@RequestHeader(value = AUTH, required = false) String authorization,
            @PathVariable("id_pase") int idPase) {
        auth.requerirAdmin(authorization);
        return servicio.eliminar(idPase);
    }
}
