package org.openapitools.api;

import org.openapitools.model.AlquilerResponse;
import org.openapitools.model.EstadoAlquilerRequest;
import org.openapitools.persistence.EspaciosRepository;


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
public class AlquileresApiController implements AlquileresApi {

    private final NativeWebRequest request;
    private final EspaciosRepository repository;

    @Autowired
    public AlquileresApiController(NativeWebRequest request, EspaciosRepository repository) {
        this.request = request;
        this.repository = repository;
    }

    @Override
    public Optional<NativeWebRequest> getRequest() {
        return Optional.ofNullable(request);
    }

    @Override
    public ResponseEntity<AlquilerResponse> actualizarEstadoAlquiler(
            Integer idAlquiler, EstadoAlquilerRequest estadoAlquilerRequest) {
        if (estadoAlquilerRequest == null || estadoAlquilerRequest.getEstado() == null) {
            return ResponseEntity.badRequest().build();
        }
        AlquilerResponse.EstadoEnum estado =
                AlquilerResponse.EstadoEnum.fromValue(estadoAlquilerRequest.getEstado().getValue());
        return repository.updateEstadoAlquiler(idAlquiler, estado)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<AlquilerResponse> obtenerAlquiler(Integer idAlquiler) {
        return repository.findAlquiler(idAlquiler)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
