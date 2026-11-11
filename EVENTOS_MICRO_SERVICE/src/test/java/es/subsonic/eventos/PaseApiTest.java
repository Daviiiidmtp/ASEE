package es.subsonic.eventos;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class PaseApiTest extends ApiTest {

    @Test
    void listaVacia() throws Exception {
        mvc.perform(get("/api/pases")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void crearDevuelveElPase() throws Exception {
        mvc.perform(conCuerpo(post("/api/pases").header(AUTH, ADMIN), Map.of("nombre", "Weekend Pass", "precio", 199.0)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id_pase").isNumber())
                .andExpect(jsonPath("$.nombre").value("Weekend Pass"))
                .andExpect(jsonPath("$.precio").value(199.0));
    }

    @Test
    void crearSinToken401() throws Exception {
        mvc.perform(conCuerpo(post("/api/pases"), Map.of("nombre", "X", "precio", 1))).andExpect(mensaje(401));
    }

    @Test
    void crearNoAdmin403() throws Exception {
        mvc.perform(conCuerpo(post("/api/pases").header(AUTH, "Bearer otro"), Map.of("nombre", "X", "precio", 1)))
                .andExpect(mensaje(403));
    }

    @Test
    void crearConDatosMalos400() throws Exception {
        mvc.perform(conCuerpo(post("/api/pases").header(AUTH, ADMIN), Map.of("nombre", "", "precio", 1)))
                .andExpect(mensaje(400));
        mvc.perform(conCuerpo(post("/api/pases").header(AUTH, ADMIN), Map.of("nombre", "X", "precio", -5)))
                .andExpect(mensaje(400));
        mvc.perform(conCuerpo(post("/api/pases").header(AUTH, ADMIN), Map.of("nombre", "X")))
                .andExpect(mensaje(400));
    }

    @Test
    void obtenerYNoExiste() throws Exception {
        int id = crearPase("Day Pass", 89.5);
        mvc.perform(get("/api/pases/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.precio").value(89.5));
        mvc.perform(get("/api/pases/9999")).andExpect(mensaje(404));
        mvc.perform(get("/api/pases/abc")).andExpect(mensaje(404));
    }

    @Test
    void actualizar() throws Exception {
        int id = crearPase("Day Pass", 89.5);
        mvc.perform(conCuerpo(put("/api/pases/" + id).header(AUTH, ADMIN), Map.of("nombre", "VIP", "precio", 300)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("VIP"));
        mvc.perform(conCuerpo(put("/api/pases/9999").header(AUTH, ADMIN), Map.of("nombre", "VIP", "precio", 300)))
                .andExpect(mensaje(404));
    }

    @Test
    void eliminarLoQuitaDeSusFestivales() throws Exception {
        int id = crearPase("Day Pass", 89.5);
        int festival = crearFestival(festival("Subsonic", "ids_pases", List.of(id)));
        mvc.perform(delete("/api/pases/" + id).header(AUTH, ADMIN)).andExpect(mensaje(200));
        mvc.perform(get("/api/festivales/" + festival + "/pases")).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(delete("/api/pases/" + id).header(AUTH, ADMIN)).andExpect(mensaje(404));
    }
}
