package es.subsonic.eventos;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;

import es.subsonic.eventos.clients.ServicioNoDisponibleException;
import es.subsonic.eventos.clients.UsuarioClient.UsuarioRemoto;
import es.subsonic.eventos.services.ErrorServicio;

class EntradaApiTest extends ApiTest {

    private static final String CLIENTE = "Bearer token-cliente";
    private int idFestival;

    @BeforeEach
    void festivalConPase() throws Exception {
        int pase = crearPase("Weekend Pass", 199);
        idFestival = crearFestival(festival("Subsonic Belgium", "ids_pases", List.of(pase)));
    }

    /** Usuario simulado: "token-cliente" es cliente@subsonic.com. */
    private void conUsuario() {
        when(usuarios.configurado()).thenReturn(true);
        when(usuarios.usuarioDelToken("token-cliente"))
                .thenReturn(new UsuarioRemoto("1", "David", "García", "cliente@subsonic.com", "cliente"));
    }

    private Map<String, Object> entrada(Object... cambios) {
        Map<String, Object> datos = new HashMap<>(Map.of(
                "id_festival", idFestival, "evento", "Subsonic Belgium", "fecha", "18 – 27 Julio 2026",
                "lugar", "Dreamville Grounds, Boom", "tipo", "Weekend Pass", "precio", 199.0,
                "comprador_nombre", "David García López", "comprador_email", "cliente@subsonic.com"));
        for (int i = 0; i + 1 < cambios.length; i += 2) {
            datos.put((String) cambios[i], cambios[i + 1]);
        }
        return datos;
    }

    private String comprar(String token) throws Exception {
        JsonNode e = cuerpo(mvc.perform(conCuerpo(post("/api/entradas").header(AUTH, token), entrada()))
                .andExpect(status().isCreated()));
        return e.get("id_entrada").asText();
    }

