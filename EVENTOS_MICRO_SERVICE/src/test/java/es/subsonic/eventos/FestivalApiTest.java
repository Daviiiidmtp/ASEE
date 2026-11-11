package es.subsonic.eventos;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import es.subsonic.eventos.clients.ArtistaClient.HorarioArtistas;
import es.subsonic.eventos.clients.EspaciosClient.AlquilerRemoto;
import es.subsonic.eventos.clients.EspaciosClient.EspacioRemoto;
import es.subsonic.eventos.clients.ServicioNoDisponibleException;
import es.subsonic.eventos.clients.UsuarioClient.ProveedorRemoto;
import es.subsonic.eventos.models.dto.ArtistaResumeResponse;
import es.subsonic.eventos.models.dto.Horario;
import es.subsonic.eventos.services.ErrorServicio;

class FestivalApiTest extends ApiTest {

    private static Map<String, Object> horario(int idArtista, String hora) {
        return Map.of("id_espacio", 1, "id_artista", idArtista, "stage", "Main Stage", "hora", hora);
    }

    // ------------------------------------------------------------ CRUD

    @Test
    void crearYObtenerConPasesYPatrocinadores() throws Exception {
        int pase = crearPase("Weekend Pass", 199);
        int id = crearFestival(festival("Subsonic Belgium", "ids_pases", List.of(pase),
                "patrocinadores", List.of("Red Bull", "Heineken"), "descripcion", "Techno", "url_imagen", "https://img"));
        mvc.perform(get("/api/festivales/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre_evento").value("Subsonic Belgium"))
                .andExpect(jsonPath("$.fecha_inicio").value("2026-07-18T16:00:00Z"))
                .andExpect(jsonPath("$.patrocinadores[1]").value("Heineken"))
                .andExpect(jsonPath("$.pases[0].nombre").value("Weekend Pass"))
                .andExpect(jsonPath("$.horarios.length()").value(0));
    }

    @Test
    void fechasConZonaSeGuardanEnUtc() throws Exception {
        int id = crearFestival(festival("X", "fecha_inicio", "2026-07-18T18:00:00+02:00"));
        mvc.perform(get("/api/festivales/" + id)).andExpect(jsonPath("$.fecha_inicio").value("2026-07-18T16:00:00Z"));
    }

    @Test
    void crearValidaciones400() throws Exception {
        mvc.perform(conCuerpo(post("/api/festivales").header(AUTH, ADMIN), Map.of("nombre_evento", "X")))
                .andExpect(mensaje(400));
        mvc.perform(conCuerpo(post("/api/festivales").header(AUTH, ADMIN),
                festival("X", "fecha_fin", "2026-01-01T00:00:00Z"))).andExpect(mensaje(400));
        mvc.perform(conCuerpo(post("/api/festivales").header(AUTH, ADMIN),
                festival("X", "ids_pases", List.of(999)))).andExpect(mensaje(400));
        mvc.perform(conCuerpo(post("/api/festivales").header(AUTH, ADMIN),
                festival("X", "fecha_inicio", "mañana"))).andExpect(mensaje(400));
    }

    @Test
    void crearSinTokenONoAdmin() throws Exception {
        mvc.perform(conCuerpo(post("/api/festivales"), festival("X"))).andExpect(mensaje(401));
        mvc.perform(conCuerpo(post("/api/festivales").header(AUTH, "Bearer otro"), festival("X")))
                .andExpect(mensaje(403));
    }

