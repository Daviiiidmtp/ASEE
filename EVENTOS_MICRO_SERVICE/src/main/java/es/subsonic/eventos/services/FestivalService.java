package es.subsonic.eventos.services;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import es.subsonic.eventos.clients.ArtistaClient;
import es.subsonic.eventos.clients.ArtistaClient.HorarioArtistas;
import es.subsonic.eventos.clients.EspaciosClient;
import es.subsonic.eventos.clients.UsuarioClient;
import es.subsonic.eventos.dao.EntradaDAO;
import es.subsonic.eventos.dao.FestivalDAO;
import es.subsonic.eventos.dao.PaseDAO;
import es.subsonic.eventos.models.dto.ArtistaResumeResponse;
import es.subsonic.eventos.models.dto.CalendarioItem;
import es.subsonic.eventos.models.dto.Festival;
import es.subsonic.eventos.models.dto.FestivalRequest;
import es.subsonic.eventos.models.dto.Horario;
import es.subsonic.eventos.models.dto.HorarioFestivalRequest;
import es.subsonic.eventos.models.dto.HorariosResponse;
import es.subsonic.eventos.models.dto.Mensaje;
import es.subsonic.eventos.models.dto.Pase;
import es.subsonic.eventos.models.dto.ProveedorEvento;
import es.subsonic.eventos.models.dto.ServiciosResponse;
import es.subsonic.eventos.models.entities.FestivalDB;
import es.subsonic.eventos.security.UsuarioActual;

@Service
public class FestivalService {

    private static final Logger log = LoggerFactory.getLogger(FestivalService.class);
    static final String NO_ENCONTRADO = "Festival no encontrado";
    private static final DateTimeFormatter DIA = DateTimeFormatter.ISO_LOCAL_DATE;

    private final FestivalDAO festivales;
    private final PaseDAO pases;
    private final EntradaDAO entradas;
    private final ArtistaClient artistas;
    private final EspaciosClient espacios;
    private final UsuarioClient usuarios;

    public FestivalService(FestivalDAO festivales, PaseDAO pases, EntradaDAO entradas, ArtistaClient artistas,
            EspaciosClient espacios, UsuarioClient usuarios) {
        this.festivales = festivales;
        this.pases = pases;
        this.entradas = entradas;
        this.artistas = artistas;
        this.espacios = espacios;
        this.usuarios = usuarios;
    }

    private FestivalDB buscar(int idFestival) {
        return festivales.buscar(idFestival).orElseThrow(() -> ErrorServicio.noEncontrado(NO_ENCONTRADO));
    }

    private void exigirExiste(int idFestival) {
        if (!festivales.existe(idFestival)) {
            throw ErrorServicio.noEncontrado(NO_ENCONTRADO);
        }
    }

    // ================================================================ consultas

    /** Todos los festivales; los horarios se piden a Artistas una sola vez (GET /horarios). */
    public List<Festival> listar() {
        return componer(festivales.listar());
    }

    public Festival obtener(int idFestival) {
        FestivalDB festival = buscar(idFestival);
        return Mappers.festival(festival, horariosSinFallo(idFestival), pases.listarPorFestival(idFestival),
                entradas.contarVendidas(idFestival));
    }

    public List<Festival> buscar(String texto, String fecha, String ubicacion) {
        OffsetDateTime desde = null;
        OffsetDateTime hasta = null;
        if (tiene(fecha)) {
            OffsetDateTime[] rango = rangoDeFecha(fecha.trim());
            desde = rango[0];
            hasta = rango[1];
        }
        return componer(festivales.buscarPorFiltros(tiene(texto) ? texto.trim() : null, desde, hasta,
                tiene(ubicacion) ? ubicacion.trim() : null));
    }

