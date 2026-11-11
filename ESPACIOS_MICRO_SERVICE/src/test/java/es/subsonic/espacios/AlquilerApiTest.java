package es.subsonic.espacios;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AlquilerApiTest extends ApiTest {

    private static final String INICIO = "2026-07-17T08:00:00Z";
    private static final String FIN = "2026-07-28T20:00:00Z";

    private int espacio;

    @BeforeEach
    void preparar() throws Exception {
        espacio = crearEspacio(espacio(1));
        conUsuarios();
    }

    private int solicitar(String token, Map<String, Object> datos) throws Exception {
        return cuerpo(mvc.perform(conCuerpo(post("/api/espacios/" + espacio + "/alquileres").header(AUTH, token),
                datos)).andExpect(status().isCreated())).get("id_alquiler").asInt();
    }

    @Test
    void elProveedorSolicitaUnAlquilerPendiente() throws Exception {
        mvc.perform(conCuerpo(post("/api/espacios/" + espacio + "/alquileres").header(AUTH, PROVEEDOR),
                alquiler("2", 1, INICIO, FIN)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id_alquiler").isNumber())
                .andExpect(jsonPath("$.proveedor_id").value("2"))
                .andExpect(jsonPath("$.evento_id").value(1))
                .andExpect(jsonPath("$.estado").value("pendiente"))
                .andExpect(jsonPath("$.fecha_ini").value(INICIO))
                .andExpect(jsonPath("$.fecha_fin").value(FIN))
                .andExpect(jsonPath("$.resumenEspacio.precio").value(350.0))
                .andExpect(jsonPath("$.resumenEspacio.dimensiones").value("3x3 m"));
        // Con su correo no vale: proveedor_id es su identificador de Usuario
        mvc.perform(conCuerpo(post("/api/espacios/" + espacio + "/alquileres").header(AUTH, PROVEEDOR),
                alquiler("proveedor@subsonic.com", 1, "2026-08-01T00:00:00Z", "2026-08-02T00:00:00Z")))
                .andExpect(mensaje(403));
    }

    @Test
    void soloProveedoresYASuNombre() throws Exception {
        mvc.perform(conCuerpo(post("/api/espacios/" + espacio + "/alquileres"),
                alquiler("2", 1, INICIO, FIN))).andExpect(mensaje(401));
        mvc.perform(conCuerpo(post("/api/espacios/" + espacio + "/alquileres").header(AUTH, CLIENTE),
                alquiler("1", 1, INICIO, FIN))).andExpect(mensaje(403));
        mvc.perform(conCuerpo(post("/api/espacios/" + espacio + "/alquileres").header(AUTH, OTRO_PROVEEDOR),
                alquiler("2", 1, INICIO, FIN))).andExpect(mensaje(403));
        solicitar(ADMIN, alquiler("2", 1, INICIO, FIN));
    }

    @Test
    void solicitudesNoValidas() throws Exception {
        String ruta = "/api/espacios/" + espacio + "/alquileres";
        mvc.perform(conCuerpo(post(ruta).header(AUTH, PROVEEDOR), alquiler("2", 1, FIN, INICIO)))
                .andExpect(mensaje(400));
        mvc.perform(conCuerpo(post(ruta).header(AUTH, PROVEEDOR), alquiler("2", 2, INICIO, FIN)))
                .andExpect(mensaje(400));
        mvc.perform(conCuerpo(post(ruta).header(AUTH, PROVEEDOR), alquiler("2", 1, "ayer", FIN)))
                .andExpect(mensaje(400));
        mvc.perform(conCuerpo(post(ruta).header(AUTH, PROVEEDOR), alquiler("", 1, INICIO, FIN)))
                .andExpect(mensaje(400));
        mvc.perform(conCuerpo(post("/api/espacios/9999/alquileres").header(AUTH, PROVEEDOR),
                alquiler("2", 1, INICIO, FIN))).andExpect(mensaje(404));
    }

    @Test
    void festivalQueYaNoExisteEnEventos400() throws Exception {
        when(eventos.configurado()).thenReturn(true);
        when(eventos.existeFestival(1)).thenReturn(false);
        mvc.perform(conCuerpo(post("/api/espacios/" + espacio + "/alquileres").header(AUTH, PROVEEDOR),
                alquiler("2", 1, INICIO, FIN))).andExpect(mensaje(400));
    }

    @Test
    void espacioNoDisponibleOFechasOcupadas400() throws Exception {
        solicitar(PROVEEDOR, alquiler("2", 1, INICIO, FIN));
        mvc.perform(conCuerpo(post("/api/espacios/" + espacio + "/alquileres").header(AUTH, OTRO_PROVEEDOR),
                alquiler("4", 1, "2026-07-20T00:00:00Z", "2026-07-30T00:00:00Z")))
                .andExpect(mensaje(400));
        // Justo después sí se puede
        solicitar(OTRO_PROVEEDOR, alquiler("4", 1, FIN, "2026-07-30T00:00:00Z"));

        int ocupado = crearEspacio(espacio(1, "disponibilidad", false));
        mvc.perform(conCuerpo(post("/api/espacios/" + ocupado + "/alquileres").header(AUTH, PROVEEDOR),
                alquiler("2", 1, INICIO, FIN))).andExpect(mensaje(400));
    }

    @Test
    void unAlquilerCanceladoLiberaLasFechas() throws Exception {
        int id = solicitar(PROVEEDOR, alquiler("2", 1, INICIO, FIN));
        mvc.perform(conCuerpo(patch("/api/alquileres/" + id).header(AUTH, PROVEEDOR), Map.of("estado", "cancelado")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("cancelado"));
        solicitar(OTRO_PROVEEDOR, alquiler("4", 1, INICIO, FIN));
    }

    @Test
    void alquileresDelEspacio() throws Exception {
        solicitar(PROVEEDOR, alquiler("2", 1, INICIO, FIN));
        solicitar(OTRO_PROVEEDOR, alquiler("4", 1, FIN, "2026-07-30T00:00:00Z"));
        String ruta = "/api/espacios/" + espacio + "/alquileres";
        mvc.perform(get(ruta).header(AUTH, ADMIN)).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get(ruta).header(AUTH, PROVEEDOR)).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].proveedor_id").value("2"));
        mvc.perform(get(ruta).header(AUTH, CLIENTE)).andExpect(mensaje(403));
        mvc.perform(get(ruta)).andExpect(mensaje(401));
        mvc.perform(get("/api/espacios/9999/alquileres").header(AUTH, ADMIN)).andExpect(mensaje(404));
    }

    @Test
    void obtenerAlquiler() throws Exception {
        int id = solicitar(PROVEEDOR, alquiler("2", 1, INICIO, FIN));
        mvc.perform(get("/api/alquileres/" + id).header(AUTH, PROVEEDOR)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id_alquiler").value(id));
        mvc.perform(get("/api/alquileres/" + id).header(AUTH, ADMIN)).andExpect(status().isOk());
        mvc.perform(get("/api/alquileres/" + id).header(AUTH, OTRO_PROVEEDOR)).andExpect(mensaje(403));
        mvc.perform(get("/api/alquileres/" + id)).andExpect(mensaje(401));
        mvc.perform(get("/api/alquileres/9999").header(AUTH, ADMIN)).andExpect(mensaje(404));
    }

    @Test
    void cambiarEstado() throws Exception {
        int id = solicitar(PROVEEDOR, alquiler("2", 1, INICIO, FIN));
        String ruta = "/api/alquileres/" + id;
        mvc.perform(conCuerpo(patch(ruta).header(AUTH, PROVEEDOR), Map.of("estado", "confirmado")))
                .andExpect(mensaje(403));
        mvc.perform(conCuerpo(patch(ruta).header(AUTH, OTRO_PROVEEDOR), Map.of("estado", "cancelado")))
                .andExpect(mensaje(403));
        mvc.perform(conCuerpo(patch(ruta).header(AUTH, ADMIN), Map.of("estado", "confirmado")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("confirmado"));
        mvc.perform(conCuerpo(patch(ruta).header(AUTH, ADMIN), Map.of("estado", "aprobado"))).andExpect(mensaje(400));
        mvc.perform(conCuerpo(patch(ruta).header(AUTH, ADMIN), Map.of())).andExpect(mensaje(400));
        mvc.perform(conCuerpo(patch(ruta).header(AUTH, ADMIN), Map.of("estado", "finalizado")))
                .andExpect(jsonPath("$.estado").value("finalizado"));
        mvc.perform(conCuerpo(patch(ruta).header(AUTH, PROVEEDOR), Map.of("estado", "cancelado")))
                .andExpect(mensaje(400));
        mvc.perform(conCuerpo(patch("/api/alquileres/9999").header(AUTH, ADMIN), Map.of("estado", "cancelado")))
                .andExpect(mensaje(404));
        mvc.perform(conCuerpo(patch(ruta), Map.of("estado", "cancelado"))).andExpect(mensaje(401));
    }

    @Test
    void alquileresDelProveedor() throws Exception {
        solicitar(PROVEEDOR, alquiler("2", 1, INICIO, FIN));
        solicitar(OTRO_PROVEEDOR, alquiler("4", 1, FIN, "2026-07-30T00:00:00Z"));
        // El administrador ve los de cualquier proveedor
        mvc.perform(get("/api/proveedores/4/alquileres").header(AUTH, ADMIN))
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/proveedores/99/alquileres").header(AUTH, ADMIN))
                .andExpect(jsonPath("$.length()").value(0));
        // Un proveedor solo los suyos, por su identificador
        mvc.perform(get("/api/proveedores/2/alquileres").header(AUTH, PROVEEDOR))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].proveedor_id").value("2"));
        mvc.perform(get("/api/proveedores/4/alquileres").header(AUTH, PROVEEDOR)).andExpect(mensaje(403));
        mvc.perform(get("/api/proveedores/proveedor@subsonic.com/alquileres").header(AUTH, PROVEEDOR))
                .andExpect(mensaje(403));
        // Sin rol proveedor no, aunque sea su propio identificador
        mvc.perform(get("/api/proveedores/1/alquileres").header(AUTH, CLIENTE)).andExpect(mensaje(403));
        mvc.perform(get("/api/proveedores/2/alquileres")).andExpect(mensaje(401));
    }

    @Test
    void borrarElEspacioBorraSusAlquileres() throws Exception {
        int id = solicitar(PROVEEDOR, alquiler("2", 1, INICIO, FIN));
        mvc.perform(delete("/api/espacios/" + espacio).header(AUTH, ADMIN)).andExpect(mensaje(200));
        mvc.perform(get("/api/alquileres/" + id).header(AUTH, ADMIN)).andExpect(mensaje(404));
    }
}