    @Test
    void actualizarCambiaDatosYPases() throws Exception {
        int p1 = crearPase("Day", 50);
        int p2 = crearPase("VIP", 300);
        int id = crearFestival(festival("Viejo", "ids_pases", List.of(p1), "patrocinadores", List.of("A")));
        mvc.perform(conCuerpo(put("/api/festivales/" + id).header(AUTH, ADMIN),
                festival("Nuevo", "ids_pases", List.of(p2), "patrocinadores", List.of("B", "C"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre_evento").value("Nuevo"))
                .andExpect(jsonPath("$.pases.length()").value(1))
                .andExpect(jsonPath("$.pases[0].nombre").value("VIP"))
                .andExpect(jsonPath("$.patrocinadores.length()").value(2));
        mvc.perform(conCuerpo(put("/api/festivales/9999").header(AUTH, ADMIN), festival("X"))).andExpect(mensaje(404));
    }

    @Test
    void eliminarYNoExiste() throws Exception {
        int id = crearFestival(festival("X"));
        mvc.perform(delete("/api/festivales/" + id).header(AUTH, ADMIN)).andExpect(mensaje(200));
        mvc.perform(get("/api/festivales/" + id)).andExpect(mensaje(404));
        mvc.perform(delete("/api/festivales/" + id).header(AUTH, ADMIN)).andExpect(mensaje(404));
        mvc.perform(delete("/api/festivales/1")).andExpect(mensaje(401));
    }

    @Test
    void idNoNumerico404() throws Exception {
        mvc.perform(get("/api/festivales/abc")).andExpect(mensaje(404));
    }

    // ------------------------------------------------------------ consultas

    @Test
    void calendario() throws Exception {
        int id = crearFestival(festival("Subsonic Belgium"));
        mvc.perform(get("/api/festivales/calendario"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(String.valueOf(id)))
                .andExpect(jsonPath("$[0].titulo").value("Subsonic Belgium"))
                .andExpect(jsonPath("$[0].fechas").value("2026-07-18 – 2026-07-27"));
    }

    @Test
    void busquedaPorTextoFechaYUbicacion() throws Exception {
        crearFestival(festival("Subsonic Belgium"));
        crearFestival(festival("Winter Fest", "fecha_inicio", "2026-12-01T00:00:00Z", "fecha_fin", "2026-12-03T00:00:00Z",
                "ubicacion", "Madrid"));
        mvc.perform(get("/api/festivales/busqueda?q=belgium")).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/festivales/busqueda?fecha=2026-07-20")).andExpect(jsonPath("$[0].nombre_evento").value("Subsonic Belgium"));
        mvc.perform(get("/api/festivales/busqueda?fecha=2026-12")).andExpect(jsonPath("$[0].nombre_evento").value("Winter Fest"));
        mvc.perform(get("/api/festivales/busqueda?ubicacion=madr")).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/festivales/busqueda")).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get("/api/festivales/busqueda?fecha=julio")).andExpect(mensaje(400));
    }

    @Test
    void pasesDelFestival() throws Exception {
        int pase = crearPase("Day", 50);
        int id = crearFestival(festival("X", "ids_pases", List.of(pase)));
        mvc.perform(get("/api/festivales/" + id + "/pases")).andExpect(jsonPath("$[0].id_pase").value(pase));
        mvc.perform(get("/api/festivales/9999/pases")).andExpect(mensaje(404));
    }

    // ------------------------------------------------------------ Eventos -> Artistas

    @Test
    void crearConHorariosLosRegistraEnArtistas() throws Exception {
        when(artistas.configurado()).thenReturn(true);
        when(artistas.crearHorario(eq("admin-token"), any())).thenAnswer(inv -> {
            HorarioArtistas h = inv.getArgument(1);
            return new Horario(7, h.idFestival(), h.idEspacio(), h.idArtista(), h.stage(), h.hora());
        });
        mvc.perform(conCuerpo(post("/api/festivales").header(AUTH, ADMIN),
                festival("X", "horarios", List.of(horario(3, "19:30")))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.horarios[0].id_horario").value(7))
                .andExpect(jsonPath("$.horarios[0].id_artista").value(3));
    }

    @Test
    void siArtistasRechazaUnHorarioNoSeCreaElFestival() throws Exception {
        when(artistas.configurado()).thenReturn(true);
        when(artistas.crearHorario(any(), any()))
                .thenThrow(ErrorServicio.peticionInvalida("Horario rechazado por Artistas: Artista no encontrado"));
        mvc.perform(conCuerpo(post("/api/festivales").header(AUTH, ADMIN),
                festival("X", "horarios", List.of(horario(999, "19:30"))))).andExpect(mensaje(400));
        mvc.perform(get("/api/festivales")).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void horarioConHoraMala400() throws Exception {
        mvc.perform(conCuerpo(post("/api/festivales").header(AUTH, ADMIN),
                festival("X", "horarios", List.of(horario(1, "25:99"))))).andExpect(mensaje(400));
    }

    @Test
    void horarioConIdEspacioNoEntero400() throws Exception {
        for (Object malo : List.of("espacio-001", 0)) {
            mvc.perform(conCuerpo(post("/api/festivales").header(AUTH, ADMIN), festival("X", "horarios",
                    List.of(Map.of("id_espacio", malo, "id_artista", 1, "stage", "Main", "hora", "20:00")))))
                    .andExpect(mensaje(400));
        }
    }

    @Test
    void listarIncluyeHorariosDeArtistas() throws Exception {
        int id = crearFestival(festival("X"));
        when(artistas.configurado()).thenReturn(true);
        when(artistas.horarios()).thenReturn(List.of(new Horario(1, id, 1, 3, "Main", "19:30")));
        mvc.perform(get("/api/festivales")).andExpect(jsonPath("$[0].horarios[0].hora").value("19:30"));
    }

    @Test
    void siArtistasNoRespondeLosFestivalesSalenSinHorarios() throws Exception {
        int id = crearFestival(festival("X"));
        when(artistas.configurado()).thenReturn(true);
        when(artistas.horarios()).thenThrow(new ServicioNoDisponibleException("Artistas", null));
        when(artistas.horariosDeFestival(anyInt())).thenThrow(new ServicioNoDisponibleException("Artistas", null));
        mvc.perform(get("/api/festivales")).andExpect(status().isOk()).andExpect(jsonPath("$[0].horarios.length()").value(0));
        mvc.perform(get("/api/festivales/" + id)).andExpect(status().isOk());
        mvc.perform(get("/api/festivales/" + id + "/horarios")).andExpect(mensaje(500));
    }

    @Test
    void horariosYArtistasDelFestival() throws Exception {
        int id = crearFestival(festival("X"));
        when(artistas.configurado()).thenReturn(true);
        when(artistas.horariosDeFestival(id)).thenReturn(List.of(
                new Horario(1, id, 1, 3, "Main", "19:30"),
                new Horario(2, id, 2, 3, "Second", "22:00"),
                new Horario(3, id, 1, 4, "Main", "23:00")));
        when(artistas.artista(3)).thenReturn(Optional.of(new ArtistaResumeResponse(3, "Tiësto")));
        when(artistas.artista(4)).thenReturn(Optional.empty());
        mvc.perform(get("/api/festivales/" + id + "/horarios")).andExpect(jsonPath("$.horarios.length()").value(3));
        mvc.perform(get("/api/festivales/" + id + "/artistas"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Tiësto"));
        mvc.perform(get("/api/festivales/9999/artistas")).andExpect(mensaje(404));
    }

    @Test
    void actualizarSustituyeLaEscaleta() throws Exception {
        int id = crearFestival(festival("X"));
        when(artistas.configurado()).thenReturn(true);
        when(artistas.horariosDeFestival(id)).thenReturn(List.of(
                new Horario(1, id, 1, 3, "Main", "19:30"),
                new Horario(2, id, 1, 4, "Main", "21:00")));
        when(artistas.actualizarHorario(any(), eq(1), any())).thenReturn(new Horario(1, id, 1, 3, "Main", "20:00"));
        when(artistas.crearHorario(any(), any())).thenReturn(new Horario(9, id, 1, 5, "Main", "23:00"));
        Map<String, Object> conservado = new java.util.HashMap<>(horario(3, "20:00"));
        conservado.put("id_horario", 1);
        mvc.perform(conCuerpo(put("/api/festivales/" + id).header(AUTH, ADMIN),
                festival("X", "horarios", List.of(conservado, horario(5, "23:00")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.horarios.length()").value(2));
        verify(artistas).eliminarHorario("admin-token", 2);
        verify(artistas, never()).eliminarHorario("admin-token", 1);
    }

    @Test
    void actualizarBorraLosQuitadosAntesDeCrearLosNuevos() throws Exception {
        // El mismo artista se quita y se vuelve a añadir sin id_horario: primero se borra el viejo
        int id = crearFestival(festival("X"));
        when(artistas.configurado()).thenReturn(true);
        when(artistas.horariosDeFestival(id)).thenReturn(List.of(new Horario(1, id, 1, 3, "Main", "19:30")));
        when(artistas.crearHorario(any(), any())).thenReturn(new Horario(2, id, 1, 3, "Main", "20:30"));
        mvc.perform(conCuerpo(put("/api/festivales/" + id).header(AUTH, ADMIN),
                festival("X", "horarios", List.of(horario(3, "20:30")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.horarios[0].hora").value("20:30"));
        org.mockito.InOrder orden = org.mockito.Mockito.inOrder(artistas);
        orden.verify(artistas).eliminarHorario("admin-token", 1);
        orden.verify(artistas).crearHorario(eq("admin-token"), any());
    }

    @Test
    void actualizarConHorarioDeOtroFestival400() throws Exception {
        int id = crearFestival(festival("X"));
        when(artistas.configurado()).thenReturn(true);
        when(artistas.horariosDeFestival(id)).thenReturn(List.of());
        Map<String, Object> ajeno = new java.util.HashMap<>(horario(3, "20:00"));
        ajeno.put("id_horario", 50);
        mvc.perform(conCuerpo(put("/api/festivales/" + id).header(AUTH, ADMIN), festival("X", "horarios", List.of(ajeno))))
                .andExpect(mensaje(400));
    }

    @Test
    void eliminarBorraLaEscaletaEnArtistas() throws Exception {
        int id = crearFestival(festival("X"));
        when(artistas.configurado()).thenReturn(true);
        when(artistas.horariosDeFestival(id)).thenReturn(List.of(new Horario(5, id, 1, 3, "Main", "19:30")));
        mvc.perform(delete("/api/festivales/" + id).header(AUTH, ADMIN)).andExpect(mensaje(200));
        verify(artistas).eliminarHorario("admin-token", 5);
    }

    // ------------------------------------------------------------ Eventos -> Espacios / Usuario

    @Test
    void serviciosDeLosEspaciosSinRepetir() throws Exception {
        int id = crearFestival(festival("X"));
        when(espacios.configurado()).thenReturn(true);
        when(espacios.espaciosDeFestival(id)).thenReturn(List.of(
                new EspacioRemoto(1, "puesto", "Zona A", null, id),
                new EspacioRemoto(2, "puesto", "Zona B", null, id)));
        when(espacios.serviciosDeEspacio(1)).thenReturn(List.of("agua", "luz"));
        when(espacios.serviciosDeEspacio(2)).thenReturn(List.of("luz", "wifi"));
        mvc.perform(get("/api/festivales/" + id + "/servicios"))
                .andExpect(jsonPath("$.servicios.length()").value(3))
                .andExpect(jsonPath("$.servicios[2]").value("wifi"));
        when(espacios.espaciosDeFestival(id)).thenThrow(new ServicioNoDisponibleException("Espacios", null));
        mvc.perform(get("/api/festivales/" + id + "/servicios")).andExpect(mensaje(500));
    }

    @Test
    void proveedoresConAlquilerConfirmado() throws Exception {
        int id = crearFestival(festival("X"));
        when(espacios.configurado()).thenReturn(true);
        when(usuarios.configurado()).thenReturn(false);
        when(espacios.espaciosDeFestival(id)).thenReturn(List.of(new EspacioRemoto(1, "food-truck", "Zona A", null, id)));
        when(espacios.alquileresDeEspacio("admin-token", 1)).thenReturn(List.of(
                new AlquilerRemoto("ana@subsonic.com", id, "Hamburguesas Ana", "Ana", "confirmado"),
                new AlquilerRemoto("otro@subsonic.com", id, "Tacos", "Luis", "pendiente")));
        mvc.perform(get("/api/festivales/" + id + "/proveedores").header(AUTH, ADMIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].proveedor_nombre").value("Ana"))
                .andExpect(jsonPath("$[0].servicio_tipo").value("food-truck"))
                .andExpect(jsonPath("$[0].descripcion").value("Hamburguesas Ana"))
                .andExpect(jsonPath("$[0].ubicacion_parcela").value("Zona A"));
        mvc.perform(get("/api/festivales/" + id + "/proveedores")).andExpect(mensaje(401));
    }

    @Test
    void proveedoresUsaElNombreDeUsuario() throws Exception {
        int id = crearFestival(festival("X"));
        when(espacios.configurado()).thenReturn(true);
        when(usuarios.configurado()).thenReturn(true);
        when(usuarios.proveedores("admin-token")).thenReturn(List.of(new ProveedorRemoto("2", "Ana Martínez", "ana@subsonic.com")));
        when(espacios.espaciosDeFestival(id)).thenReturn(List.of(new EspacioRemoto(1, "food-truck", "Zona A", null, id)));
        when(espacios.alquileresDeEspacio("admin-token", 1))
                .thenReturn(List.of(new AlquilerRemoto("ana@subsonic.com", id, "Hamburguesas", "Ana", "confirmado")));
        mvc.perform(get("/api/festivales/" + id + "/proveedores").header(AUTH, ADMIN))
                .andExpect(jsonPath("$[0].proveedor_nombre").value("Ana Martínez"));
    }

    // ------------------------------------------------------------ CORS

    @Test
    void corsParaElFrontend() throws Exception {
        mvc.perform(get("/api/festivales").header("Origin", "http://localhost:5173"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
        mvc.perform(get("/api/festivales").header("Origin", "http://otro.com")).andExpect(status().isForbidden());
    }
}