    @Test
    void clienteCompraSuEntrada() throws Exception {
        conUsuario();
        mvc.perform(conCuerpo(post("/api/entradas").header(AUTH, CLIENTE), entrada("estado", "cancelada")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id_entrada").value(org.hamcrest.Matchers.startsWith("entrada-")))
                .andExpect(jsonPath("$.codigo_qr").value(org.hamcrest.Matchers.startsWith("QR-")))
                .andExpect(jsonPath("$.estado").value("activa"))
                .andExpect(jsonPath("$.solicitud_cancelacion").value(false));
    }

    @Test
    void clienteNoPuedeComprarAOtroNombre403() throws Exception {
        conUsuario();
        mvc.perform(conCuerpo(post("/api/entradas").header(AUTH, CLIENTE), entrada("comprador_email", "otro@x.com")))
                .andExpect(mensaje(403));
    }

    @Test
    void reglasDeLaCompra() throws Exception {
        mvc.perform(conCuerpo(post("/api/entradas").header(AUTH, ADMIN), entrada("id_festival", 9999))).andExpect(mensaje(404));
        mvc.perform(conCuerpo(post("/api/entradas").header(AUTH, ADMIN), entrada("tipo", "VIP"))).andExpect(mensaje(400));
        mvc.perform(conCuerpo(post("/api/entradas").header(AUTH, ADMIN), entrada("precio", 1.0))).andExpect(mensaje(400));
        mvc.perform(conCuerpo(post("/api/entradas").header(AUTH, ADMIN), entrada("comprador_email", "no-es-email"))).andExpect(mensaje(400));
        mvc.perform(conCuerpo(post("/api/entradas").header(AUTH, ADMIN), entrada("estado", "rara"))).andExpect(mensaje(400));
        mvc.perform(conCuerpo(post("/api/entradas"), entrada())).andExpect(mensaje(401));
    }

    @Test
    void cuentaDesactivadaOUsuarioCaido() throws Exception {
        when(usuarios.configurado()).thenReturn(true);
        when(usuarios.usuarioDelToken("desactivada")).thenThrow(ErrorServicio.accesoDenegado("Acceso denegado"));
        when(usuarios.usuarioDelToken("falso")).thenThrow(ErrorServicio.noAutorizado());
        when(usuarios.usuarioDelToken("caido")).thenThrow(new ServicioNoDisponibleException("Usuario", null));
        mvc.perform(conCuerpo(post("/api/entradas").header(AUTH, "Bearer desactivada"), entrada())).andExpect(mensaje(403));
        mvc.perform(conCuerpo(post("/api/entradas").header(AUTH, "Bearer falso"), entrada())).andExpect(mensaje(401));
        mvc.perform(conCuerpo(post("/api/entradas").header(AUTH, "Bearer caido"), entrada())).andExpect(mensaje(500));
    }

    @Test
    void verEntrada() throws Exception {
        conUsuario();
        String id = comprar(CLIENTE);
        mvc.perform(get("/api/entradas/" + id).header(AUTH, CLIENTE)).andExpect(status().isOk())
                .andExpect(jsonPath("$.comprador_email").value("cliente@subsonic.com"));
        mvc.perform(get("/api/entradas/" + id).header(AUTH, ADMIN)).andExpect(status().isOk());
        when(usuarios.usuarioDelToken("otro"))
                .thenReturn(new UsuarioRemoto("2", "Otro", "X", "otro@subsonic.com", "cliente"));
        mvc.perform(get("/api/entradas/" + id).header(AUTH, "Bearer otro")).andExpect(mensaje(403));
        mvc.perform(get("/api/entradas/no-existe").header(AUTH, ADMIN)).andExpect(mensaje(404));
        mvc.perform(get("/api/entradas/" + id)).andExpect(mensaje(401));
    }

    @Test
    void listarSoloAdmin() throws Exception {
        comprar(ADMIN);
        mvc.perform(get("/api/entradas").header(AUTH, ADMIN)).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/entradas").header(AUTH, "Bearer otro")).andExpect(mensaje(403));
        mvc.perform(get("/api/entradas")).andExpect(mensaje(401));
    }

    @Test
    void actualizarYEliminarSoloAdmin() throws Exception {
        String id = comprar(ADMIN);
        mvc.perform(conCuerpo(put("/api/entradas/" + id).header(AUTH, ADMIN),
                entrada("estado", "cancelacion_solicitada", "solicitud_cancelacion", true)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("cancelacion_solicitada"))
                .andExpect(jsonPath("$.solicitud_cancelacion").value(true));
        mvc.perform(conCuerpo(put("/api/entradas/" + id).header(AUTH, "Bearer otro"), entrada())).andExpect(mensaje(403));
        mvc.perform(conCuerpo(put("/api/entradas/no-existe").header(AUTH, ADMIN), entrada())).andExpect(mensaje(404));
        mvc.perform(delete("/api/entradas/" + id).header(AUTH, "Bearer otro")).andExpect(mensaje(403));
        mvc.perform(delete("/api/entradas/" + id).header(AUTH, ADMIN)).andExpect(mensaje(200));
        mvc.perform(delete("/api/entradas/" + id).header(AUTH, ADMIN)).andExpect(mensaje(404));
    }

    @Test
    void laEntradaSeConservaAlBorrarElFestival() throws Exception {
        String id = comprar(ADMIN);
        mvc.perform(delete("/api/festivales/" + idFestival).header(AUTH, ADMIN)).andExpect(status().isOk());
        mvc.perform(get("/api/entradas/" + id).header(AUTH, ADMIN)).andExpect(status().isOk());
    }

    @Test
    void cuerpoNoJson400() throws Exception {
        mvc.perform(post("/api/entradas").header(AUTH, ADMIN).contentType("application/json").content("{malo"))
                .andExpect(mensaje(400));
        mvc.perform(post("/api/entradas").header(AUTH, ADMIN).contentType("text/plain").content("hola"))
                .andExpect(mensaje(400));
    }
}
