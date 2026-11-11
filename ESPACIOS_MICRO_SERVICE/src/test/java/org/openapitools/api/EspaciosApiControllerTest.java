package org.openapitools.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.openapitools.model.AlquilerRequest;
import org.openapitools.model.AlquilerResponse;
import org.openapitools.model.EspacioRequest;
import org.openapitools.model.EstadoAlquilerRequest;
import org.openapitools.persistence.EspaciosRepository;
import org.springframework.http.HttpStatus;

class EspaciosApiControllerTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void managesSpacesServicesAndRentalRequests() {
        EspaciosRepository repository = new EspaciosRepository(
                temporaryDirectory.resolve("api.db"));
        EspaciosApiController espacios = new EspaciosApiController(null, repository);
        AlquileresApiController alquileres = new AlquileresApiController(null, repository);
        ProveedoresApiController proveedores = new ProveedoresApiController(null, repository);

        EspacioRequest espacioRequest = new EspacioRequest(
                "puesto", 80.0f, 10, true, 1);
        espacioRequest.setDimensiones("2x2 m");
        espacioRequest.setServicios(List.of("agua"));
        var creado = espacios.crearEspacio(espacioRequest);
        assertEquals(HttpStatus.CREATED, creado.getStatusCode());
        // El id lo genera la base de datos
        Integer idEspacio = creado.getBody().getId();
        assertEquals(1, idEspacio);
        assertEquals(HttpStatus.OK, espacios.obtenerEspacio(idEspacio).getStatusCode());
        assertEquals(List.of("agua"),
                espacios.obtenerServiciosEspacio(idEspacio).getBody());
        assertEquals(HttpStatus.CREATED,
                espacios.asociarServicioEspacio(idEspacio, "electricidad").getStatusCode());
        assertEquals(List.of("agua", "electricidad"),
                espacios.obtenerServiciosEspacio(idEspacio).getBody());

        AlquilerRequest alquilerRequest = new AlquilerRequest(
                "proveedor-api",
                1,
                OffsetDateTime.parse("2026-12-10T10:00:00Z"),
                OffsetDateTime.parse("2026-12-10T12:00:00Z"));
        var createResponse = espacios.solicitarAlquiler(idEspacio, alquilerRequest);
        AlquilerResponse alquiler = createResponse.getBody();
        assertTrue(alquiler != null);
        assertEquals(HttpStatus.CREATED, createResponse.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, espacios.solicitarAlquiler(
                idEspacio,
                new AlquilerRequest(
                        "otro-proveedor",
                        1,
                        OffsetDateTime.parse("2026-12-10T11:00:00Z"),
                        OffsetDateTime.parse("2026-12-10T13:00:00Z"))).getStatusCode());
        assertEquals(HttpStatus.OK,
                alquileres.obtenerAlquiler(alquiler.getIdAlquiler()).getStatusCode());
        assertEquals(1, proveedores.obtenerAlquileresProveedor("proveedor-api").getBody().size());

        EstadoAlquilerRequest stateRequest = new EstadoAlquilerRequest(
                EstadoAlquilerRequest.EstadoEnum.CONFIRMADO);
        assertEquals(HttpStatus.OK, alquileres.actualizarEstadoAlquiler(
                alquiler.getIdAlquiler(), stateRequest).getStatusCode());
    }

    @Test
    void rejectsInvalidBookingsAndReturnsNotFoundForMissingResources() {
        EspaciosRepository repository = new EspaciosRepository(
                temporaryDirectory.resolve("validation.db"));
        EspaciosApiController controller = new EspaciosApiController(null, repository);

        AlquilerRequest invalidDates = new AlquilerRequest(
                "proveedor",
                1,
                OffsetDateTime.parse("2026-12-10T12:00:00Z"),
                OffsetDateTime.parse("2026-12-10T10:00:00Z"));
        assertEquals(HttpStatus.BAD_REQUEST,
                controller.solicitarAlquiler(999, invalidDates).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND,
                controller.obtenerEspacio(999).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND,
                controller.obtenerServiciosEspacio(999).getStatusCode());
    }
}
