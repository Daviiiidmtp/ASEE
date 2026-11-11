package es.subsonic.espacios.controllers;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.TextNode;

import es.subsonic.espacios.dao.FiltroEspacios;
import es.subsonic.espacios.models.dto.Espacio;
import es.subsonic.espacios.models.dto.EspacioRequest;
import es.subsonic.espacios.models.dto.Mensaje;
import es.subsonic.espacios.security.Autenticacion;
import es.subsonic.espacios.services.ErrorServicio;
import es.subsonic.espacios.services.EspacioService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;

@RestController
@RequestMapping("/api/espacios")
public class EspacioController {

    private static final String AUTH = "Authorization";

    private final EspacioService servicio;
    private final Autenticacion auth;

    public EspacioController(EspacioService servicio, Autenticacion auth) {
        this.servicio = servicio;
        this.auth = auth;
    }

    @GetMapping
    public List<Espacio> buscarEspacios(
            @RequestParam(value = "tipo", required = false) String tipo,
            @RequestParam(value = "tamaño", required = false) String tamano,
            @RequestParam(value = "ubicacion", required = false) String ubicacion,
            @RequestParam(value = "precio_min", required = false) @PositiveOrZero Double precioMin,
            @RequestParam(value = "precio_max", required = false) @PositiveOrZero Double precioMax,
            @RequestParam(value = "id_festival", required = false) @Min(1) Integer idFestival,
            @RequestParam(value = "disponibilidad", required = false) Boolean disponibilidad) {
        return servicio.buscar(new FiltroEspacios(tipo, tamano, ubicacion, precioMin, precioMax, idFestival,
                disponibilidad));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Espacio crearEspacio(@RequestHeader(value = AUTH, required = false) String authorization,
            @Valid @RequestBody EspacioRequest body) {
        auth.requerirAdmin(authorization);
        return servicio.crear(body);
    }

    @GetMapping("/{id_espacio}")
    public Espacio obtenerEspacio(@PathVariable("id_espacio") int idEspacio) {
        return servicio.obtener(idEspacio);
    }

    @PutMapping("/{id_espacio}")
    public Espacio actualizarEspacio(@RequestHeader(value = AUTH, required = false) String authorization,
            @PathVariable("id_espacio") int idEspacio, @Valid @RequestBody EspacioRequest body) {
        auth.requerirAdmin(authorization);
        return servicio.actualizar(idEspacio, body);
    }

    @DeleteMapping("/{id_espacio}")
    public Mensaje eliminarEspacio(@RequestHeader(value = AUTH, required = false) String authorization,
            @PathVariable("id_espacio") int idEspacio) {
        auth.requerirAdmin(authorization);
        return servicio.eliminar(idEspacio);
    }

    @GetMapping("/{id_espacio}/servicios")
    public List<String> obtenerServiciosEspacio(@PathVariable("id_espacio") int idEspacio) {
        return servicio.servicios(idEspacio);
    }

    /** El cuerpo es un string JSON, por ejemplo "agua", y se devuelve igual. */
    @PostMapping("/{id_espacio}/servicios")
    @ResponseStatus(HttpStatus.CREATED)
    public JsonNode asociarServicioEspacio(@RequestHeader(value = AUTH, required = false) String authorization,
            @PathVariable("id_espacio") int idEspacio, @RequestBody JsonNode body) {
        auth.requerirAdmin(authorization);
        if (body == null || !body.isTextual()) {
            throw ErrorServicio.peticionInvalida("Solicitud incorrecta: el cuerpo debe ser un texto, por ejemplo \"agua\"");
        }
        return new TextNode(servicio.asociarServicio(idEspacio, body.asText()));
    }
}
