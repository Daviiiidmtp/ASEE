package org.openapitools.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.openapitools.model.AlquilerRequest;
import org.openapitools.model.AlquilerResponse;
import org.openapitools.model.EspacioRequest;

class EspaciosRepositoryTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void storesSpacesAndServicesAcrossRepositoryInstances() {
        Path database = temporaryDirectory.resolve("espacios.db");
        EspaciosRepository repository = new EspaciosRepository(database);
        EspacioRequest espacio = new EspacioRequest(
                "espacio-1", "puesto", 120.0f, 20, true, "festival-1");
        espacio.setDimensiones("3x3 m");
        espacio.setServicios(List.of("electricidad", "agua", "electricidad"));

        assertTrue(repository.createEspacio(espacio));
        assertEquals(1, repository.findEspacios(
                "PUESTO", null, null, 100.0f, 150.0f, "festival-1", true).size());

        EspaciosRepository reopenedRepository = new EspaciosRepository(database);
        assertEquals(List.of("electricidad", "agua"),
                reopenedRepository.findServicios("espacio-1").orElseThrow());
        assertEquals("3x3 m",
                reopenedRepository.findEspacio("espacio-1").orElseThrow().getDimensiones());
    }

    @Test
    void createsBookingsRejectsOverlapsAndPersistsStateChanges() {
        EspaciosRepository repository = new EspaciosRepository(
                temporaryDirectory.resolve("reservas.db"));
        EspacioRequest espacio = new EspacioRequest(
                "espacio-2", "escenario", 300.0f, 100, true, "festival-2");
        espacio.setDimensiones("10x10 m");
        assertTrue(repository.createEspacio(espacio));

        AlquilerRequest firstRequest = booking(
                "proveedor-1", "2026-11-01T10:00:00Z", "2026-11-01T12:00:00Z");
        AlquilerResponse first = repository.createAlquiler("espacio-2", firstRequest)
                .orElseThrow();
        assertEquals(AlquilerResponse.EstadoEnum.PENDIENTE, first.getEstado());
        assertEquals(300.0f, first.getResumenEspacio().getPrecio());

        AlquilerRequest overlapping = booking(
                "proveedor-2", "2026-11-01T11:00:00Z", "2026-11-01T13:00:00Z");
        assertTrue(repository.createAlquiler("espacio-2", overlapping).isEmpty());

        AlquilerResponse updated = repository.updateEstadoAlquiler(
                first.getIdAlquiler(), AlquilerResponse.EstadoEnum.CONFIRMADO).orElseThrow();
        assertEquals(AlquilerResponse.EstadoEnum.CONFIRMADO, updated.getEstado());
        assertEquals(1, repository.findAlquileresPorProveedor("proveedor-1").size());
        assertFalse(repository.findAlquiler(999).isPresent());
    }

    private static AlquilerRequest booking(
            String supplier, String start, String end) {
        return new AlquilerRequest(
                supplier,
                "festival-2",
                OffsetDateTime.parse(start),
                OffsetDateTime.parse(end));
    }
}