    /** AAAA-MM-DD (ese día) o AAAA-MM (ese mes), en UTC. */
    private static OffsetDateTime[] rangoDeFecha(String fecha) {
        try {
            if (fecha.length() == 7) {
                YearMonth mes = YearMonth.parse(fecha);
                return new OffsetDateTime[] {
                        mes.atDay(1).atStartOfDay().atOffset(ZoneOffset.UTC),
                        mes.atEndOfMonth().atTime(23, 59, 59).atOffset(ZoneOffset.UTC) };
            }
            LocalDate dia = LocalDate.parse(fecha);
            return new OffsetDateTime[] {
                    dia.atStartOfDay().atOffset(ZoneOffset.UTC),
                    dia.atTime(23, 59, 59).atOffset(ZoneOffset.UTC) };
        } catch (DateTimeException e) {
            throw ErrorServicio.peticionInvalida("Formato de fecha no válido (AAAA-MM-DD o AAAA-MM)");
        }
    }

    public List<CalendarioItem> calendario() {
        return festivales.listar().stream()
                .map(f -> new CalendarioItem(String.valueOf(f.idFestival()), f.nombreEvento(),
                        DIA.format(f.fechaInicio()) + " – " + DIA.format(f.fechaFin())))
                .toList();
    }

    public List<Pase> pases(int idFestival) {
        exigirExiste(idFestival);
        return pases.listarPorFestival(idFestival).stream().map(Mappers::pase).toList();
    }

    /** Escaleta del festival (GET /horarios?id_festival en Artistas). */
    public HorariosResponse horarios(int idFestival) {
        exigirExiste(idFestival);
        return new HorariosResponse(artistas.configurado() ? artistas.horariosDeFestival(idFestival) : List.of());
    }

    /** Artistas del festival, sin repetir, en el orden de la escaleta. */
    public List<ArtistaResumeResponse> artistas(int idFestival) {
        exigirExiste(idFestival);
        if (!artistas.configurado()) {
            return List.of();
        }
        Set<Integer> ids = new LinkedHashSet<>();
        for (Horario horario : artistas.horariosDeFestival(idFestival)) {
            ids.add(horario.idArtista());
        }
        List<ArtistaResumeResponse> resultado = new ArrayList<>();
        for (Integer id : ids) {
            artistas.artista(id)
                    .map(a -> new ArtistaResumeResponse(a.idArtista(), a.nombre()))
                    .ifPresent(resultado::add);
        }
        return resultado;
    }

    /** Servicios de todos los espacios del festival, sin repetir. */
    public ServiciosResponse servicios(int idFestival) {
        exigirExiste(idFestival);
        if (!espacios.configurado()) {
            return new ServiciosResponse(List.of());
        }
        Set<String> servicios = new LinkedHashSet<>();
        for (EspaciosClient.EspacioRemoto espacio : espacios.espaciosDeFestival(idFestival)) {
            servicios.addAll(espacios.serviciosDeEspacio(espacio.id()));
        }
        return new ServiciosResponse(new ArrayList<>(servicios));
    }

    /** Proveedores con alquiler confirmado en los espacios del festival. */
    public List<ProveedorEvento> proveedores(int idFestival, UsuarioActual usuario) {
        exigirExiste(idFestival);
        if (!espacios.configurado()) {
            return List.of();
        }
        Map<String, String> nombres = new HashMap<>();
        if (usuarios.configurado()) {
            for (UsuarioClient.ProveedorRemoto proveedor : usuarios.proveedores(usuario.token())) {
                if (proveedor.id() != null) {
                    nombres.put(proveedor.id().toLowerCase(), proveedor.nombre());
                }
                if (proveedor.email() != null) {
                    nombres.put(proveedor.email().toLowerCase(), proveedor.nombre());
                }
            }
        }
        List<ProveedorEvento> resultado = new ArrayList<>();
        for (EspaciosClient.EspacioRemoto espacio : espacios.espaciosDeFestival(idFestival)) {
            for (EspaciosClient.AlquilerRemoto alquiler : espacios.alquileresDeEspacio(usuario.token(), espacio.id())) {
                boolean confirmado = "confirmado".equals(alquiler.estado());
                boolean deEsteFestival = alquiler.eventoId() == null || alquiler.eventoId() == idFestival;
                if (confirmado && deEsteFestival) {
                    String clave = alquiler.proveedorId() == null ? "" : alquiler.proveedorId().toLowerCase();
                    String nombre = Optional.ofNullable(nombres.get(clave))
                            .orElse(Optional.ofNullable(alquiler.contacto()).orElse(alquiler.proveedorId()));
                    resultado.add(new ProveedorEvento(nombre, espacio.tipo(), alquiler.negocio(),
                            espacio.ubicacion()));
                }
            }
        }
        return resultado;
    }

