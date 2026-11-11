package es.subsonic.espacios;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class EspacioApiTest extends ApiTest {

    @Test
    void listaVacia() throws Exception {
        mvc.perform(get("/api/espacios")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void crearDevuelveElEspacioConIdGenerado() throws Exception {
        mvc.perform(conCuerpo(post("/api/espacios").header(AUTH, ADMIN), espacio(1, "id", 999)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.tipo").value("puesto gastronómico"))
                .andExpect(jsonPath("$['tamaño']").value("mediano"))
                .andExpect(jsonPath("$.precio").value(350.0))
                .andExpect(jsonPath("$.capacidad_maxima").value(100))
                .andExpect(jsonPath("$.disponibilidad").value(true))
                .andExpect(jsonPath("$.id_festival").value(1))
                .andExpect(jsonPath("$.servicios[0]").value("agua"))
                .andExpect(jsonPath("$.servicios[1]").value("electricidad"));
        int primero = crearEspacio(espacio(1));
        int segundo = crearEspacio(espacio(1));
        if (segundo != primero + 1) {
            throw new AssertionError("El id debería ser autoincremental: " + primero + " y " + segundo);
        }
    }

    @Test
    void crearSinTokenONoAdmin() throws Exception {
        mvc.perform(conCuerpo(post("/api/espacios"), espacio(1))).andExpect(mensaje(401));
        mvc.perform(conCuerpo(post("/api/espacios").header(AUTH, "Bearer otro"), espacio(1))).andExpect(mensaje(403));
        conUsuarios();
        mvc.perform(conCuerpo(post("/api/espacios").header(AUTH, PROVEEDOR), espacio(1))).andExpect(mensaje(403));
    }

    @Test
    void crearConDatosMalos400() throws Exception {
        mvc.perform(conCuerpo(post("/api/espacios").header(AUTH, ADMIN), espacio(1, "tipo", " ")))
                .andExpect(mensaje(400));
        mvc.perform(conCuerpo(post("/api/espacios").header(AUTH, ADMIN), espacio(1, "precio", -1)))
                .andExpect(mensaje(400));
        mvc.perform(conCuerpo(post("/api/espacios").header(AUTH, ADMIN), espacio(1, "capacidad_maxima", 0)))
                .andExpect(mensaje(400));
        mvc.perform(conCuerpo(post("/api/espacios").header(AUTH, ADMIN), espacio(0)))
                .andExpect(mensaje(400));
        mvc.perform(conCuerpo(post("/api/espacios").header(AUTH, ADMIN), espacio(1, "servicios", List.of(""))))
                .andExpect(mensaje(400));
        mvc.perform(post("/api/espacios").header(AUTH, ADMIN).contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(mensaje(400));
    }

    @Test
    void crearEnUnFestivalQueNoExiste400() throws Exception {
        when(eventos.configurado()).thenReturn(true);
        when(eventos.existeFestival(1)).thenReturn(true);
        when(eventos.existeFestival(99)).thenReturn(false);
        mvc.perform(conCuerpo(post("/api/espacios").header(AUTH, ADMIN), espacio(99))).andExpect(mensaje(400));
        crearEspacio(espacio(1));
    }

    @Test
    void buscarConFiltros() throws Exception {
        crearEspacio(espacio(1));
        crearEspacio(espacio(1, "tipo", "carpa", "precio", 900, "disponibilidad", false));
        crearEspacio(espacio(2, "tamaño", "pequeño", "precio", 250));
        mvc.perform(get("/api/espacios")).andExpect(jsonPath("$.length()").value(3));
        mvc.perform(get("/api/espacios").param("id_festival", "1")).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get("/api/espacios").param("tipo", "CARPA")).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/espacios").param("tamaño", "pequeño")).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/espacios").param("precio_min", "300").param("precio_max", "400"))
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/espacios").param("disponibilidad", "false")).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/espacios").param("ubicacion", "zona de restauración"))
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void buscarConFiltrosMalos400() throws Exception {
        mvc.perform(get("/api/espacios").param("precio_min", "500").param("precio_max", "100"))
                .andExpect(mensaje(400));
        mvc.perform(get("/api/espacios").param("precio_min", "-1")).andExpect(mensaje(400));
        mvc.perform(get("/api/espacios").param("id_festival", "0")).andExpect(mensaje(400));
        mvc.perform(get("/api/espacios").param("id_festival", "abc")).andExpect(mensaje(400));
    }

    @Test
    void buscarPorUnFestivalQueNoExisteEnEventosDevuelveVacio() throws Exception {
        crearEspacio(espacio(5));
        when(eventos.configurado()).thenReturn(true);
        when(eventos.existeFestival(5)).thenReturn(false);
        mvc.perform(get("/api/espacios").param("id_festival", "5")).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void obtenerYNoExiste() throws Exception {
        int id = crearEspacio(espacio(1));
        mvc.perform(get("/api/espacios/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
        mvc.perform(get("/api/espacios/9999")).andExpect(mensaje(404));
        mvc.perform(get("/api/espacios/abc")).andExpect(mensaje(404));
    }

    @Test
    void actualizar() throws Exception {
        int id = crearEspacio(espacio(1));
        mvc.perform(conCuerpo(put("/api/espacios/" + id).header(AUTH, ADMIN),
                espacio(1, "tipo", "carpa", "servicios", List.of("wifi"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.tipo").value("carpa"))
                .andExpect(jsonPath("$.servicios.length()").value(1));
        // Sin servicios se mantienen los que tenía
        Map<String, Object> sinServicios = espacio(1, "tipo", "stand");
        sinServicios.remove("servicios");
        mvc.perform(conCuerpo(put("/api/espacios/" + id).header(AUTH, ADMIN), sinServicios))
                .andExpect(jsonPath("$.servicios[0]").value("wifi"));
        mvc.perform(conCuerpo(put("/api/espacios/" + id).header(AUTH, ADMIN), espacio(1, "id", id + 1)))
                .andExpect(mensaje(400));
        mvc.perform(conCuerpo(put("/api/espacios/9999").header(AUTH, ADMIN), espacio(1))).andExpect(mensaje(404));
        mvc.perform(conCuerpo(put("/api/espacios/" + id), espacio(1))).andExpect(mensaje(401));
    }

    @Test
    void eliminar() throws Exception {
        int id = crearEspacio(espacio(1));
        mvc.perform(delete("/api/espacios/" + id)).andExpect(mensaje(401));
        mvc.perform(delete("/api/espacios/" + id).header(AUTH, ADMIN)).andExpect(mensaje(200));
        mvc.perform(get("/api/espacios/" + id)).andExpect(mensaje(404));
        mvc.perform(delete("/api/espacios/" + id).header(AUTH, ADMIN)).andExpect(mensaje(404));
    }

    @Test
    void servicios() throws Exception {
        int id = crearEspacio(espacio(1));
        mvc.perform(get("/api/espacios/" + id + "/servicios"))
                .andExpect(status().isOk()).andExpect(content().json("[\"agua\",\"electricidad\"]"));
        mvc.perform(post("/api/espacios/" + id + "/servicios").header(AUTH, ADMIN)
                .contentType(MediaType.APPLICATION_JSON).content("\"wifi\""))
                .andExpect(status().isCreated()).andExpect(content().json("\"wifi\""));
        // Repetido no se duplica
        mvc.perform(post("/api/espacios/" + id + "/servicios").header(AUTH, ADMIN)
                .contentType(MediaType.APPLICATION_JSON).content("\"agua\"")).andExpect(status().isCreated());
        mvc.perform(get("/api/espacios/" + id + "/servicios"))
                .andExpect(content().json("[\"agua\",\"electricidad\",\"wifi\"]"));
        mvc.perform(post("/api/espacios/" + id + "/servicios").header(AUTH, ADMIN)
                .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"x\"}")).andExpect(mensaje(400));
        mvc.perform(post("/api/espacios/" + id + "/servicios").header(AUTH, ADMIN)
                .contentType(MediaType.APPLICATION_JSON).content("\" \"")).andExpect(mensaje(400));
        mvc.perform(post("/api/espacios/" + id + "/servicios")
                .contentType(MediaType.APPLICATION_JSON).content("\"wifi\"")).andExpect(mensaje(401));
        mvc.perform(post("/api/espacios/9999/servicios").header(AUTH, ADMIN)
                .contentType(MediaType.APPLICATION_JSON).content("\"wifi\"")).andExpect(mensaje(404));
        mvc.perform(get("/api/espacios/9999/servicios")).andExpect(mensaje(404));
    }
}
