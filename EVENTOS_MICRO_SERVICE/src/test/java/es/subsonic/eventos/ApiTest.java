package es.subsonic.eventos;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.subsonic.eventos.clients.ArtistaClient;
import es.subsonic.eventos.clients.EspaciosClient;
import es.subsonic.eventos.clients.UsuarioClient;

/**
 * Base de los tests: la API completa con H2 en memoria y los otros microservicios
 * (Usuario, Artistas, Espacios) sustituidos por mocks. No hace falta levantar nada.
 *
 * Por defecto los mocks dicen configurado() = false (no se llama a nadie) y el
 * administrador es el token fijo "admin-token".
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "eventos.database-url=",
        "eventos.h2-url=jdbc:h2:mem:eventos;MODE=MySQL;DATABASE_TO_LOWER=TRUE;NON_KEYWORDS=VALUE;DB_CLOSE_DELAY=-1",
        "eventos.admin-token=admin-token",
        "eventos.usuario-url=",
        "eventos.artistas-url=",
        "eventos.espacios-url=",
        "eventos.cors-origins=http://localhost:5173"
})
public abstract class ApiTest {

    protected static final String AUTH = "Authorization";
    protected static final String ADMIN = "Bearer admin-token";

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected ObjectMapper json;

    @Autowired
    private JdbcTemplate jdbc;

    @MockBean
    protected UsuarioClient usuarios;

    @MockBean
    protected ArtistaClient artistas;

    @MockBean
    protected EspaciosClient espacios;

    @BeforeEach
    void vaciarBaseDeDatos() {
        jdbc.update("DELETE FROM entradas");
        jdbc.update("DELETE FROM festival_pases");
        jdbc.update("DELETE FROM festival_patrocinadores");
        jdbc.update("DELETE FROM festivales");
        jdbc.update("DELETE FROM pases");
    }

    // ------------------------------------------------------------ peticiones

    protected MockHttpServletRequestBuilder conCuerpo(MockHttpServletRequestBuilder peticion, Object cuerpo)
            throws Exception {
        return peticion.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(cuerpo));
    }

    protected JsonNode cuerpo(ResultActions resultado) throws Exception {
        MvcResult r = resultado.andReturn();
        return json.readTree(r.getResponse().getContentAsString());
    }

    /** El código esperado y un cuerpo con exactamente {"mensaje": "..."} (esquema Mensaje). */
    protected static ResultMatcher mensaje(int codigo) {
        return resultado -> {
            status().is(codigo).match(resultado);
            JsonNode nodo = new ObjectMapper().readTree(resultado.getResponse().getContentAsString());
            if (nodo.size() != 1 || !nodo.has("mensaje") || !nodo.get("mensaje").isTextual()) {
                throw new AssertionError("Se esperaba {\"mensaje\": ...} y llegó " + nodo);
            }
        };
    }

    // ------------------------------------------------------------ datos de prueba

    protected int crearPase(String nombre, double precio) throws Exception {
        JsonNode pase = cuerpo(mvc.perform(conCuerpo(post("/api/pases").header(AUTH, ADMIN),
                Map.of("nombre", nombre, "precio", precio))).andExpect(status().isCreated()));
        return pase.get("id_pase").asInt();
    }

    protected Map<String, Object> festival(String nombre, Object... extra) {
        Map<String, Object> datos = new java.util.LinkedHashMap<>();
        datos.put("nombre_evento", nombre);
        datos.put("fecha_inicio", "2026-07-18T16:00:00Z");
        datos.put("fecha_fin", "2026-07-27T23:00:00Z");
        datos.put("ubicacion", "Dreamville Grounds, Boom");
        for (int i = 0; i + 1 < extra.length; i += 2) {
            datos.put((String) extra[i], extra[i + 1]);
        }
        return datos;
    }

    protected int crearFestival(Map<String, Object> datos) throws Exception {
        JsonNode festival = cuerpo(mvc.perform(conCuerpo(post("/api/festivales").header(AUTH, ADMIN), datos))
                .andExpect(status().isCreated()));
        return festival.get("id_festival").asInt();
    }
}