    /** Une cada festival con sus pases y sus horarios (una sola llamada a Artistas). */
    private List<Festival> componer(List<FestivalDB> lista) {
        if (lista.isEmpty()) {
            return List.of();
        }
        Map<Integer, List<Horario>> horariosPorFestival = new HashMap<>();
        if (artistas.configurado()) {
            try {
                horariosPorFestival = artistas.horarios().stream()
                        .filter(h -> h.idFestival() != null)
                        .collect(Collectors.groupingBy(Horario::idFestival, LinkedHashMap::new, Collectors.toList()));
            } catch (ErrorServicio e) {
                log.warn("Artistas no disponible: festivales sin horarios", e);
            }
        }
        Map<Integer, Integer> vendidas = entradas.contarVendidasPorFestival();
        List<Festival> resultado = new ArrayList<>();
        for (FestivalDB f : lista) {
            resultado.add(Mappers.festival(f, horariosPorFestival.getOrDefault(f.idFestival(), List.of()),
                    pases.listarPorFestival(f.idFestival()), vendidas.getOrDefault(f.idFestival(), 0)));
        }
        return resultado;
    }

    /** Horarios de un festival; si Artistas no está o no responde, lista vacía. */
    private List<Horario> horariosSinFallo(int idFestival) {
        if (!artistas.configurado()) {
            return List.of();
        }
        try {
            return artistas.horariosDeFestival(idFestival);
        } catch (ErrorServicio e) {
            log.warn("Artistas no disponible: festival {} sin horarios", idFestival, e);
            return List.of();
        }
    }

    // ================================================================ escritura

    public Festival crear(FestivalRequest peticion, UsuarioActual admin) {
        validar(peticion);
        List<HorarioFestivalRequest> horarios = peticion.horarios() == null ? List.of() : peticion.horarios();
        if (!horarios.isEmpty() && !artistas.configurado()) {
            throw ErrorServicio.errorInterno();
        }
        for (HorarioFestivalRequest h : horarios) {
            if (h.idHorario() != null) {
                throw ErrorServicio.peticionInvalida("Al crear un festival los horarios no llevan id_horario");
            }
        }
        FestivalDB festival = festivales.crear(aEntidad(null, peticion));
        int id = festival.idFestival();

        // Si Artistas rechaza algún horario, se deshace todo: el festival no se crea.
        List<Horario> creados = new ArrayList<>();
        try {
            for (HorarioFestivalRequest h : horarios) {
                creados.add(artistas.crearHorario(admin.token(), aArtistas(id, h)));
            }
        } catch (ErrorServicio e) {
            for (Horario creado : creados) {
                try {
                    artistas.eliminarHorario(admin.token(), creado.idHorario());
                } catch (ErrorServicio ignorado) {
                    log.warn("No se pudo deshacer el horario {} en Artistas", creado.idHorario());
                }
            }
            festivales.eliminar(id);
            throw e;
        }
        return Mappers.festival(festival, creados, pases.listarPorFestival(id), entradas.contarVendidas(id));
    }

