package es.subsonic.espacios;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.LinkedHashMap;
import java.util.List;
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

import es.subsonic.espacios.clients.EventosClient;
import es.subsonic.espacios.clients.UsuarioClient;
import es.subsonic.espacios.clients.UsuarioClient.UsuarioRemoto;

/**
 * Base de los tests: la API completa con H2 en memoria (modo PostgreSQL) y los otros
 * microservicios (Usuario y Eventos) sustituidos por mocks. No hace falta levantar nada.
 *
 * Por defecto los mocks dicen configurado() = false (no se llama a nadie) y el
 * administrador es el token fijo "admin-token".
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "espacios.database-url=",
        "espacios.h2-url=jdbc:h2:mem:espacios;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1",
        "espacios.admin-token=admin-token",
        "espacios.usuario-url=",
        "espacios.eventos-url=",
        "espacios.cors-origins=http://localhost:5173"
})
public abstract class ApiTest {

    protected static final String AUTH = "Authorization";
    protected static final String ADMIN = "Bearer admin-token";
    protected static final String PROVEEDOR = "Bearer proveedor-token";
    protected static final String OTRO_PROVEEDOR = "Bearer otro-proveedor-token";
    protected static final String CLIENTE = "Bearer cliente-token";

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected ObjectMapper json;

    @Autowired
    private JdbcTemplate jdbc;

    @MockBean
    protected UsuarioClient usuarios;

    @MockBean
    protected EventosClient eventos;

    @BeforeEach
    void vaciarBaseDeDatos() {
        jdbc.update("DELETE FROM alquileres");
        jdbc.update("DELETE FROM servicios");
        jdbc.update("DELETE FROM espacios");
    }

    /** Usuario responde con un proveedor, otro proveedor y un cliente según el token. */
    protected void conUsuarios() {
        when(usuarios.configurado()).thenReturn(true);
        when(usuarios.usuarioDelToken("proveedor-token"))
                .thenReturn(new UsuarioRemoto("u-prov", "Proveedor", "proveedor@subsonic.com", "proveedor"));
        when(usuarios.usuarioDelToken("otro-proveedor-token"))
                .thenReturn(new UsuarioRemoto("u-otro", "Otro", "otro@subsonic.com", "proveedor"));
        when(usuarios.usuarioDelToken("cliente-token"))
                .thenReturn(new UsuarioRemoto("u-cli", "Cliente", "cliente@subsonic.com", "cliente"));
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

    protected Map<String, Object> espacio(int idFestival, Object... extra) {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("tipo", "puesto gastronómico");
        datos.put("tamaño", "mediano");
        datos.put("ubicacion", "Zona de restauración");
        datos.put("dimensiones", "3x3 m");
        datos.put("precio", 350.0);
        datos.put("capacidad_maxima", 100);
        datos.put("disponibilidad", true);
        datos.put("id_festival", idFestival);
        datos.put("servicios", List.of("agua", "electricidad"));
        for (int i = 0; i + 1 < extra.length; i += 2) {
            datos.put((String) extra[i], extra[i + 1]);
        }
        return datos;
    }

    protected int crearEspacio(Map<String, Object> datos) throws Exception {
        JsonNode espacio = cuerpo(mvc.perform(conCuerpo(post("/api/espacios").header(AUTH, ADMIN), datos))
                .andExpect(status().isCreated()));
        return espacio.get("id").asInt();
    }

    protected Map<String, Object> alquiler(String proveedor, int idFestival, String inicio, String fin) {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("proveedor_id", proveedor);
        datos.put("evento_id", idFestival);
        datos.put("negocio", "Tacos Subsonic");
        datos.put("contacto", "+34 600 000 000");
        datos.put("fecha_ini", inicio);
        datos.put("fecha_fin", fin);
        return datos;
    }
}
