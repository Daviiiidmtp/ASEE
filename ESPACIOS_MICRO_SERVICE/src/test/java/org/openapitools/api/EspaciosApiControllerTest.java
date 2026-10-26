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
                "espacio-api", "puesto", 80.0f, 10, true, "festival-api");
        espacioRequest.setDimensiones("2x2 m");
        espacioRequest.setServicios(List.of("agua"));
        assertEquals(HttpStatus.CREATED, espacios.crearEspacio(espacioRequest).getStatusCode());
        assertEquals(HttpStatus.OK, espacios.obtenerEspacio("espacio-api").getStatusCode());
        assertEquals(List.of("agua"),
                espacios.obtenerServiciosEspacio("espacio-api").getBody());
        assertEquals(HttpStatus.CREATED,
                espacios.asociarServicioEspacio("espacio-api", "electricidad").getStatusCode());
        assertEquals(List.of("agua", "electricidad"),
                espacios.obtenerServiciosEspacio("espacio-api").getBody());

        AlquilerRequest alquilerRequest = new AlquilerRequest(
                "proveedor-api",
                "festival-api",
                OffsetDateTime.parse("2026-12-10T10:00:00Z"),
                OffsetDateTime.parse("2026-12-10T12:00:00Z"));
        var createResponse = espacios.solicitarAlquiler("espacio-api", alquilerRequest);
        AlquilerResponse alquiler = createResponse.getBody();
        assertTrue(alquiler != null);
        assertEquals(HttpStatus.CREATED, createResponse.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, espacios.solicitarAlquiler(
                "espacio-api",
                new AlquilerRequest(
                        "otro-proveedor",
                        "festival-api",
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
                "festival",
                OffsetDateTime.parse("2026-12-10T12:00:00Z"),
                OffsetDateTime.parse("2026-12-10T10:00:00Z"));
        assertEquals(HttpStatus.BAD_REQUEST,
                controller.solicitarAlquiler("missing", invalidDates).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND,
                controller.obtenerEspacio("missing").getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND,
                controller.obtenerServiciosEspacio("missing").getStatusCode());
    }
}