    /**
     * Si la petición trae horarios, esa lista sustituye a la escaleta: los que traen
     * id_horario se actualizan, los nuevos se crean y los que no aparecen se eliminan.
     */
    public Festival actualizar(int idFestival, FestivalRequest peticion, UsuarioActual admin) {
        exigirExiste(idFestival);
        validar(peticion);
        List<Horario> actuales = List.of();
        if (peticion.horarios() != null) {
            if (!artistas.configurado()) {
                throw ErrorServicio.errorInterno();
            }
            actuales = artistas.horariosDeFestival(idFestival);
            Set<Integer> idsActuales = actuales.stream().map(Horario::idHorario).collect(Collectors.toSet());
            for (HorarioFestivalRequest h : peticion.horarios()) {
                if (h.idHorario() != null && !idsActuales.contains(h.idHorario())) {
                    throw ErrorServicio.peticionInvalida(
                            "El horario " + h.idHorario() + " no pertenece a este festival");
                }
            }
        }
        festivales.actualizar(aEntidad(idFestival, peticion));

        List<Horario> horarios;
        if (peticion.horarios() == null) {
            horarios = horariosSinFallo(idFestival);
        } else {
            // Primero se eliminan los que ya no están, para que un artista que se quita y se
            // vuelve a añadir (sin id_horario) no choque con su horario anterior en Artistas
            Set<Integer> conservados = peticion.horarios().stream()
                    .map(HorarioFestivalRequest::idHorario)
                    .filter(id -> id != null)
                    .collect(Collectors.toCollection(LinkedHashSet::new));
            for (Horario actual : actuales) {
                if (!conservados.contains(actual.idHorario())) {
                    artistas.eliminarHorario(admin.token(), actual.idHorario());
                }
            }
            horarios = new ArrayList<>();
            for (HorarioFestivalRequest h : peticion.horarios()) {
                if (h.idHorario() != null) {
                    horarios.add(artistas.actualizarHorario(admin.token(), h.idHorario(), aArtistas(idFestival, h)));
                } else {
                    horarios.add(artistas.crearHorario(admin.token(), aArtistas(idFestival, h)));
                }
            }
        }
        return Mappers.festival(buscar(idFestival), horarios, pases.listarPorFestival(idFestival),
                entradas.contarVendidas(idFestival));
    }

    /** Borra también la escaleta en Artistas. Las entradas vendidas se conservan. */
    public Mensaje eliminar(int idFestival, UsuarioActual admin) {
        exigirExiste(idFestival);
        if (artistas.configurado()) {
            for (Horario horario : artistas.horariosDeFestival(idFestival)) {
                artistas.eliminarHorario(admin.token(), horario.idHorario());
            }
        }
        festivales.eliminar(idFestival);
        return new Mensaje("Festival eliminado correctamente");
    }

    private void validar(FestivalRequest peticion) {
        if (peticion.fechaFin().isBefore(peticion.fechaInicio())) {
            throw ErrorServicio.peticionInvalida("La fecha_fin no puede ser anterior a la fecha_inicio");
        }
        if (peticion.idsPases() != null && !peticion.idsPases().isEmpty()) {
            List<Integer> faltan = pases.idsInexistentes(peticion.idsPases());
            if (!faltan.isEmpty()) {
                throw ErrorServicio.peticionInvalida("Pases no encontrados: " + faltan);
            }
        }
    }

    private static FestivalDB aEntidad(Integer id, FestivalRequest p) {
        List<String> patrocinadores = p.patrocinadores() == null ? List.of()
                : p.patrocinadores().stream().map(String::trim).toList();
        return new FestivalDB(id, p.nombreEvento().trim(), p.fechaInicio(), p.fechaFin(), p.ubicacion().trim(),
                p.espaciosUtilizados(), p.descripcion(), p.urlImagen(), patrocinadores,
                p.idsPases() == null ? List.of() : p.idsPases());
    }

    private static HorarioArtistas aArtistas(int idFestival, HorarioFestivalRequest h) {
        return new HorarioArtistas(idFestival, h.idEspacio(), h.idArtista(), h.stage().trim(), h.hora());
    }

    private static boolean tiene(String valor) {
        return valor != null && !valor.isBlank();
    }
}
