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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import es.subsonic.eventos.models.dto.ArtistaResumeResponse;
import es.subsonic.eventos.models.dto.CalendarioItem;
import es.subsonic.eventos.models.dto.Festival;
import es.subsonic.eventos.models.dto.FestivalRequest;
import es.subsonic.eventos.models.dto.HorariosResponse;
import es.subsonic.eventos.models.dto.Mensaje;
import es.subsonic.eventos.models.dto.Pase;
import es.subsonic.eventos.models.dto.ProveedorEvento;
import es.subsonic.eventos.models.dto.ServiciosResponse;
import es.subsonic.eventos.security.Autenticacion;
import es.subsonic.eventos.services.FestivalService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/festivales")
public class FestivalController {

    private static final String AUTH = "Authorization";

    private final FestivalService servicio;
    private final Autenticacion auth;

    public FestivalController(FestivalService servicio, Autenticacion auth) {
        this.servicio = servicio;
        this.auth = auth;
    }

    @GetMapping
    public List<Festival> obtenerFestivales() {
        return servicio.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Festival crearFestival(@RequestHeader(value = AUTH, required = false) String authorization,
            @Valid @RequestBody FestivalRequest body) {
        return servicio.crear(body, auth.requerirAdmin(authorization));
    }

    @GetMapping("/calendario")
    public List<CalendarioItem> getCalendario() {
        return servicio.calendario();
    }

    @GetMapping("/busqueda")
    public List<Festival> buscarFestivales(@RequestParam(value = "q", required = false) String q,
            @RequestParam(value = "fecha", required = false) String fecha,
            @RequestParam(value = "ubicacion", required = false) String ubicacion) {
        return servicio.buscar(q, fecha, ubicacion);
    }

    @GetMapping("/{id_festival}")
    public Festival obtenerFestivalPorId(@PathVariable("id_festival") int idFestival) {
        return servicio.obtener(idFestival);
    }

    @PutMapping("/{id_festival}")
    public Festival actualizarFestival(@RequestHeader(value = AUTH, required = false) String authorization,
            @PathVariable("id_festival") int idFestival, @Valid @RequestBody FestivalRequest body) {
        return servicio.actualizar(idFestival, body, auth.requerirAdmin(authorization));
    }

    @DeleteMapping("/{id_festival}")
    public Mensaje eliminarFestival(@RequestHeader(value = AUTH, required = false) String authorization,
            @PathVariable("id_festival") int idFestival) {
        return servicio.eliminar(idFestival, auth.requerirAdmin(authorization));
    }

    @GetMapping("/{id_festival}/artistas")
    public List<ArtistaResumeResponse> getArtistas(@PathVariable("id_festival") int idFestival) {
        return servicio.artistas(idFestival);
    }

    @GetMapping("/{id_festival}/horarios")
    public HorariosResponse getHorarios(@PathVariable("id_festival") int idFestival) {
        return servicio.horarios(idFestival);
    }

    @GetMapping("/{id_festival}/servicios")
    public ServiciosResponse getServicios(@PathVariable("id_festival") int idFestival) {
        return servicio.servicios(idFestival);
    }

    @GetMapping("/{id_festival}/pases")
    public List<Pase> getPases(@PathVariable("id_festival") int idFestival) {
        return servicio.pases(idFestival);
    }

    @GetMapping("/{id_festival}/proveedores")
    public List<ProveedorEvento> obtenerProveedoresDelEvento(
            @RequestHeader(value = AUTH, required = false) String authorization,
            @PathVariable("id_festival") int idFestival) {
        return servicio.proveedores(idFestival, auth.requerirAdmin(authorization));
    }
}
