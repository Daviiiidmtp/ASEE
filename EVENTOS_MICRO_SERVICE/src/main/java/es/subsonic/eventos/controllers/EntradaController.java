package es.subsonic.eventos.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import es.subsonic.eventos.models.dto.Entrada;
import es.subsonic.eventos.models.dto.EntradaRequest;
import es.subsonic.eventos.models.dto.EstadoEntradaRequest;
import es.subsonic.eventos.models.dto.Mensaje;
import es.subsonic.eventos.security.Autenticacion;
import es.subsonic.eventos.services.EntradaService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/entradas")
public class EntradaController {

    private static final String AUTH = "Authorization";

    private final EntradaService servicio;
    private final Autenticacion auth;

    public EntradaController(EntradaService servicio, Autenticacion auth) {
        this.servicio = servicio;
        this.auth = auth;
    }

    @GetMapping
    public List<Entrada> obtenerEntradas(@RequestHeader(value = AUTH, required = false) String authorization) {
        return servicio.listar(auth.requerirUsuario(authorization));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Entrada crearEntrada(@RequestHeader(value = AUTH, required = false) String authorization,
            @Valid @RequestBody EntradaRequest body) {
        return servicio.crear(body, auth.requerirUsuario(authorization));
    }

    @GetMapping("/{id_entrada}")
    public Entrada obtenerEntradaPorId(@RequestHeader(value = AUTH, required = false) String authorization,
            @PathVariable("id_entrada") String idEntrada) {
        return servicio.obtener(idEntrada, auth.requerirUsuario(authorization));
    }

    @PutMapping("/{id_entrada}")
    public Entrada actualizarEntrada(@RequestHeader(value = AUTH, required = false) String authorization,
            @PathVariable("id_entrada") String idEntrada, @Valid @RequestBody EntradaRequest body) {
        auth.requerirAdmin(authorization);
        return servicio.actualizar(idEntrada, body);
    }

    @PatchMapping("/{id_entrada}")
    public Entrada cambiarEstadoEntrada(@RequestHeader(value = AUTH, required = false) String authorization,
            @PathVariable("id_entrada") String idEntrada, @Valid @RequestBody EstadoEntradaRequest body) {
        return servicio.cambiarEstado(idEntrada, body, auth.requerirUsuario(authorization));
    }

    @DeleteMapping("/{id_entrada}")
    public Mensaje eliminarEntrada(@RequestHeader(value = AUTH, required = false) String authorization,
            @PathVariable("id_entrada") String idEntrada) {
        auth.requerirAdmin(authorization);
        return servicio.eliminar(idEntrada);
    }
}
