package org.openapitools.api;

import org.openapitools.model.AlquilerRequest;
import org.openapitools.model.AlquilerResponse;
import org.openapitools.model.Espacio;
import org.openapitools.model.EspacioRequest;
import org.openapitools.persistence.EspaciosRepository;
import org.springframework.lang.Nullable;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.context.request.NativeWebRequest;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import jakarta.annotation.Generated;

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-10-19T19:10:40.663180100+02:00[Europe/Madrid]", comments = "Generator version: 7.26.0")
@Controller
@RequestMapping("${openapi.microservicioDeGestinDeEspacios.base-path:/api}")
public class EspaciosApiController implements EspaciosApi {

    private final NativeWebRequest request;
    private final EspaciosRepository repository;

    @Autowired
    public EspaciosApiController(NativeWebRequest request, EspaciosRepository repository) {
        this.request = request;
        this.repository = repository;
    }

    @Override
    public Optional<NativeWebRequest> getRequest() {
        return Optional.ofNullable(request);
    }

    @Override
    public ResponseEntity<Espacio> actualizarEspacio(Integer idEspacio, EspacioRequest espacioRequest) {
        // El id va en la URL; si también se envía en el cuerpo, debe coincidir
        if (!validEspacio(espacioRequest)
                || (espacioRequest.getId() != null && !idEspacio.equals(espacioRequest.getId()))) {
            return ResponseEntity.badRequest().build();
        }
        return repository.updateEspacio(idEspacio, espacioRequest)
                ? ResponseEntity.ok(toEspacio(idEspacio, espacioRequest))
                : ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<String> asociarServicioEspacio(Integer idEspacio, String body) {
        if (!isText(body)) {
            return ResponseEntity.badRequest().build();
        }
        return repository.addServicio(idEspacio, body.trim())
                .map(servicio -> ResponseEntity.status(HttpStatus.CREATED).body(servicio))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<List<Espacio>> buscarEspacios(
            String tipo, String tamaño, String ubicacion, Float precioMin, Float precioMax,
            Integer idFestival, Boolean disponibilidad) {
        if ((idFestival != null && idFestival < 1)
                || (precioMin != null && (!Float.isFinite(precioMin) || precioMin < 0))
                || (precioMax != null && (!Float.isFinite(precioMax) || precioMax < 0))
                || (precioMin != null && precioMax != null && precioMin > precioMax)) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(repository.findEspacios(
                tipo, tamaño, ubicacion, precioMin, precioMax, idFestival, disponibilidad));
    }

    @Override
    public ResponseEntity<Espacio> crearEspacio(EspacioRequest espacioRequest) {
        if (!validEspacio(espacioRequest)) {
            return ResponseEntity.badRequest().build();
        }
        // El id lo genera la base de datos (autoincremental)
        return repository.createEspacio(espacioRequest)
                .map(id -> ResponseEntity.status(HttpStatus.CREATED).body(toEspacio(id, espacioRequest)))
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @Override
    public ResponseEntity<Void> eliminarEspacio(Integer idEspacio) {
        return repository.deleteEspacio(idEspacio)
                ? ResponseEntity.ok().build()
                : ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<List<AlquilerResponse>> obtenerAlquileresEspacio(Integer idEspacio) {
        if (repository.findEspacio(idEspacio).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(repository.findAlquileresPorEspacio(idEspacio));
    }

    @Override
    public ResponseEntity<Espacio> obtenerEspacio(Integer idEspacio) {
        return repository.findEspacio(idEspacio)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<List<String>> obtenerServiciosEspacio(Integer idEspacio) {
        return repository.findServicios(idEspacio)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<AlquilerResponse> solicitarAlquiler(
            Integer idEspacio, AlquilerRequest alquilerRequest) {
        if (!validAlquiler(alquilerRequest)) {
            return ResponseEntity.badRequest().build();
        }
        if (repository.findEspacio(idEspacio).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return repository.createAlquiler(idEspacio, alquilerRequest)
                .map(alquiler -> ResponseEntity.status(HttpStatus.CREATED).body(alquiler))
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    private static boolean validEspacio(EspacioRequest espacio) {
        if (espacio == null || !isText(espacio.getTipo())
                || !isPositive(espacio.getIdFestival()) || espacio.getPrecio() == null
                || !Float.isFinite(espacio.getPrecio()) || espacio.getPrecio() < 0
                || espacio.getCapacidadMaxima() == null || espacio.getCapacidadMaxima() < 1
                || espacio.getDisponibilidad() == null || espacio.getServicios() == null) {
            return false;
        }
        return espacio.getServicios().stream().allMatch(EspaciosApiController::isText);
    }

    private static boolean validAlquiler(AlquilerRequest alquiler) {
        return alquiler != null
                && isText(alquiler.getProveedorId())
                && isPositive(alquiler.getEventoId())
                && alquiler.getFechaIni() != null
                && alquiler.getFechaFin() != null
                && alquiler.getFechaFin().isAfter(alquiler.getFechaIni());
    }

    private static boolean isText(String value) {
        return value != null && !value.isBlank();
    }

    private static boolean isPositive(Integer value) {
        return value != null && value >= 1;
    }

    private static Espacio toEspacio(Integer id, EspacioRequest request) {
        Espacio espacio = new Espacio(
                id,
                request.getTipo().trim(),
                request.getPrecio(),
                request.getCapacidadMaxima(),
                request.getDisponibilidad(),
                request.getIdFestival());
        espacio.setTamaño(request.getTamaño());
        espacio.setUbicacion(request.getUbicacion());
        espacio.setDimensiones(request.getDimensiones());
        espacio.setDescripcion(request.getDescripcion());
        espacio.setServicios(request.getServicios());
        return espacio;
    }
}
